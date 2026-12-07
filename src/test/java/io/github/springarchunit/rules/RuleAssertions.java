package io.github.springarchunit.rules;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class RuleAssertions {

    static final String FIXTURES = "io.github.springarchunit.fixtures.";

    private RuleAssertions() {
    }

    static JavaClasses fixtures(String... subPackages) {
        String[] packages = new String[subPackages.length];
        for (int i = 0; i < subPackages.length; i++) {
            packages[i] = FIXTURES + subPackages[i];
        }
        return new ClassFileImporter().importPackages(packages);
    }

    /** Verifica que a regra falha e que o relatório menciona o trecho esperado. */
    static void assertViolated(ArchRule rule, String subPackage, String expectedInReport) {
        EvaluationResult result = rule.evaluate(fixtures(subPackage));
        assertTrue(result.hasViolation(), () -> "expected a violation of: " + rule.getDescription());
        String report = result.getFailureReport().toString();
        assertTrue(report.contains(expectedInReport),
                () -> "expected report to contain '" + expectedInReport + "' but was:\n" + report);
    }

    static void assertNotViolated(ArchRule rule, String subPackage) {
        EvaluationResult result = rule.evaluate(fixtures(subPackage));
        assertFalse(result.hasViolation(), () -> result.getFailureReport().toString());
    }
}
