package io.github.springarchunit;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchTests;
import io.github.springarchunit.rules.SpringAsyncRules;
import io.github.springarchunit.rules.SpringBootRules;
import io.github.springarchunit.rules.SpringCacheRules;
import io.github.springarchunit.rules.SpringComponentRules;
import io.github.springarchunit.rules.SpringControllerRules;
import io.github.springarchunit.rules.SpringInjectionRules;
import io.github.springarchunit.rules.SpringRetryRules;
import io.github.springarchunit.rules.SpringScheduledRules;
import io.github.springarchunit.rules.SpringTransactionalRules;

/**
 * Agrupa todas as regras para uso com JUnit 5:
 *
 * <pre>{@code
 * @AnalyzeClasses(packagesOf = MinhaAplicacao.class, importOptions = ImportOption.DoNotIncludeTests.class)
 * class ArchitectureTest {
 *     @ArchTest
 *     static final ArchTests spring = ArchTests.in(SpringRules.class);
 * }
 * }</pre>
 *
 * Para usar só um grupo, referencie a classe do grupo, ex.: {@code ArchTests.in(SpringAsyncRules.class)},
 * ou uma regra isolada, ex.: {@code SpringAsyncRules.AsyncMethodsAreProxyable}.
 */
public final class SpringRules {

    private SpringRules() {
    }

    @ArchTest
    public static final ArchTests async = ArchTests.in(SpringAsyncRules.class);

    @ArchTest
    public static final ArchTests cache = ArchTests.in(SpringCacheRules.class);

    @ArchTest
    public static final ArchTests components = ArchTests.in(SpringComponentRules.class);

    @ArchTest
    public static final ArchTests controllers = ArchTests.in(SpringControllerRules.class);

    @ArchTest
    public static final ArchTests scheduling = ArchTests.in(SpringScheduledRules.class);

    @ArchTest
    public static final ArchTests retry = ArchTests.in(SpringRetryRules.class);

    @ArchTest
    public static final ArchTests transactions = ArchTests.in(SpringTransactionalRules.class);

    @ArchTest
    public static final ArchTests injection = ArchTests.in(SpringInjectionRules.class);

    @ArchTest
    public static final ArchTests boot = ArchTests.in(SpringBootRules.class);
}
