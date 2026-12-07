package io.github.springarchunit.rules;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import java.util.Optional;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static io.github.springarchunit.internal.SpringAnnotations.CONTROLLER;
import static io.github.springarchunit.internal.SpringAnnotations.REQUEST_MAPPING;
import static io.github.springarchunit.internal.SpringAnnotations.REST_CONTROLLER;
import static io.github.springarchunit.predicates.SpringAnnotationPredicates.isSpringAnnotatedWith;

/**
 * Regras para controllers web.
 */
public final class SpringControllerRules {

    private SpringControllerRules() {
    }

    /**
     * Detecta o erro clássico {@code @RestController("/users")}: o valor da anotação é o nome do
     * bean, não o path. Se o controller tem nome, ele também precisa de {@code @RequestMapping}.
     */
    @ArchTest
    public static final ArchRule ControllerNameWithoutRequestMapping =
            classes().that(directlyAnnotatedAsController())
                    .should(haveRequestMappingIfNamed())
                    .because("the value of @Controller/@RestController is the bean name, not the request path")
                    .allowEmptyShould(true);

    private static DescribedPredicate<JavaClass> directlyAnnotatedAsController() {
        return new DescribedPredicate<JavaClass>("are annotated with @Controller or @RestController") {
            @Override
            public boolean test(JavaClass c) {
                return !c.isAnnotation() && (c.isAnnotatedWith(CONTROLLER) || c.isAnnotatedWith(REST_CONTROLLER));
            }
        };
    }

    private static ArchCondition<JavaClass> haveRequestMappingIfNamed() {
        return new ArchCondition<JavaClass>("be annotated with @RequestMapping if a bean name is given") {
            @Override
            public void check(JavaClass c, ConditionEvents events) {
                String name = beanName(c);
                if (!name.isEmpty() && !isSpringAnnotatedWith(c, REQUEST_MAPPING)) {
                    events.add(SimpleConditionEvent.violated(c, String.format(
                            "%s is named \"%s\" but has no @RequestMapping - did you mean @RequestMapping(\"%s\")? %s",
                            c.getDescription(), name, name, c.getSourceCodeLocation())));
                }
            }
        };
    }

    private static String beanName(JavaClass c) {
        Optional<JavaAnnotation<JavaClass>> annotation = c.tryGetAnnotationOfType(REST_CONTROLLER);
        if (annotation.isEmpty()) {
            annotation = c.tryGetAnnotationOfType(CONTROLLER);
        }
        return annotation
                .flatMap(a -> a.get("value"))
                .map(Object::toString)
                .orElse("")
                .trim();
    }
}
