package io.github.springarchunit.fixtures.cache.good;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

@Service
public class GoodCacheService {

    @Cacheable("users")
    public String find(String id) {
        return id;
    }
}

@Configuration
@EnableCaching
class CacheConfig {
}
