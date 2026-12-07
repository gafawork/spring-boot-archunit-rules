package io.github.springarchunit.fixtures.retry.bad;

import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

// Classe final, chamada interna e sem @EnableRetry
@Service
public final class BadRetryService {

    @Retryable
    public void callRemote() {
    }

    public void process() {
        callRemote();
    }
}
