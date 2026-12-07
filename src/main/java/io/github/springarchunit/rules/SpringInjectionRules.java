package io.github.springarchunit.rules;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static io.github.springarchunit.internal.SpringAnnotations.AUTOWIRED;
import static io.github.springarchunit.internal.SpringAnnotations.INJECT_JAKARTA;
import static io.github.springarchunit.internal.SpringAnnotations.INJECT_JAVAX;
import static io.github.springarchunit.internal.SpringAnnotations.JUNIT_EXTEND_WITH;
import static io.github.springarchunit.internal.SpringAnnotations.JUNIT_TEST;
import static io.github.springarchunit.internal.SpringAnnotations.RESOURCE_JAKARTA;
import static io.github.springarchunit.internal.SpringAnnotations.RESOURCE_JAVAX;
import static io.github.springarchunit.internal.SpringConditions.topLevelClassOf;
import static io.github.springarchunit.predicates.SpringAnnotationPredicates.isSpringAnnotatedWith;
import static io.github.springarchunit.predicates.SpringAnnotationPredicates.isSpringAnnotatedWithAnyOf;

/**
 * Regras de injeção de dependências.
 */
public final class SpringInjectionRules {

    private SpringInjectionRules() {
    }

    /**
     * Prefira injeção por construtor: campos com {@code @Autowired}, {@code @Inject} ou
     * {@code @Resource} são proibidos. Classes de teste JUnit 5 (ex.: {@code @SpringBootTest})
     * são ignoradas, pois nelas a injeção por campo é a prática usual.
     */
    @ArchTest
    public static final ArchRule NoFieldInjection =
            fields().that(areNotDeclaredInTestClasses())
                    .should(notBeInjected())
                    .because("constructor injection makes dependencies explicit, allows final fields and simplifies testing")
                    .allowEmptyShould(true);

    private static DescribedPredicate<JavaField> areNotDeclaredInTestClasses() {
        return new DescribedPredicate<JavaField>("are not declared in test classes") {
            @Override
            public boolean test(JavaField field) {
                return !isTestClass(topLevelClassOf(field.getOwner())) && !isTestClass(field.getOwner());
            }
        };
    }

    private static boolean isTestClass(JavaClass c) {
        if (isSpringAnnotatedWith(c, JUNIT_EXTEND_WITH)) {
            return true;
        }
        for (JavaMethod m : c.getMethods()) {
            if (isSpringAnnotatedWith(m, JUNIT_TEST)) {
                return true;
            }
        }
        return false;
    }

    private static ArchCondition<JavaField> notBeInjected() {
        return new ArchCondition<JavaField>("not be annotated with @Autowired, @Inject or @Resource") {
            @Override
            public void check(JavaField field, ConditionEvents events) {
                if (isSpringAnnotatedWithAnyOf(field, AUTOWIRED, INJECT_JAKARTA, INJECT_JAVAX, RESOURCE_JAKARTA, RESOURCE_JAVAX)) {
                    events.add(SimpleConditionEvent.violated(field, String.format(
                            "%s uses field injection; use constructor injection instead %s",
                            field.getDescription(), field.getSourceCodeLocation())));
                }
            }
        };
    }
}
