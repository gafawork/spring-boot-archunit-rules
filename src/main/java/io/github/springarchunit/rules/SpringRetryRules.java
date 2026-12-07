package io.github.springarchunit.rules;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static io.github.springarchunit.internal.SpringAnnotations.ENABLE_RESILIENT_METHODS;
import static io.github.springarchunit.internal.SpringAnnotations.ENABLE_RETRY;
import static io.github.springarchunit.internal.SpringAnnotations.RETRYABLE_SPRING_FRAMEWORK;
import static io.github.springarchunit.internal.SpringAnnotations.RETRYABLE_SPRING_RETRY;
import static io.github.springarchunit.internal.SpringConditions.beProxyable;
import static io.github.springarchunit.internal.SpringConditions.containEnablingAnnotationIfFeatureIsUsed;
import static io.github.springarchunit.internal.SpringConditions.interceptedBecauseOfAnyOf;
import static io.github.springarchunit.internal.SpringConditions.methodsAnnotatedWithAnyOf;
import static io.github.springarchunit.internal.SpringConditions.notBeCalledFromWithinTheSameClass;

/**
 * Regras para {@code @Retryable}: tanto do spring-retry
 * ({@code org.springframework.retry.annotation}) quanto do suporte nativo do Spring Framework 7
 * ({@code org.springframework.resilience.annotation}).
 */
public final class SpringRetryRules {

    private SpringRetryRules() {
    }

    private static final String[] RETRYABLE = {RETRYABLE_SPRING_RETRY, RETRYABLE_SPRING_FRAMEWORK};

    @ArchTest
    public static final ArchRule RetryableMethodsAreProxyable =
            methods().that(interceptedBecauseOfAnyOf(RETRYABLE))
                    .should(beProxyable())
                    .because("@Retryable is implemented with Spring AOP proxies")
                    .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule RetryableMethodsNotCalledFromSameClass =
            methods().that(methodsAnnotatedWithAnyOf(RETRYABLE))
                    .should(notBeCalledFromWithinTheSameClass())
                    .because("a self-invocation bypasses the proxy, so no retry happens")
                    .allowEmptyShould(true);

    /** spring-retry exige {@code @EnableRetry}; o Spring Framework 7 exige {@code @EnableResilientMethods}. */
    @ArchTest
    public static final ArchRule EnableRetryIsPresentIfRetryableMethodsExist =
            classes().should(containEnablingAnnotationIfFeatureIsUsed(new String[]{RETRYABLE_SPRING_RETRY}, ENABLE_RETRY))
                    .andShould(containEnablingAnnotationIfFeatureIsUsed(new String[]{RETRYABLE_SPRING_FRAMEWORK}, ENABLE_RESILIENT_METHODS))
                    .as("@EnableRetry / @EnableResilientMethods should be present if @Retryable is used")
                    .allowEmptyShould(true);
}
