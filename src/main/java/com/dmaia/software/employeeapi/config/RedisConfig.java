package com.dmaia.software.employeeapi.config;

import com.dmaia.software.provider.model.AddressResponseVO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration(proxyBeanMethods = false)
public class RedisConfig {

    @Bean
    RedisTemplate<String, AddressResponseVO> redisTemplate(RedisConnectionFactory connectionFactory) {
        var addresses = new JacksonJsonRedisSerializer<>(AddressResponseVO.class);
        var template = new RedisTemplate<String, AddressResponseVO>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(StringRedisSerializer.UTF_8);
        template.setHashKeySerializer(StringRedisSerializer.UTF_8);
        template.setValueSerializer(addresses);
        template.setHashValueSerializer(addresses);
        return template;
    }
}
