package com.nhnacademy.aiflyschedule.common.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CacheConfigTest {

    @Autowired
    private CacheManager cacheManager;

    @Test
    void cacheManagerBeanExists() {
        assertThat(cacheManager).isNotNull();
    }

    @Test
    void airportCodesCacheTest() {
        assertThat(cacheManager.getCache("airportCodes")).isNotNull();
    }

    @Test
    void flightsCacheTest() {
        assertThat(cacheManager.getCache("flights")).isNotNull();
    }

    @Test
    void airlineCodeTest() {
        assertThat(cacheManager.getCache("airportList")).isNotNull();
    }

    @Test
    void unExistCacheTest() {
        assertThat(cacheManager.getCache("non")).isNull();
    }



}