package io.github.springarchunit.fixtures.transactional.bad;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BadTransactionalService {

    @Transactional
    private void hidden() {
    }

    public void save() {
        hidden();
        saveInNewTransaction();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveInNewTransaction() {
    }
}
