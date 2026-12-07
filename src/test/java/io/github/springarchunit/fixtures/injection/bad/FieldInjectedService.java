package io.github.springarchunit.fixtures.injection.bad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FieldInjectedService {

    @Autowired
    private Runnable dependency;
}
