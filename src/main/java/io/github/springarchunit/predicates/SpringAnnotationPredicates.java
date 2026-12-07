package io.github.springarchunit.predicates;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.properties.CanBeAnnotated;

import java.lang.annotation.Annotation;

import static io.github.springarchunit.internal.SpringAnnotations.simpleName;
import static io.github.springarchunit.internal.SpringAnnotations.simpleNames;

/**
 * Predicados que reconhecem anotações da mesma forma que o Spring: diretamente ou como
 * meta-anotação (ex.: {@code @RestController} é reconhecido como {@code @Controller} e
 * {@code @Component}; uma anotação própria marcada com {@code @Service} conta como {@code @Service}).
 */
public final class SpringAnnotationPredicates {

    private SpringAnnotationPredicates() {
    }

    public static <T extends CanBeAnnotated> DescribedPredicate<T> springAnnotatedWith(Class<? extends Annotation> annotationType) {
        return springAnnotatedWith(annotationType.getName());
    }

    public static <T extends CanBeAnnotated> DescribedPredicate<T> springAnnotatedWith(String annotationTypeName) {
        return new DescribedPredicate<T>("annotated with " + simpleName(annotationTypeName)) {
            @Override
            public boolean test(T input) {
                return isSpringAnnotatedWith(input, annotationTypeName);
            }
        };
    }

    public static <T extends CanBeAnnotated> DescribedPredicate<T> springAnnotatedWithAnyOf(String... annotationTypeNames) {
        return new DescribedPredicate<T>("annotated with " + simpleNames(annotationTypeNames)) {
            @Override
            public boolean test(T input) {
                return isSpringAnnotatedWithAnyOf(input, annotationTypeNames);
            }
        };
    }

    public static boolean isSpringAnnotatedWith(CanBeAnnotated element, String annotationTypeName) {
        return element.isAnnotatedWith(annotationTypeName) || element.isMetaAnnotatedWith(annotationTypeName);
    }

    public static boolean isSpringAnnotatedWithAnyOf(CanBeAnnotated element, String... annotationTypeNames) {
        for (String name : annotationTypeNames) {
            if (isSpringAnnotatedWith(element, name)) {
                return true;
            }
        }
        return false;
    }
}
