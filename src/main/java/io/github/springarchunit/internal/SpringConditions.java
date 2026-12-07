package io.github.springarchunit.internal;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static io.github.springarchunit.internal.SpringAnnotations.simpleNames;
import static io.github.springarchunit.predicates.SpringAnnotationPredicates.isSpringAnnotatedWithAnyOf;

/**
 * Predicados e condições reutilizados pelas regras. Não faz parte da API pública.
 */
public final class SpringConditions {

    private SpringConditions() {
    }

    /**
     * Métodos que o Spring intercepta por causa de uma das anotações: anotados diretamente, ou
     * métodos públicos, não estáticos, de uma classe anotada.
     */
    public static DescribedPredicate<JavaMethod> interceptedBecauseOfAnyOf(String... annotations) {
        return new DescribedPredicate<JavaMethod>("are annotated with " + simpleNames(annotations)
                + " (on the method or on the declaring class)") {
            @Override
            public boolean test(JavaMethod method) {
                if (method.getOwner().isAnnotation()) {
                    return false;
                }
                if (isSpringAnnotatedWithAnyOf(method, annotations)) {
                    return true;
                }
                Set<JavaModifier> modifiers = method.getModifiers();
                return isSpringAnnotatedWithAnyOf(method.getOwner(), annotations)
                        && modifiers.contains(JavaModifier.PUBLIC)
                        && !modifiers.contains(JavaModifier.STATIC)
                        && !modifiers.contains(JavaModifier.SYNTHETIC)
                        && !modifiers.contains(JavaModifier.BRIDGE);
            }
        };
    }

    /** Apenas métodos anotados diretamente (ou com meta-anotação) com uma das anotações. */
    public static DescribedPredicate<JavaMethod> methodsAnnotatedWithAnyOf(String... annotations) {
        return new DescribedPredicate<JavaMethod>("are annotated with " + simpleNames(annotations)) {
            @Override
            public boolean test(JavaMethod method) {
                return !method.getOwner().isAnnotation() && isSpringAnnotatedWithAnyOf(method, annotations);
            }
        };
    }

    /**
     * Proxies do Spring AOP (JDK ou CGLIB) não conseguem interceptar métodos privados, estáticos,
     * finais ou declarados em classes finais (inclui records e classes Kotlin não-"open").
     */
    public static ArchCondition<JavaMethod> beProxyable() {
        return new ArchCondition<JavaMethod>("be proxyable (not private, not static, not final and not declared in a final class)") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                List<String> problems = new ArrayList<>();
                Set<JavaModifier> modifiers = method.getModifiers();
                if (modifiers.contains(JavaModifier.PRIVATE)) {
                    problems.add("is private");
                }
                if (modifiers.contains(JavaModifier.STATIC)) {
                    problems.add("is static");
                }
                if (modifiers.contains(JavaModifier.FINAL)) {
                    problems.add("is final");
                }
                if (method.getOwner().getModifiers().contains(JavaModifier.FINAL)) {
                    problems.add("is declared in final class " + method.getOwner().getName());
                }
                if (!problems.isEmpty()) {
                    events.add(SimpleConditionEvent.violated(method, String.format(
                            "%s %s, so it cannot be intercepted by a Spring proxy %s",
                            method.getDescription(), String.join(" and ", problems), method.getSourceCodeLocation())));
                }
            }
        };
    }

    /**
     * Chamadas internas ({@code this.metodo()}) não passam pelo proxy, então a anotação é ignorada
     * silenciosamente. Chamadas a partir de classes aninhadas/anônimas/lambdas da mesma classe
     * também contam.
     */
    public static ArchCondition<JavaMethod> notBeCalledFromWithinTheSameClass() {
        return new ArchCondition<JavaMethod>("not be called from within the same class (self-invocation bypasses the Spring proxy)") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                JavaClass owner = topLevelClassOf(method.getOwner());
                for (JavaMethodCall call : method.getCallsOfSelf()) {
                    if (topLevelClassOf(call.getOriginOwner()).equals(owner)) {
                        events.add(SimpleConditionEvent.violated(call,
                                call.getDescription() + " - self-invocation bypasses the Spring proxy"));
                    }
                }
            }
        };
    }

    /**
     * Gera uma única violação se alguma das anotações de funcionalidade for usada (em classe ou
     * método) e nenhuma classe estiver anotada com uma das anotações de habilitação.
     */
    public static ArchCondition<JavaClass> containEnablingAnnotationIfFeatureIsUsed(
            String[] featureAnnotations, String... enablingAnnotations) {

        String description = "contain a class annotated with " + simpleNames(enablingAnnotations)
                + " if " + simpleNames(featureAnnotations) + " is used";

        return new ArchCondition<JavaClass>(description) {
            private String firstUsage;
            private boolean enabled;

            @Override
            public void init(Collection<JavaClass> allClasses) {
                firstUsage = null;
                enabled = false;
                for (JavaClass c : allClasses) {
                    if (c.isAnnotation()) {
                        continue;
                    }
                    if (isSpringAnnotatedWithAnyOf(c, enablingAnnotations)) {
                        enabled = true;
                    }
                    if (firstUsage == null) {
                        firstUsage = findUsage(c, featureAnnotations);
                    }
                }
            }

            @Override
            public void check(JavaClass item, ConditionEvents events) {
                // avaliação global em finish()
            }

            @Override
            public void finish(ConditionEvents events) {
                if (firstUsage != null && !enabled) {
                    events.add(SimpleConditionEvent.violated(firstUsage, String.format(
                            "%s is used (e.g. %s) but no class is annotated with %s, so the annotation has no effect",
                            simpleNames(featureAnnotations), firstUsage, simpleNames(enablingAnnotations))));
                }
            }
        };
    }

    private static String findUsage(JavaClass c, String[] annotations) {
        if (isSpringAnnotatedWithAnyOf(c, annotations)) {
            return c.getDescription() + " " + c.getSourceCodeLocation();
        }
        for (JavaMethod m : c.getMethods()) {
            if (isSpringAnnotatedWithAnyOf(m, annotations)) {
                return m.getDescription() + " " + m.getSourceCodeLocation();
            }
        }
        return null;
    }

    public static JavaClass topLevelClassOf(JavaClass c) {
        JavaClass current = c;
        while (current.getEnclosingClass().isPresent()) {
            current = current.getEnclosingClass().get();
        }
        return current;
    }
}
