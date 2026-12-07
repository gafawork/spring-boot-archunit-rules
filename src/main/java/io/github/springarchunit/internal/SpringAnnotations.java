package io.github.springarchunit.internal;

/**
 * Nomes totalmente qualificados das anotações do ecossistema Spring usadas pelas regras.
 * <p>
 * As anotações são referenciadas por nome para que a biblioteca não dependa do Spring em tempo de
 * compilação: as regras funcionam com qualquer versão do Spring Boot presente no projeto consumidor
 * e simplesmente não encontram nada quando um módulo (ex.: spring-retry) não está em uso.
 */
public final class SpringAnnotations {

    private SpringAnnotations() {
    }

    // Estereótipos
    public static final String COMPONENT = "org.springframework.stereotype.Component";
    public static final String CONTROLLER = "org.springframework.stereotype.Controller";
    public static final String REST_CONTROLLER = "org.springframework.web.bind.annotation.RestController";
    public static final String SERVICE = "org.springframework.stereotype.Service";
    public static final String REPOSITORY = "org.springframework.stereotype.Repository";
    public static final String CONFIGURATION = "org.springframework.context.annotation.Configuration";
    public static final String SPRING_DATA_REPOSITORY = "org.springframework.data.repository.Repository";

    // Web
    public static final String REQUEST_MAPPING = "org.springframework.web.bind.annotation.RequestMapping";

    // Async / Scheduling
    public static final String ASYNC = "org.springframework.scheduling.annotation.Async";
    public static final String ENABLE_ASYNC = "org.springframework.scheduling.annotation.EnableAsync";
    public static final String SCHEDULED = "org.springframework.scheduling.annotation.Scheduled";
    public static final String SCHEDULES = "org.springframework.scheduling.annotation.Schedules";
    public static final String ENABLE_SCHEDULING = "org.springframework.scheduling.annotation.EnableScheduling";

    // Cache
    public static final String CACHEABLE = "org.springframework.cache.annotation.Cacheable";
    public static final String CACHE_PUT = "org.springframework.cache.annotation.CachePut";
    public static final String CACHE_EVICT = "org.springframework.cache.annotation.CacheEvict";
    public static final String CACHING = "org.springframework.cache.annotation.Caching";
    public static final String ENABLE_CACHING = "org.springframework.cache.annotation.EnableCaching";

    // Retry (spring-retry e o suporte nativo do Spring Framework 7)
    public static final String RETRYABLE_SPRING_RETRY = "org.springframework.retry.annotation.Retryable";
    public static final String ENABLE_RETRY = "org.springframework.retry.annotation.EnableRetry";
    public static final String RETRYABLE_SPRING_FRAMEWORK = "org.springframework.resilience.annotation.Retryable";
    public static final String ENABLE_RESILIENT_METHODS = "org.springframework.resilience.annotation.EnableResilientMethods";

    // Transações
    public static final String TRANSACTIONAL_SPRING = "org.springframework.transaction.annotation.Transactional";
    public static final String TRANSACTIONAL_JAKARTA = "jakarta.transaction.Transactional";

    // Spring Boot
    public static final String SPRING_BOOT_APPLICATION = "org.springframework.boot.autoconfigure.SpringBootApplication";
    public static final String SPRING_BOOT_CONFIGURATION = "org.springframework.boot.SpringBootConfiguration";

    // Injeção
    public static final String AUTOWIRED = "org.springframework.beans.factory.annotation.Autowired";
    public static final String INJECT_JAKARTA = "jakarta.inject.Inject";
    public static final String INJECT_JAVAX = "javax.inject.Inject";
    public static final String RESOURCE_JAKARTA = "jakarta.annotation.Resource";
    public static final String RESOURCE_JAVAX = "javax.annotation.Resource";

    // Testes
    public static final String JUNIT_EXTEND_WITH = "org.junit.jupiter.api.extension.ExtendWith";
    public static final String JUNIT_TEST = "org.junit.jupiter.api.Test";

    /** "org.foo.Bar" -> "@Bar" */
    public static String simpleName(String annotationTypeName) {
        return "@" + annotationTypeName.substring(annotationTypeName.lastIndexOf('.') + 1);
    }

    /** ["org.foo.A", "org.foo.B"] -> "@A or @B" */
    public static String simpleNames(String... annotationTypeNames) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < annotationTypeNames.length; i++) {
            if (i > 0) {
                sb.append(" or ");
            }
            sb.append(simpleName(annotationTypeNames[i]));
        }
        return sb.toString();
    }
}
