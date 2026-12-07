package io.github.springarchunit;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchTests;

/**
 * Exemplo exatamente como o projeto consumidor usaria a biblioteca (aqui, apontando para os
 * fixtures "bons"). Executado pelo engine do ArchUnit para JUnit 5.
 */
@AnalyzeClasses(packages = {
        "io.github.springarchunit.fixtures.async.good",
        "io.github.springarchunit.fixtures.cache.good",
        "io.github.springarchunit.fixtures.components.good",
        "io.github.springarchunit.fixtures.controllers.good",
        "io.github.springarchunit.fixtures.retry.good",
        "io.github.springarchunit.fixtures.transactional.good",
        "io.github.springarchunit.fixtures.injection.good",
        "io.github.springarchunit.fixtures.scheduled.good"
})
class SpringRulesJUnit5Test {

    @ArchTest
    static final ArchTests springRules = ArchTests.in(SpringRules.class);
}
