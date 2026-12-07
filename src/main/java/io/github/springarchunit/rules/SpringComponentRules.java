package io.github.springarchunit.rules;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import java.util.function.Predicate;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static io.github.springarchunit.internal.SpringConditions.topLevelClassOf;
import static io.github.springarchunit.predicates.SpringComponentPredicates.isSpringRepository;
import static io.github.springarchunit.predicates.SpringComponentPredicates.isSpringService;
import static io.github.springarchunit.predicates.SpringComponentPredicates.isStereotypedComponent;
import static io.github.springarchunit.predicates.SpringComponentPredicates.springController;
import static io.github.springarchunit.predicates.SpringComponentPredicates.springRepository;
import static io.github.springarchunit.predicates.SpringComponentPredicates.springService;

/**
 * Regras de dependência entre as camadas Controller → Service → Repository, baseadas nos
 * estereótipos do Spring (não em nomes de pacotes).
 * <p>
 * Apenas dependências para outros controllers/services/repositories são verificadas; dependências
 * para DTOs, entidades, {@code @Component}s genéricos, {@code @Configuration}s e bibliotecas são livres.
 */
public final class SpringComponentRules {

    private SpringComponentRules() {
    }

    @ArchTest
    public static final ArchRule DependenciesOfControllers =
            classes().that(springController())
                    .should(onlyDependOnStereotypedComponentsThat("services or repositories",
                            c -> isSpringService(c) || isSpringRepository(c)))
                    .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule DependenciesOfServices =
            classes().that(springService())
                    .should(onlyDependOnStereotypedComponentsThat("services or repositories",
                            c -> isSpringService(c) || isSpringRepository(c)))
                    .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule DependenciesOfRepositories =
            classes().that(springRepository())
                    .should(onlyDependOnStereotypedComponentsThat("repositories",
                            c -> isSpringRepository(c)))
                    .allowEmptyShould(true);

    private static ArchCondition<JavaClass> onlyDependOnStereotypedComponentsThat(
            String allowedDescription, Predicate<JavaClass> allowed) {

        return new ArchCondition<JavaClass>("only depend on Spring components that are " + allowedDescription) {
            @Override
            public void check(JavaClass origin, ConditionEvents events) {
                JavaClass originTopLevel = topLevelClassOf(origin);
                for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
                    JavaClass target = dependency.getTargetClass().getBaseComponentType();
                    if (target.isAnnotation() || topLevelClassOf(target).equals(originTopLevel)) {
                        continue;
                    }
                    if (isStereotypedComponent(target) && !allowed.test(target)) {
                        events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                    }
                }
            }
        };
    }
}
