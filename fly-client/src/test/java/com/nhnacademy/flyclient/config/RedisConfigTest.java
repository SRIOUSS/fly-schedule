package com.nhnacademy.flyclient.config;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RedisConfigTest {

    private final RedisConfig redisConfig = new RedisConfig();

    @Test
    void redisTemplateBeanExists() {
        RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
        RedisTemplate<String, String> redisTemplate = redisConfig.redisTemplate(factory);
        assertThat(redisTemplate).isNotNull();
    }

    @Test
    void redisTemplateKeySerializer() {
        RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
        RedisTemplate<String, String> redisTemplate = redisConfig.redisTemplate(factory);
        assertThat(redisTemplate.getKeySerializer()).isInstanceOf(StringRedisSerializer.class);
    }

    @Test
    void redisTemplateValueSerializer() {
        RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
        RedisTemplate<String, String> redisTemplate = redisConfig.redisTemplate(factory);
        assertThat(redisTemplate.getValueSerializer()).isInstanceOf(StringRedisSerializer.class);
    }

    @Test
    void redisTemplateHashKeySerializer() {
        RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
        RedisTemplate<String, String> redisTemplate = redisConfig.redisTemplate(factory);
        assertThat(redisTemplate.getHashKeySerializer()).isInstanceOf(StringRedisSerializer.class);
    }

    @Test
    void redisTemplateHashValueSerializer() {
        RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
        RedisTemplate<String, String> redisTemplate = redisConfig.redisTemplate(factory);
        assertThat(redisTemplate.getHashValueSerializer()).isInstanceOf(StringRedisSerializer.class);
    }

    @Test
    void redisJsonMapperBeanExists() {
        assertThat(redisConfig.redisJsonMapper()).isNotNull();
    }

    @Test
    void redisJsonMapperSerialize() {
        record TestDto(String key, String value) {}
        JsonMapper mapper = redisConfig.redisJsonMapper();

        String json = mapper.writeValueAsString(new TestDto("hello", "world"));
        TestDto result = mapper.readValue(json, TestDto.class);

        assertThat(result.key()).isEqualTo("hello");
        assertThat(result.value()).isEqualTo("world");
    }
}