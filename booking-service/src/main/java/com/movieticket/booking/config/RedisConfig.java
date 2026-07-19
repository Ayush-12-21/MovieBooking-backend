package com.movieticket.booking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    /**
     * Spring Boot's RedisAutoConfiguration already registers its own bean
     * named "stringRedisTemplate" (type StringRedisTemplate, which IS a
     * RedisTemplate<String, String>). Without an explicit name + @Primary,
     * that bean and this one both match RedisTemplate<String, String> at
     * injection points, causing a NoUniqueBeanDefinitionException. Naming
     * this bean explicitly and marking it @Primary removes the ambiguity.
     */
    @Bean(name = "seatLockRedisTemplate")
    @Primary
    public RedisTemplate<String, String> seatLockRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }
}
