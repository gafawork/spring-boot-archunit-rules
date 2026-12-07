package io.github.springarchunit.rules;

import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static io.github.springarchunit.internal.SpringAnnotations.ENABLE_SCHEDULING;
import static io.github.springarchunit.internal.SpringAnnotations.SCHEDULED;
import static io.github.springarchunit.internal.SpringAnnotations.SCHEDULES;
import static io.github.springarchunit.internal.SpringConditions.containEnablingAnnotationIfFeatureIsUsed;
import static io.github.springarchunit.internal.SpringConditions.methodsAnnotatedWithAnyOf;

/**
 * Regras para {@code @Scheduled}.
 */
public final class SpringScheduledRules {

    private SpringScheduledRules() {
    }

    @ArchTest
    public static final ArchRule EnableSchedulingIsPresentIfScheduledMethodsExist =
            classes().should(containEnablingAnnotationIfFeatureIsUsed(new String[]{SCHEDULED, SCHEDULES}, ENABLE_SCHEDULING))
                    .as("@EnableScheduling should be present if @Scheduled is used")
                    .allowEmptyShould(true);

    /** O Spring não sabe o que passar como argumento para um método agendado e falha na inicialização. */
    @ArchTest
    public static final ArchRule ScheduledMethodsHaveNoParameters =
            methods().that(methodsAnnotatedWithAnyOf(SCHEDULED, SCHEDULES))
                    .should(haveNoParameters())
                    .because("Spring cannot supply arguments to scheduled methods")
                    .allowEmptyShould(true);

    private static ArchCondition<JavaMethod> haveNoParameters() {
        return new ArchCondition<JavaMethod>("have no parameters") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                if (!method.getRawParameterTypes().isEmpty()) {
                    events.add(SimpleConditionEvent.violated(method, String.format(
                            "%s has parameters %s", method.getDescription(), method.getSourceCodeLocation())));
                }
            }
        };
    }
}
