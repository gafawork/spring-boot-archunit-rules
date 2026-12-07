package io.github.springarchunit.rules;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static io.github.springarchunit.internal.SpringAnnotations.ASYNC;
import static io.github.springarchunit.internal.SpringAnnotations.ENABLE_ASYNC;
import static io.github.springarchunit.internal.SpringConditions.beProxyable;
import static io.github.springarchunit.internal.SpringConditions.containEnablingAnnotationIfFeatureIsUsed;
import static io.github.springarchunit.internal.SpringConditions.interceptedBecauseOfAnyOf;
import static io.github.springarchunit.internal.SpringConditions.methodsAnnotatedWithAnyOf;
import static io.github.springarchunit.internal.SpringConditions.notBeCalledFromWithinTheSameClass;

/**
 * Regras para {@code @Async}.
 */
public final class SpringAsyncRules {

    private SpringAsyncRules() {
    }

    /** Métodos {@code @Async} precisam poder ser interceptados pelo proxy. */
    @ArchTest
    public static final ArchRule AsyncMethodsAreProxyable =
            methods().that(interceptedBecauseOfAnyOf(ASYNC))
                    .should(beProxyable())
                    .because("@Async is implemented with Spring AOP proxies")
                    .allowEmptyShould(true);

    /** Métodos {@code @Async} devem retornar {@code void} ou um {@code Future} (ex.: CompletableFuture). */
    @ArchTest
    public static final ArchRule AsyncMethodsHaveSuitableReturnType =
            methods().that(interceptedBecauseOfAnyOf(ASYNC))
                    .should(haveVoidOrFutureReturnType())
                    .because("the return value of any other type is lost when the method runs asynchronously")
                    .allowEmptyShould(true);

    /** Métodos {@code @Async} não podem ser chamados de dentro da própria classe. */
    @ArchTest
    public static final ArchRule AsyncMethodsNotCalledFromSameClass =
            methods().that(methodsAnnotatedWithAnyOf(ASYNC))
                    .should(notBeCalledFromWithinTheSameClass())
                    .because("a self-invocation runs synchronously, bypassing the proxy")
                    .allowEmptyShould(true);

    /** Se existir {@code @Async}, precisa existir {@code @EnableAsync}. */
    @ArchTest
    public static final ArchRule EnableAsyncIsPresentIfAsyncMethodsExist =
            classes().should(containEnablingAnnotationIfFeatureIsUsed(new String[]{ASYNC}, ENABLE_ASYNC))
                    .as("@EnableAsync should be present if @Async is used")
                    .allowEmptyShould(true);

    private static ArchCondition<JavaMethod> haveVoidOrFutureReturnType() {
        return new ArchCondition<JavaMethod>("have return type void or java.util.concurrent.Future") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                JavaClass returnType = method.getRawReturnType();
                boolean ok = "void".equals(returnType.getName())
                        || returnType.isAssignableTo("java.util.concurrent.Future");
                if (!ok) {
                    events.add(SimpleConditionEvent.violated(method, String.format(
                            "%s returns %s instead of void or a Future %s",
                            method.getDescription(), returnType.getName(), method.getSourceCodeLocation())));
                }
            }
        };
    }
}
