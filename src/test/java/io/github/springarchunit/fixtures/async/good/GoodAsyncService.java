package io.github.springarchunit.fixtures.async.good;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class GoodAsyncService {

    @Async
    public void run() {
    }

    @Async
    public CompletableFuture<String> compute() {
        return CompletableFuture.completedFuture("ok");
    }
}

@Configuration
@EnableAsync
class AsyncConfig {
}
