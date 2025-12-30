# Spring Boot Redis Caching Demo

A complete Spring Boot application demonstrating Redis cache integration with Jedis client. This project was created based on the "Java Spring Boot - Complete Course Bundle" lectures on Spring Boot Caching using Redis.

## Project Overview

**What is Caching?**

As explained in the course:
> "Caching is nothing but storing the data in a place where it is apart from the database. It's a strategy aimed at tackling the main storage problem - the bigger the storage, the slower it will be."

Spring provides an abstract caching framework where third-party implementations (like Redis) handle the actual storage. This project demonstrates how to integrate Redis caching with Spring Boot.

## Features

- ✅ Redis cache integration using Jedis client
- ✅ Complete Redis configuration (JedisConnectionFactory, RedisTemplate, CacheManager)
- ✅ All Spring caching annotations demonstrated:
  - `@EnableCaching` - Enable caching infrastructure
  - `@Cacheable` - Cache method results
  - `@CachePut` - Update cache after modifications
  - `@CacheEvict` - Remove entries from cache
  - `@CacheConfig` - Class-level cache configuration
- ✅ RESTful Employee CRUD API
- ✅ H2 in-memory database (easy testing without MySQL setup)
- ✅ Response time tracking to demonstrate cache performance

## Prerequisites

1. **Java 11+** - JDK installed and configured
2. **Maven** - For building the project
3. **Redis Server** - Running on localhost:6379

### Installing Redis on Windows

As explained in the course:

1. Go to [Microsoft Archive Redis Releases](https://github.com/microsoftarchive/redis/releases)
2. Download the latest release ZIP (e.g., `Redis-x64-3.0.504.zip`)
3. Extract to a folder (e.g., `C:\Redis`)
4. Start Redis server: `redis-server.exe`
5. Test with CLI: `redis-cli.exe` then type `PING` (should return `PONG`)

### Installing Redis on Linux/Mac

```bash
# Ubuntu/Debian
sudo apt-get install redis-server

# macOS with Homebrew
brew install redis

# Start Redis
redis-server
```

## Quick Start

### 1. Start Redis Server

```bash
# Windows
cd C:\Redis
redis-server.exe

# Linux/Mac
redis-server
```

### 2. Build and Run Application

```bash
cd Project_SpringBootRedisCaching

# Build
mvn clean install

# Run
mvn spring-boot:run
```

### 3. Test the API

The application runs on `http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/employees` | Get all employees (cached) |
| GET | `/api/employees/{id}` | Get employee by ID (cached) |
| POST | `/api/employees` | Create new employee |
| PUT | `/api/employees/{id}` | Update employee (cache updated) |
| DELETE | `/api/employees/{id}` | Delete employee (cache evicted) |
| DELETE | `/api/employees/cache` | Clear all caches |
| GET | `/api/employees/info` | API info and test instructions |

## Testing Cache Behavior

### 1. First Request (Database Hit - Slow)

```bash
curl http://localhost:8080/api/employees
```

Response will show `"responseTimeMs": ~2000` (slow - fetching from database)

### 2. Second Request (Cache Hit - Fast!)

```bash
curl http://localhost:8080/api/employees
```

Response will show `"responseTimeMs": ~5` (fast - from Redis cache!)

### 3. Clear Cache

```bash
curl -X DELETE http://localhost:8080/api/employees/cache
```

### 4. Third Request (Database Hit Again)

```bash
curl http://localhost:8080/api/employees
```

Response will show `"responseTimeMs": ~2000` (slow again - cache was cleared)

## Project Structure

```
Project_SpringBootRedisCaching/
├── pom.xml                          # Maven dependencies
├── README.md                        # This file
├── USAGE.md                         # Detailed usage guide
├── CHANGELOG.md                     # Version history
└── src/
    ├── main/
    │   ├── java/com/educba/rediscaching/
    │   │   ├── RedisCachingDemoApplication.java  # Main class with @EnableCaching
    │   │   ├── config/
    │   │   │   └── RedisConfiguration.java       # Redis beans configuration
    │   │   ├── controller/
    │   │   │   └── EmployeeController.java       # REST endpoints
    │   │   ├── dto/
    │   │   │   └── Employee.java                 # Entity class
    │   │   ├── repository/
    │   │   │   └── EmployeeRepository.java       # Spring Data JPA
    │   │   └── service/
    │   │       └── EmployeeService.java          # Business logic with caching
    │   └── resources/
    │       ├── application.properties            # Configuration
    │       └── data.sql                          # Sample data
    └── test/
        └── java/com/educba/rediscaching/
            └── RedisCachingDemoApplicationTests.java
```

## Key Components

### 1. @EnableCaching

Located in `RedisCachingDemoApplication.java`:

```java
@SpringBootApplication
@EnableCaching  // This activates Spring's caching infrastructure
public class RedisCachingDemoApplication { ... }
```

### 2. Redis Configuration

Located in `RedisConfiguration.java`:

```java
@Bean
public JedisConnectionFactory jedisConnectionFactory() {
    // Connects to Redis server on 127.0.0.1:6379
}

@Bean
public RedisTemplate<String, Object> redisTemplate() {
    // Template for Redis operations with serializers
}

@Bean
public CacheManager cacheManager() {
    // Manages cache with TTL, transaction awareness, etc.
}
```

### 3. Caching Annotations

Located in `EmployeeService.java`:

```java
@Cacheable(value = "employee", key = "#employeeId")
public Employee getEmployeeById(Long employeeId) { ... }

@CachePut(value = "employee", key = "#employeeId")
public Employee updateEmployee(Long employeeId, Employee employee) { ... }

@CacheEvict(value = "employee", allEntries = true)
public void deleteEmployee(Long employeeId) { ... }
```

## Configuration Options

Key settings in `application.properties`:

```properties
# Redis Connection
spring.redis.host=127.0.0.1
spring.redis.port=6379

# Cache Settings
spring.cache.type=redis
spring.cache.redis.time-to-live=600000  # 10 minutes
spring.cache.redis.use-key-prefix=true
spring.cache.redis.key-prefix=educba_cache::
```

## Troubleshooting

### Redis Connection Error

If you see `Cannot get Jedis connection`:
1. Ensure Redis server is running: `redis-cli ping` should return `PONG`
2. Check port 6379 is not blocked by firewall
3. Verify `spring.redis.host` and `spring.redis.port` in properties

### Cache Not Working

1. Ensure `@EnableCaching` is present on main application class
2. Check that service methods are being called through Spring proxy (not directly)
3. Verify Redis is receiving data: `redis-cli keys *`

## Technology Stack

- **Java 11**
- **Spring Boot 2.7.18**
- **Spring Data Redis**
- **Jedis** (Redis Java client)
- **Spring Data JPA**
- **H2 Database** (in-memory, for easy testing)
- **Maven**

## Course Reference

This project implements concepts from:
- Lecture 42: Spring Boot Caching using Redis
- Lecture 43: Installing Redis in Spring Caching
- Lecture 44: Example of Spring Boot using Redis
- Lecture 45: Example of Spring Boot using Redis Continues

## License

Educational project based on "Java Spring Boot - Complete Course Bundle"
