package io.github.springarchunit;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;
import io.github.springarchunit.rules.SpringAsyncRules;
import io.github.springarchunit.rules.SpringBootRules;
import io.github.springarchunit.rules.SpringCacheRules;
import io.github.springarchunit.rules.SpringComponentRules;
import io.github.springarchunit.rules.SpringControllerRules;
import io.github.springarchunit.rules.SpringInjectionRules;
import io.github.springarchunit.rules.SpringRetryRules;
import io.github.springarchunit.rules.SpringScheduledRules;
import io.github.springarchunit.rules.SpringTransactionalRules;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * API programática, para quem não usa o runner {@code @AnalyzeClasses} do JUnit 5
 * (ex.: JUnit 4, TestNG ou um teste JUnit comum):
 *
 * <pre>{@code
 * JavaClasses classes = new ClassFileImporter()
 *         .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
 *         .importPackages("com.minhaempresa.app");
 * SpringBootArchRules.checkAll(classes);
 * }</pre>
 */
public final class SpringBootArchRules {

    private SpringBootArchRules() {
    }

    public static List<ArchRule> all() {
        return List.of(
                SpringAsyncRules.AsyncMethodsAreProxyable,
                SpringAsyncRules.AsyncMethodsHaveSuitableReturnType,
                SpringAsyncRules.AsyncMethodsNotCalledFromSameClass,
                SpringAsyncRules.EnableAsyncIsPresentIfAsyncMethodsExist,

                SpringCacheRules.CacheableMethodsAreProxyable,
                SpringCacheRules.CacheableMethodsNotCalledFromSameClass,
                SpringCacheRules.EnableCachingIsPresentIfCacheableMethodsExist,

                SpringComponentRules.DependenciesOfControllers,
                SpringComponentRules.DependenciesOfServices,
                SpringComponentRules.DependenciesOfRepositories,

                SpringControllerRules.ControllerNameWithoutRequestMapping,

                SpringScheduledRules.EnableSchedulingIsPresentIfScheduledMethodsExist,
                SpringScheduledRules.ScheduledMethodsHaveNoParameters,

                SpringRetryRules.RetryableMethodsAreProxyable,
                SpringRetryRules.RetryableMethodsNotCalledFromSameClass,
                SpringRetryRules.EnableRetryIsPresentIfRetryableMethodsExist,

                SpringTransactionalRules.TransactionalMethodsAreProxyable,
                SpringTransactionalRules.TransactionalMethodsNotCalledFromSameClass,

                SpringInjectionRules.NoFieldInjection,

                SpringBootRules.AllTypesInApplicationPackage,
                SpringBootRules.ApplicationHasOnlyOneSpringBootConfiguration
        );
    }

    /** Avalia todas as regras e lança um único {@link AssertionError} com todas as violações. */
    public static void checkAll(JavaClasses classes) {
        check(classes, all());
    }

    /** Avalia as regras informadas e lança um único {@link AssertionError} com todas as violações. */
    public static void check(JavaClasses classes, Collection<ArchRule> rules) {
        List<String> failures = new ArrayList<>();
        for (ArchRule rule : rules) {
            EvaluationResult result = rule.evaluate(classes);
            if (result.hasViolation()) {
                failures.add(result.getFailureReport().toString());
            }
        }
        if (!failures.isEmpty()) {
            throw new AssertionError(String.join(System.lineSeparator() + System.lineSeparator(), failures));
        }
    }
}
