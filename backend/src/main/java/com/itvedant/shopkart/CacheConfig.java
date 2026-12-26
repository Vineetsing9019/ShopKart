package com.itvedant.shopkart;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Turns on Spring Cache (@Cacheable / @CacheEvict). The cache itself is Caffeine,
 * set up in application.properties (spring.cache.*).
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
