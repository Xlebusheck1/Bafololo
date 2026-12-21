package com.example.bafololo.config;

import com.example.bafololo.dto.response.BouquetResponse;
import com.example.bafololo.dto.response.FlowerResponse;
import com.example.bafololo.dto.response.OrderResponse;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisConfig implements CachingConfigurer {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper mapper) {
        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .computePrefixWith(name -> "bafololo:" + name + ":");

        var typeFactory = mapper.getTypeFactory();
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .withInitialCacheConfigurations(Map.of(
                        "flowers", jsonCache(defaults, mapper,
                                typeFactory.constructCollectionType(List.class, FlowerResponse.class), Duration.ofMinutes(10)),
                        "bouquets", jsonCache(defaults, mapper,
                                typeFactory.constructCollectionType(List.class, BouquetResponse.class), Duration.ofMinutes(2)),
                        "bouquet", jsonCache(defaults, mapper,
                                typeFactory.constructType(BouquetResponse.class), Duration.ofMinutes(2)),
                        "order", jsonCache(defaults, mapper,
                                typeFactory.constructType(OrderResponse.class), Duration.ofMinutes(1)),
                        "customerOrders", jsonCache(defaults, mapper,
                                typeFactory.constructCollectionType(List.class, OrderResponse.class), Duration.ofMinutes(1))
                ))
                .disableCreateOnMissingCache()
                .build();
    }

    private RedisCacheConfiguration jsonCache(RedisCacheConfiguration defaults, ObjectMapper mapper,
                                              JavaType type, Duration ttl) {
        return defaults.entryTtl(ttl).serializeValuesWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new JacksonJsonRedisSerializer<>(mapper, type)));
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }
}
