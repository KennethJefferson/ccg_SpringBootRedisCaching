package com.educba.rediscaching.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurerSupport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Redis Configuration Class
 *
 * As explained in the course:
 * "This configuration file is the heart of the application.
 * That's where the application starts running or all the configurations taken."
 *
 * This class extends CachingConfigurerSupport to customize the caching behavior.
 *
 * Key Components:
 * 1. JedisConnectionFactory - Connects to Redis server
 * 2. RedisTemplate - Wrapper for Redis operations
 * 3. CacheManager - Manages cache operations (transactions, prefixes, etc.)
 */
@Configuration
public class RedisConfiguration extends CachingConfigurerSupport {

    @Value("${spring.redis.host:127.0.0.1}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    /**
     * Jedis Connection Factory Bean
     *
     * Creates the connection to Redis server.
     * As the course explains: "This connection factory is used to connect to Redis."
     *
     * Default host: 127.0.0.1 (localhost)
     * Default port: 6379 (Redis default port)
     */
    @Bean
    public JedisConnectionFactory jedisConnectionFactory() {
        JedisConnectionFactory jedisConnectionFactory = new JedisConnectionFactory();
        jedisConnectionFactory.setHostName(redisHost);
        jedisConnectionFactory.setPort(redisPort);
        return jedisConnectionFactory;
    }

    /**
     * Redis Template Bean
     *
     * The RedisTemplate is a wrapper for JedisConnectionFactory.
     * It provides convenient operations for Redis data access.
     *
     * As the course explains:
     * "The RedisTemplate is the one which is the wrapper for the JedisConnectionFactory
     * and it says to expose the connection."
     *
     * Configuration:
     * - String key serializer for readable keys in Redis
     * - JSON value serializer for object storage
     * - Expose connection set to true
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(jedisConnectionFactory());

        // Use String serializer for keys (readable in Redis CLI)
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());

        // Use JSON serializer for values (human-readable storage)
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        redisTemplate.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());

        // Expose the connection for transactions
        redisTemplate.setExposeConnection(true);

        return redisTemplate;
    }

    /**
     * Cache Manager Bean
     *
     * The RedisCacheManager controls caching behavior.
     *
     * As the course explains:
     * "The CacheManager is the one which takes care about:
     * - Transaction awareness
     * - Use prefix or not
     * - Load remote caches on startup"
     *
     * Configuration:
     * - Transaction aware: true (cache operations participate in transactions)
     * - Entry TTL: 10 minutes (cache entries expire after 10 minutes)
     * - Null values: not cached
     * - Key prefix: used for namespace separation
     */
    @Bean
    @Override
    public CacheManager cacheManager() {
        RedisCacheConfiguration cacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                // Set cache entry time-to-live to 10 minutes
                .entryTtl(Duration.ofMinutes(10))
                // Don't cache null values
                .disableCachingNullValues()
                // Use JSON serialization for cache values
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new GenericJackson2JsonRedisSerializer()
                        )
                );

        return RedisCacheManager.builder(jedisConnectionFactory())
                .cacheDefaults(cacheConfig)
                .transactionAware()
                .build();
    }
}
