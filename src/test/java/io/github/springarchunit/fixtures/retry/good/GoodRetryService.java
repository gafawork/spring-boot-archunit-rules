package io.github.springarchunit.fixtures.retry.good;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class GoodRetryService {

    @Retryable
    public void callRemote() {
    }
}

@Configuration
@EnableRetry
class RetryConfig {
}
