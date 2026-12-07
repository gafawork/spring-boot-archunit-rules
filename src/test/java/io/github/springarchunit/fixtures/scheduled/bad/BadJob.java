package io.github.springarchunit.fixtures.scheduled.bad;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Método com parâmetro e sem @EnableScheduling
@Component
public class BadJob {

    @Scheduled(fixedRate = 1000)
    public void run(String argument) {
    }
}
