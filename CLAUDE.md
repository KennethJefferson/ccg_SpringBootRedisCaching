# CLAUDE.md - AI Assistant Instructions

## Project Overview

This is a Spring Boot Redis Caching Demo application that demonstrates:
- Redis cache integration using Jedis client
- Spring caching annotations (@Cacheable, @CachePut, @CacheEvict, @CacheConfig)
- Redis configuration with JedisConnectionFactory, RedisTemplate, and CacheManager

## Tech Stack

- **Java 11**
- **Spring Boot 2.7.18**
- **Spring Data Redis** with **Jedis** client
- **Spring Data JPA**
- **H2 Database** (default, in-memory)
- **MySQL** (optional, configuration provided)
- **Maven**

## Project Structure

```
src/main/java/com/educba/rediscaching/
├── RedisCachingDemoApplication.java    # Main class with @EnableCaching
├── config/
│   └── RedisConfiguration.java         # Redis beans (JedisConnectionFactory, RedisTemplate, CacheManager)
├── controller/
│   └── EmployeeController.java         # REST API endpoints
├── dto/
│   └── Employee.java                   # JPA Entity (must implement Serializable for Redis)
├── repository/
│   └── EmployeeRepository.java         # Spring Data JPA repository
└── service/
    └── EmployeeService.java            # Business logic with caching annotations
```

## Key Concepts

### 1. Enable Caching
```java
@SpringBootApplication
@EnableCaching  // Required to activate Spring's caching infrastructure
public class RedisCachingDemoApplication { }
```

### 2. Redis Configuration Beans
- **JedisConnectionFactory**: Connects to Redis server (host:port)
- **RedisTemplate**: Wrapper for Redis operations with serializers
- **CacheManager**: Manages cache behavior (TTL, transactions, prefixes)

### 3. Caching Annotations
- `@Cacheable(value, key)` - Cache method results
- `@CachePut(value, key)` - Update cache after method execution
- `@CacheEvict(value, key/allEntries)` - Remove from cache
- `@CacheConfig(cacheNames)` - Class-level cache settings

### 4. Entity Requirements
Entities stored in Redis must implement `Serializable`:
```java
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;
    // ...
}
```

## Running the Application

### Prerequisites
1. Redis server running on localhost:6379
2. Java 11+
3. Maven

### Commands
```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Test
curl http://localhost:8080/api/employees
```

## API Endpoints

| Method | Endpoint | Description | Caching |
|--------|----------|-------------|---------|
| GET | /api/employees | Get all | @Cacheable |
| GET | /api/employees/{id} | Get by ID | @Cacheable |
| POST | /api/employees | Create | @CacheEvict (list) |
| PUT | /api/employees/{id} | Update | @CachePut |
| DELETE | /api/employees/{id} | Delete | @CacheEvict |

## Testing Cache Behavior

1. First GET request → ~2 seconds (DB hit)
2. Second GET request → ~5ms (cache hit)
3. DELETE /api/employees/cache → clears all caches
4. Next GET request → ~2 seconds again (cache miss)

## Configuration

Key settings in `application.properties`:
```properties
spring.redis.host=127.0.0.1
spring.redis.port=6379
spring.cache.redis.time-to-live=600000  # 10 minutes
```

## Common Issues

1. **Redis Connection Error**: Ensure Redis server is running
2. **Cache Not Working**: Verify @EnableCaching is present
3. **Serialization Error**: Entity must implement Serializable

## Modifying This Project

When making changes:
1. New entities must implement `Serializable`
2. Add appropriate caching annotations to service methods
3. Consider cache invalidation strategy for new features
4. Update tests to verify cache behavior
