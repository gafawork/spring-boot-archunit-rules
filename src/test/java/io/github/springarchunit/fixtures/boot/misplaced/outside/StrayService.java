package io.github.springarchunit.fixtures.boot.misplaced.outside;

import org.springframework.stereotype.Service;

// Fora do pacote da aplicação: o component scan não encontra esta classe
@Service
public class StrayService {
}
