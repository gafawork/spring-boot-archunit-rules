package io.github.springarchunit.rules;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static io.github.springarchunit.internal.SpringAnnotations.TRANSACTIONAL_JAKARTA;
import static io.github.springarchunit.internal.SpringAnnotations.TRANSACTIONAL_SPRING;
import static io.github.springarchunit.internal.SpringConditions.beProxyable;
import static io.github.springarchunit.internal.SpringConditions.interceptedBecauseOfAnyOf;
import static io.github.springarchunit.internal.SpringConditions.methodsAnnotatedWithAnyOf;
import static io.github.springarchunit.internal.SpringConditions.notBeCalledFromWithinTheSameClass;

/**
 * Regras para {@code @Transactional} (Spring e Jakarta). Não existe regra de "@Enable...", pois o
 * Spring Boot habilita o gerenciamento de transações automaticamente.
 */
public final class SpringTransactionalRules {

    private SpringTransactionalRules() {
    }

    private static final String[] TRANSACTIONAL = {TRANSACTIONAL_SPRING, TRANSACTIONAL_JAKARTA};

    @ArchTest
    public static final ArchRule TransactionalMethodsAreProxyable =
            methods().that(interceptedBecauseOfAnyOf(TRANSACTIONAL))
                    .should(beProxyable())
                    .because("@Transactional is implemented with Spring AOP proxies")
                    .allowEmptyShould(true);

    /**
     * Considera apenas métodos anotados diretamente: em classes anotadas com {@code @Transactional}
     * é comum (e inofensivo) um método público chamar outro.
     */
    @ArchTest
    public static final ArchRule TransactionalMethodsNotCalledFromSameClass =
            methods().that(methodsAnnotatedWithAnyOf(TRANSACTIONAL))
                    .should(notBeCalledFromWithinTheSameClass())
                    .because("a self-invocation bypasses the proxy, so the transaction settings of the called method are ignored")
                    .allowEmptyShould(true);
}
