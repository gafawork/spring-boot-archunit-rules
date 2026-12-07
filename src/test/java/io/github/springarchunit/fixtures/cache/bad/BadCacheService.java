package io.github.springarchunit.fixtures.cache.bad;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

// Classe final, chamada interna e sem @EnableCaching
@Service
public final class BadCacheService {

    @Cacheable("users")
    public String find(String id) {
        return id;
    }

    public String findTwice(String id) {
        return find(id) + find(id);
    }
}
