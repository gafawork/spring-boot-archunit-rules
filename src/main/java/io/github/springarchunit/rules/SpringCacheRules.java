package io.github.springarchunit.rules;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static io.github.springarchunit.internal.SpringAnnotations.CACHEABLE;
import static io.github.springarchunit.internal.SpringAnnotations.CACHE_EVICT;
import static io.github.springarchunit.internal.SpringAnnotations.CACHE_PUT;
import static io.github.springarchunit.internal.SpringAnnotations.CACHING;
import static io.github.springarchunit.internal.SpringAnnotations.ENABLE_CACHING;
import static io.github.springarchunit.internal.SpringConditions.beProxyable;
import static io.github.springarchunit.internal.SpringConditions.containEnablingAnnotationIfFeatureIsUsed;
import static io.github.springarchunit.internal.SpringConditions.interceptedBecauseOfAnyOf;
import static io.github.springarchunit.internal.SpringConditions.methodsAnnotatedWithAnyOf;
import static io.github.springarchunit.internal.SpringConditions.notBeCalledFromWithinTheSameClass;

/**
 * Regras para {@code @Cacheable}, {@code @CachePut}, {@code @CacheEvict} e {@code @Caching}.
 */
public final class SpringCacheRules {

    private SpringCacheRules() {
    }

    private static final String[] CACHE_ANNOTATIONS = {CACHEABLE, CACHE_PUT, CACHE_EVICT, CACHING};

    @ArchTest
    public static final ArchRule CacheableMethodsAreProxyable =
            methods().that(interceptedBecauseOfAnyOf(CACHE_ANNOTATIONS))
                    .should(beProxyable())
                    .because("Spring's cache abstraction is implemented with Spring AOP proxies")
                    .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule CacheableMethodsNotCalledFromSameClass =
            methods().that(methodsAnnotatedWithAnyOf(CACHE_ANNOTATIONS))
                    .should(notBeCalledFromWithinTheSameClass())
                    .because("a self-invocation bypasses the proxy and therefore the cache")
                    .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule EnableCachingIsPresentIfCacheableMethodsExist =
            classes().should(containEnablingAnnotationIfFeatureIsUsed(CACHE_ANNOTATIONS, ENABLE_CACHING))
                    .as("@EnableCaching should be present if cache annotations are used")
                    .allowEmptyShould(true);
}
