package io.github.springarchunit.fixtures.injection.good;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConstructorInjectedService {

    private final Runnable dependency;

    public ConstructorInjectedService(Runnable dependency) {
        this.dependency = dependency;
    }
}

// Simula uma classe de teste: injeção por campo é aceita aqui.
// (o nome não termina com "Test", então o Surefire não a executa)
class FieldInjectionInTestFixture {

    @Autowired
    Runnable dependency;

    @Test
    void someTest() {
    }
}
