package io.github.springarchunit.fixtures.boot.twoconfigs;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TwoApplications {
}

@SpringBootConfiguration
class AnotherBootConfiguration {
}
