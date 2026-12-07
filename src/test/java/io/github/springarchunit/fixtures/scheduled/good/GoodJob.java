package io.github.springarchunit.fixtures.scheduled.good;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class GoodJob {

    @Scheduled(fixedRate = 1000)
    public void run() {
    }
}

@Configuration
@EnableScheduling
class SchedulingConfig {
}
