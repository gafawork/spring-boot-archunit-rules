package io.github.springarchunit.rules;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static io.github.springarchunit.internal.SpringAnnotations.SPRING_BOOT_CONFIGURATION;
import static io.github.springarchunit.predicates.SpringAnnotationPredicates.isSpringAnnotatedWith;
import static io.github.springarchunit.predicates.SpringComponentPredicates.isSpringBootApplication;

/**
 * Regras gerais de aplicações Spring Boot.
 */
public final class SpringBootRules {

    private SpringBootRules() {
    }

    /**
     * Todas as classes devem estar no pacote da classe {@code @SpringBootApplication} ou em
     * sub-pacotes; caso contrário não são encontradas pelo component scan / entity scan.
     * Se nenhuma classe {@code @SpringBootApplication} for importada, a regra não acusa nada.
     */
    @ArchTest
    public static final ArchRule AllTypesInApplicationPackage =
            classes().should(resideInThePackageOfTheApplicationClass())
                    .because("component scanning only covers the package of the @SpringBootApplication class and its sub-packages")
                    .allowEmptyShould(true);

    /** No máximo uma classe {@code @SpringBootConfiguration} (inclui {@code @SpringBootApplication}). */
    @ArchTest
    public static final ArchRule ApplicationHasOnlyOneSpringBootConfiguration =
            classes().should(notContainMoreThanOneSpringBootConfiguration())
                    .as("the application should contain at most one @SpringBootConfiguration")
                    .because("@SpringBootTest and slice tests fail to find a unique configuration otherwise")
                    .allowEmptyShould(true);

    private static ArchCondition<JavaClass> resideInThePackageOfTheApplicationClass() {
        return new ArchCondition<JavaClass>("reside in the package of the @SpringBootApplication class or a sub-package") {
            private final Set<String> applicationPackages = new TreeSet<>();

            @Override
            public void init(Collection<JavaClass> allClasses) {
                applicationPackages.clear();
                for (JavaClass c : allClasses) {
                    if (isSpringBootApplication(c)) {
                        applicationPackages.add(c.getPackageName());
                    }
                }
            }

            @Override
            public void check(JavaClass c, ConditionEvents events) {
                if (applicationPackages.isEmpty()) {
                    return;
                }
                String pkg = c.getPackageName();
                for (String appPackage : applicationPackages) {
                    if (appPackage.isEmpty() || pkg.equals(appPackage) || pkg.startsWith(appPackage + ".")) {
                        return;
                    }
                }
                events.add(SimpleConditionEvent.violated(c, String.format(
                        "%s is outside of the application package(s) %s %s",
                        c.getDescription(), applicationPackages, c.getSourceCodeLocation())));
            }
        };
    }

    private static ArchCondition<JavaClass> notContainMoreThanOneSpringBootConfiguration() {
        return new ArchCondition<JavaClass>("contain at most one @SpringBootConfiguration") {
            private final List<String> configurations = new ArrayList<>();

            @Override
            public void init(Collection<JavaClass> allClasses) {
                configurations.clear();
                for (JavaClass c : allClasses) {
                    if (!c.isAnnotation() && isSpringAnnotatedWith(c, SPRING_BOOT_CONFIGURATION)) {
                        configurations.add(c.getName());
                    }
                }
            }

            @Override
            public void check(JavaClass item, ConditionEvents events) {
                // avaliação global em finish()
            }

            @Override
            public void finish(ConditionEvents events) {
                if (configurations.size() > 1) {
                    events.add(SimpleConditionEvent.violated(configurations,
                            "found " + configurations.size() + " classes annotated with @SpringBootConfiguration: " + configurations));
                }
            }
        };
    }
}
