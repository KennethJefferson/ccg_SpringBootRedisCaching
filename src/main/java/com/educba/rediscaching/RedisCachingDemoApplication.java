package com.educba.rediscaching;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main Application Class for Redis Caching Demo
 *
 * The @EnableCaching annotation is crucial - Spring Boot caching is NOT activated
 * by default. This annotation enables the caching infrastructure.
 *
 * As explained in the course:
 * "Spring Boot caching is not activated by default. By using this annotation,
 * it's going to get activated."
 */
@SpringBootApplication
@EnableCaching
public class RedisCachingDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedisCachingDemoApplication.class, args);
        System.out.println("=================================================");
        System.out.println("  Redis Caching Demo Application Started!");
        System.out.println("  Make sure Redis server is running on port 6379");
        System.out.println("=================================================");
    }
}
