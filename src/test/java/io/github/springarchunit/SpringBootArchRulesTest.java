package io.github.springarchunit;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpringBootArchRulesTest {

    private static final String F = "io.github.springarchunit.fixtures.";

    @Test
    void exposesAllRules() {
        assertEquals(21, SpringBootArchRules.all().size());
    }

    @Test
    void goodCodePassesAllRules() {
        JavaClasses classes = new ClassFileImporter().importPackages(
                F + "async.good", F + "cache.good", F + "components.good", F + "controllers.good",
                F + "retry.good", F + "transactional.good", F + "injection.good", F + "scheduled.good");

        assertDoesNotThrow(() -> SpringBootArchRules.checkAll(classes));
    }

    @Test
    void badCodeFails() {
        JavaClasses classes = new ClassFileImporter().importPackages(F + "async.bad");

        assertThrows(AssertionError.class, () -> SpringBootArchRules.checkAll(classes));
    }
}
