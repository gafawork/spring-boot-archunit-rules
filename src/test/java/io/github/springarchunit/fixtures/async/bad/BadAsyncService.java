package io.github.springarchunit.fixtures.async.bad;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

// Sem @EnableAsync em lugar nenhum
@Service
public class BadAsyncService {

    @Async
    public final void finalMethod() {
    }

    @Async
    public String wrongReturnType() {
        return "perdido";
    }

    @Async
    public void fireAndForget() {
    }

    public void caller() {
        fireAndForget();
    }
}
