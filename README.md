# spring-boot-archunit-rules

Biblioteca de regras [ArchUnit](https://www.archunit.org/) reutilizáveis para aplicações **Spring Boot**,
inspirada no projeto [archunit-spring](https://github.com/rweisleder/archunit-spring).

Você adiciona a dependência no seu projeto Spring Boot, escreve **uma** classe de teste e todas as regras
passam a rodar junto com o `mvn test` / `gradle test`.

## Por que usar

As regras pegam erros que compilam e sobem sem aviso, mas não funcionam:

- `@Transactional`, `@Async`, `@Cacheable` ou `@Retryable` em método `private`/`final`/`static`, ou em classe `final`: o proxy do Spring não intercepta e a anotação é ignorada.
- Chamada interna (`this.metodo()`) a um método `@Async`/`@Cacheable`/`@Transactional`: passa por fora do proxy.
- `@Async`, `@Scheduled`, `@Cacheable` ou `@Retryable` sem o `@Enable...` correspondente.
- `@RestController("/users")`: o valor vira o nome do bean, não o path.
- Classes fora do pacote da `@SpringBootApplication`, que o component scan não encontra.
- Camadas invertidas (service dependendo de controller, repository dependendo de service).

## Instalação

### 1. Publicar a biblioteca

Localmente:

```bash
mvn clean install
```

Ou no repositório da empresa (Nexus/Artifactory/GitHub Packages): configure o `distributionManagement`
(já existe um modelo comentado no `pom.xml`) e rode `mvn deploy`.

### 2. Adicionar no projeto Spring Boot (escopo de teste)

Maven:

```xml
<dependency>
    <groupId>io.github.springarchunit</groupId>
    <artifactId>spring-boot-archunit-rules</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <scope>test</scope>
</dependency>
```

Gradle:

```groovy
testImplementation 'io.github.springarchunit:spring-boot-archunit-rules:1.0.0-SNAPSHOT'
```

Ela já traz o `archunit-junit5` como dependência transitiva. A biblioteca **não depende do Spring**:
as anotações são reconhecidas pelo nome, então funciona com a versão de Spring Boot que o seu projeto usa,
e regras de módulos que você não usa (por exemplo spring-retry) simplesmente não acusam nada.

## Uso

### Todas as regras (JUnit 5)

```java
package com.minhaempresa.app;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchTests;
import io.github.springarchunit.SpringRules;

@AnalyzeClasses(packagesOf = MinhaAplicacao.class, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchTests springRules = ArchTests.in(SpringRules.class);
}
```

### Só alguns grupos ou regras

```java
@AnalyzeClasses(packagesOf = MinhaAplicacao.class, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchTests async = ArchTests.in(SpringAsyncRules.class);

    @ArchTest
    static final ArchRule semInjecaoPorCampo = SpringInjectionRules.NoFieldInjection;

    @ArchTest
    static final ArchRule transacoes = SpringTransactionalRules.TransactionalMethodsAreProxyable;
}
```

### Sem o runner do JUnit 5 (JUnit 4, TestNG, teste comum)

```java
JavaClasses classes = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("com.minhaempresa.app");

SpringBootArchRules.checkAll(classes);                       // todas
SpringBootArchRules.check(classes, List.of(SpringCacheRules.CacheableMethodsAreProxyable)); // algumas
```

### Escrever regras próprias com os predicados

```java
import static io.github.springarchunit.predicates.SpringComponentPredicates.springController;
import static io.github.springarchunit.predicates.SpringAnnotationPredicates.springAnnotatedWith;

@ArchTest
static final ArchRule controllersNoPacoteWeb =
        classes().that(springController()).should().resideInAPackage("..web..");

@ArchTest
static final ArchRule semTransactionalEmController =
        noMethods().that().areDeclaredInClassesThat(springController())
                .should().beAnnotatedWith("org.springframework.transaction.annotation.Transactional");
```

`springAnnotatedWith(...)` reconhece anotações do jeito que o Spring reconhece: diretas ou como
meta-anotação (`@RestController` conta como `@Controller` e `@Component`, e uma anotação sua marcada
com `@Service` conta como `@Service`).

## Regras disponíveis

| Classe | Regra | O que verifica |
|---|---|---|
| `SpringAsyncRules` | `AsyncMethodsAreProxyable` | Métodos `@Async` não podem ser private/static/final nem estar em classe final |
| | `AsyncMethodsHaveSuitableReturnType` | `@Async` retorna `void` ou `Future` (`CompletableFuture`…) |
| | `AsyncMethodsNotCalledFromSameClass` | `@Async` não é chamado de dentro da própria classe |
| | `EnableAsyncIsPresentIfAsyncMethodsExist` | Existe `@EnableAsync` se `@Async` for usado |
| `SpringCacheRules` | `CacheableMethodsAreProxyable` | Idem para `@Cacheable`, `@CachePut`, `@CacheEvict` e `@Caching` |
| | `CacheableMethodsNotCalledFromSameClass` | Sem chamada interna a métodos de cache |
| | `EnableCachingIsPresentIfCacheableMethodsExist` | Existe `@EnableCaching` |
| `SpringComponentRules` | `DependenciesOfControllers` | Controllers só dependem de services/repositories (entre os estereótipos) |
| | `DependenciesOfServices` | Services só dependem de services/repositories |
| | `DependenciesOfRepositories` | Repositories só dependem de repositories |
| `SpringControllerRules` | `ControllerNameWithoutRequestMapping` | `@RestController("x")` exige `@RequestMapping` |
| `SpringScheduledRules` | `EnableSchedulingIsPresentIfScheduledMethodsExist` | Existe `@EnableScheduling` |
| | `ScheduledMethodsHaveNoParameters` | Métodos `@Scheduled` não têm parâmetros |
| `SpringRetryRules` | `RetryableMethodsAreProxyable` | `@Retryable` (spring-retry e Spring Framework 7) é interceptável |
| | `RetryableMethodsNotCalledFromSameClass` | Sem chamada interna a `@Retryable` |
| | `EnableRetryIsPresentIfRetryableMethodsExist` | `@EnableRetry` (spring-retry) ou `@EnableResilientMethods` (Spring 7) |
| `SpringTransactionalRules` | `TransactionalMethodsAreProxyable` | `@Transactional` (Spring e Jakarta) é interceptável |
| | `TransactionalMethodsNotCalledFromSameClass` | Sem chamada interna a método anotado com `@Transactional` |
| `SpringInjectionRules` | `NoFieldInjection` | Sem `@Autowired`/`@Inject`/`@Resource` em campos (classes de teste são ignoradas) |
| `SpringBootRules` | `AllTypesInApplicationPackage` | Tudo dentro do pacote da `@SpringBootApplication` |
| | `ApplicationHasOnlyOneSpringBootConfiguration` | No máximo uma `@SpringBootConfiguration` |

Os nomes e o comportamento seguem o archunit-spring. Foram acrescentados aqui: `SpringTransactionalRules`,
`SpringInjectionRules`, `ScheduledMethodsHaveNoParameters`, o suporte a `@CachePut`/`@CacheEvict`/`@Caching`
e o `@Retryable` nativo do Spring Framework 7.

### Detalhes de comportamento

- **Anotação na classe**: para `@Transactional`, `@Async`, `@Cacheable` etc. colocadas na classe, a regra de
  "proxyable" verifica todos os métodos públicos não estáticos. A regra de chamada interna considera só
  métodos anotados diretamente, porque em classes `@Transactional` é normal um método público chamar outro.
- **Camadas**: as regras de `SpringComponentRules` olham só dependências para *outros* controllers, services
  e repositories. DTOs, entidades, `@Component`s genéricos, `@Configuration`s e bibliotecas são livres.
  Repositórios Spring Data (interfaces que estendem `Repository`) contam como repositories.
- **Kotlin**: classes Kotlin são `final` por padrão. Sem o plugin `kotlin-spring` (all-open), as regras de
  "proxyable" vão acusar, e isso é correto.
- **Testes**: use `ImportOption.DoNotIncludeTests` para não analisar classes de teste (configurações de
  teste com `@SpringBootConfiguration`, por exemplo, contariam na regra de configuração única).

## Adotar em projeto legado

Para não quebrar o build de uma vez, use o *freeze* do ArchUnit: as violações atuais ficam registradas
e só violações novas fazem o teste falhar.

```java
@ArchTest
static final ArchRule semInjecaoPorCampo = FreezingArchRule.freeze(SpringInjectionRules.NoFieldInjection);
```

## Compatibilidade

- Java 17+
- ArchUnit 1.4.x
- Spring Boot 3.x (os testes da biblioteca usam o 3.5). Como as anotações são referenciadas pelo nome,
  a biblioteca também deve funcionar com Spring Boot 4; se o seu projeto usa JUnit 6, alinhe a versão
  do `archunit-junit5` com a que o seu projeto suporta.

## Estrutura

```
src/main/java/io/github/springarchunit/
├── SpringRules.java              # agregador para @AnalyzeClasses (JUnit 5)
├── SpringBootArchRules.java      # API programática: all(), checkAll(), check()
├── predicates/                   # SpringAnnotationPredicates, SpringComponentPredicates
├── rules/                        # uma classe por grupo de regras
└── internal/                     # nomes das anotações e condições compartilhadas
src/test/java/.../fixtures/       # código de exemplo "bom" e "ruim" para cada regra
```
