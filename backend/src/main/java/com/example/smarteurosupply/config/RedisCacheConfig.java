package com.example.smarteurosupply.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisCacheConfig {

        @Bean
        public RedisCacheManager cacheManager(RedisConnectionFactory factory) {

                RedisSerializer<Object> valueSerializer = RedisSerializer.json();

                RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                        .disableCachingNullValues()
                        .serializeKeysWith(
                                RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer())
                        )
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer)
                        );

                Map<String, RedisCacheConfiguration> configs = new HashMap<>();
                configs.put("users", defaultConfig.entryTtl(Duration.ofMinutes(20)));
                configs.put("sector-temperature", defaultConfig.entryTtl(Duration.ofMinutes(10)));
                configs.put("warehouse", defaultConfig.entryTtl(Duration.ofMinutes(5)));
                configs.put("warehouse-images", defaultConfig.entryTtl(Duration.ofMinutes(30)));
                configs.put("countries", defaultConfig.entryTtl(Duration.ofHours(24)));
                configs.put("cities", defaultConfig.entryTtl(Duration.ofHours(24)));
                configs.put("cities-by-country", defaultConfig.entryTtl(Duration.ofHours(24)));
                configs.put("vehicles", defaultConfig.entryTtl(Duration.ofMinutes(20)));
                configs.put("vehicle-models", defaultConfig.entryTtl(Duration.ofHours(24)));
                configs.put("vehicle-brands", defaultConfig.entryTtl(Duration.ofHours(24)));
                configs.put("companies", defaultConfig.entryTtl(Duration.ofHours(24)));
                configs.put("products", defaultConfig.entryTtl(Duration.ofMinutes(20)));
                configs.put("factories", defaultConfig.entryTtl(Duration.ofMinutes(20)));
                configs.put("factory-images", defaultConfig.entryTtl(Duration.ofMinutes(30)));
                configs.put("product-images", defaultConfig.entryTtl(Duration.ofMinutes(30)));

                return RedisCacheManager.builder(factory)
                        .cacheDefaults(defaultConfig)
                        .withInitialCacheConfigurations(configs)
                        .transactionAware()
                        .build();
        }
}