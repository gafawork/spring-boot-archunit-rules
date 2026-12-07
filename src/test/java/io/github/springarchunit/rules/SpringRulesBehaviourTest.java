package io.github.springarchunit.rules;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.github.springarchunit.rules.RuleAssertions.assertNotViolated;
import static io.github.springarchunit.rules.RuleAssertions.assertViolated;

class SpringRulesBehaviourTest {

    @Nested
    class Async {
        @Test
        void proxyable() {
            assertViolated(SpringAsyncRules.AsyncMethodsAreProxyable, "async.bad", "finalMethod");
            assertNotViolated(SpringAsyncRules.AsyncMethodsAreProxyable, "async.good");
        }

        @Test
        void returnType() {
            assertViolated(SpringAsyncRules.AsyncMethodsHaveSuitableReturnType, "async.bad", "wrongReturnType");
            assertNotViolated(SpringAsyncRules.AsyncMethodsHaveSuitableReturnType, "async.good");
        }

        @Test
        void selfInvocation() {
            assertViolated(SpringAsyncRules.AsyncMethodsNotCalledFromSameClass, "async.bad", "fireAndForget");
            assertNotViolated(SpringAsyncRules.AsyncMethodsNotCalledFromSameClass, "async.good");
        }

        @Test
        void enableAsync() {
            assertViolated(SpringAsyncRules.EnableAsyncIsPresentIfAsyncMethodsExist, "async.bad", "@EnableAsync");
            assertNotViolated(SpringAsyncRules.EnableAsyncIsPresentIfAsyncMethodsExist, "async.good");
        }
    }

    @Nested
    class Cache {
        @Test
        void proxyable() {
            assertViolated(SpringCacheRules.CacheableMethodsAreProxyable, "cache.bad", "final class");
            assertNotViolated(SpringCacheRules.CacheableMethodsAreProxyable, "cache.good");
        }

        @Test
        void selfInvocation() {
            assertViolated(SpringCacheRules.CacheableMethodsNotCalledFromSameClass, "cache.bad", "findTwice");
            assertNotViolated(SpringCacheRules.CacheableMethodsNotCalledFromSameClass, "cache.good");
        }

        @Test
        void enableCaching() {
            assertViolated(SpringCacheRules.EnableCachingIsPresentIfCacheableMethodsExist, "cache.bad", "@EnableCaching");
            assertNotViolated(SpringCacheRules.EnableCachingIsPresentIfCacheableMethodsExist, "cache.good");
        }
    }

    @Nested
    class Components {
        @Test
        void controllers() {
            assertViolated(SpringComponentRules.DependenciesOfControllers, "components.bad", "OtherController");
            assertNotViolated(SpringComponentRules.DependenciesOfControllers, "components.good");
        }

        @Test
        void services() {
            assertViolated(SpringComponentRules.DependenciesOfServices, "components.bad", "OrderController");
            assertNotViolated(SpringComponentRules.DependenciesOfServices, "components.good");
        }

        @Test
        void repositories() {
            assertViolated(SpringComponentRules.DependenciesOfRepositories, "components.bad", "OrderService");
            assertNotViolated(SpringComponentRules.DependenciesOfRepositories, "components.good");
        }
    }

    @Nested
    class Controllers {
        @Test
        void namedControllerNeedsRequestMapping() {
            assertViolated(SpringControllerRules.ControllerNameWithoutRequestMapping, "controllers.bad", "@RequestMapping(\"/users\")");
            assertNotViolated(SpringControllerRules.ControllerNameWithoutRequestMapping, "controllers.good");
        }
    }

    @Nested
    class Scheduling {
        @Test
        void enableScheduling() {
            assertViolated(SpringScheduledRules.EnableSchedulingIsPresentIfScheduledMethodsExist, "scheduled.bad", "@EnableScheduling");
            assertNotViolated(SpringScheduledRules.EnableSchedulingIsPresentIfScheduledMethodsExist, "scheduled.good");
        }

        @Test
        void noParameters() {
            assertViolated(SpringScheduledRules.ScheduledMethodsHaveNoParameters, "scheduled.bad", "run(java.lang.String)");
            assertNotViolated(SpringScheduledRules.ScheduledMethodsHaveNoParameters, "scheduled.good");
        }
    }

    @Nested
    class Retry {
        @Test
        void proxyable() {
            assertViolated(SpringRetryRules.RetryableMethodsAreProxyable, "retry.bad", "final class");
            assertNotViolated(SpringRetryRules.RetryableMethodsAreProxyable, "retry.good");
        }

        @Test
        void selfInvocation() {
            assertViolated(SpringRetryRules.RetryableMethodsNotCalledFromSameClass, "retry.bad", "process");
            assertNotViolated(SpringRetryRules.RetryableMethodsNotCalledFromSameClass, "retry.good");
        }

        @Test
        void enableRetry() {
            assertViolated(SpringRetryRules.EnableRetryIsPresentIfRetryableMethodsExist, "retry.bad", "@EnableRetry");
            assertNotViolated(SpringRetryRules.EnableRetryIsPresentIfRetryableMethodsExist, "retry.good");
        }
    }

    @Nested
    class Transactions {
        @Test
        void proxyable() {
            assertViolated(SpringTransactionalRules.TransactionalMethodsAreProxyable, "transactional.bad", "is private");
            assertNotViolated(SpringTransactionalRules.TransactionalMethodsAreProxyable, "transactional.good");
        }

        @Test
        void selfInvocation() {
            assertViolated(SpringTransactionalRules.TransactionalMethodsNotCalledFromSameClass, "transactional.bad", "saveInNewTransaction");
            assertNotViolated(SpringTransactionalRules.TransactionalMethodsNotCalledFromSameClass, "transactional.good");
        }
    }

    @Nested
    class Injection {
        @Test
        void noFieldInjection() {
            assertViolated(SpringInjectionRules.NoFieldInjection, "injection.bad", "dependency");
            assertNotViolated(SpringInjectionRules.NoFieldInjection, "injection.good");
        }
    }

    @Nested
    class Boot {
        @Test
        void allTypesInApplicationPackage() {
            assertViolated(SpringBootRules.AllTypesInApplicationPackage, "boot.misplaced", "StrayService");
            assertNotViolated(SpringBootRules.AllTypesInApplicationPackage, "boot.good");
        }

        @Test
        void onlyOneSpringBootConfiguration() {
            assertViolated(SpringBootRules.ApplicationHasOnlyOneSpringBootConfiguration, "boot.twoconfigs", "AnotherBootConfiguration");
            assertNotViolated(SpringBootRules.ApplicationHasOnlyOneSpringBootConfiguration, "boot.good");
        }
    }
}
