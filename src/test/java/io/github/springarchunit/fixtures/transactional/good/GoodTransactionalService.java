package io.github.springarchunit.fixtures.transactional.good;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Transactional na classe: chamadas internas entre métodos públicos são permitidas
@Service
@Transactional
public class GoodTransactionalService {

    public void save() {
        validate();
    }

    public void validate() {
    }

    private void helper() {
    }
}
