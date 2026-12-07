package io.github.springarchunit.predicates;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;

import java.util.function.Predicate;

import static io.github.springarchunit.internal.SpringAnnotations.COMPONENT;
import static io.github.springarchunit.internal.SpringAnnotations.CONFIGURATION;
import static io.github.springarchunit.internal.SpringAnnotations.CONTROLLER;
import static io.github.springarchunit.internal.SpringAnnotations.REPOSITORY;
import static io.github.springarchunit.internal.SpringAnnotations.SERVICE;
import static io.github.springarchunit.internal.SpringAnnotations.SPRING_BOOT_APPLICATION;
import static io.github.springarchunit.internal.SpringAnnotations.SPRING_DATA_REPOSITORY;
import static io.github.springarchunit.predicates.SpringAnnotationPredicates.isSpringAnnotatedWith;

/**
 * Predicados prontos para os estereótipos do Spring. Tipos de anotação são sempre ignorados
 * (ex.: a própria anotação {@code @RestController} não é considerada um controller).
 */
public final class SpringComponentPredicates {

    private SpringComponentPredicates() {
    }

    public static DescribedPredicate<JavaClass> springComponent() {
        return predicate("Spring components", SpringComponentPredicates::isSpringComponent);
    }

    public static DescribedPredicate<JavaClass> springController() {
        return predicate("Spring controllers", SpringComponentPredicates::isSpringController);
    }

    public static DescribedPredicate<JavaClass> springService() {
        return predicate("Spring services", SpringComponentPredicates::isSpringService);
    }

    /** Classes com {@code @Repository} ou interfaces/classes que estendem o {@code Repository} do Spring Data. */
    public static DescribedPredicate<JavaClass> springRepository() {
        return predicate("Spring repositories", SpringComponentPredicates::isSpringRepository);
    }

    public static DescribedPredicate<JavaClass> springConfiguration() {
        return predicate("Spring configurations", SpringComponentPredicates::isSpringConfiguration);
    }

    public static DescribedPredicate<JavaClass> springBootApplication() {
        return predicate("Spring Boot application classes", SpringComponentPredicates::isSpringBootApplication);
    }

    public static boolean isSpringComponent(JavaClass c) {
        return !c.isAnnotation() && (isSpringAnnotatedWith(c, COMPONENT) || isSpringRepository(c));
    }

    public static boolean isSpringController(JavaClass c) {
        return !c.isAnnotation() && isSpringAnnotatedWith(c, CONTROLLER);
    }

    public static boolean isSpringService(JavaClass c) {
        return !c.isAnnotation() && isSpringAnnotatedWith(c, SERVICE);
    }

    public static boolean isSpringRepository(JavaClass c) {
        return !c.isAnnotation()
                && (isSpringAnnotatedWith(c, REPOSITORY) || c.isAssignableTo(SPRING_DATA_REPOSITORY));
    }

    public static boolean isSpringConfiguration(JavaClass c) {
        return !c.isAnnotation() && isSpringAnnotatedWith(c, CONFIGURATION);
    }

    public static boolean isSpringBootApplication(JavaClass c) {
        return !c.isAnnotation() && isSpringAnnotatedWith(c, SPRING_BOOT_APPLICATION);
    }

    /** Controller, service ou repository: as camadas cujas dependências são verificadas. */
    public static boolean isStereotypedComponent(JavaClass c) {
        return isSpringController(c) || isSpringService(c) || isSpringRepository(c);
    }

    private static DescribedPredicate<JavaClass> predicate(String description, Predicate<JavaClass> condition) {
        return new DescribedPredicate<JavaClass>(description) {
            @Override
            public boolean test(JavaClass input) {
                return condition.test(input);
            }
        };
    }
}
