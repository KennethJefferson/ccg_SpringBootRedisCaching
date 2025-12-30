# Changelog

All notable changes to the Spring Boot Redis Caching Demo project.

## [1.0.0] - 2024-12-29

### Added

- **Core Application**
  - Spring Boot 2.7.18 application with Redis caching support
  - `@EnableCaching` annotation on main application class
  - Complete Employee entity with JPA annotations and Serializable implementation

- **Redis Configuration**
  - `RedisConfiguration` class extending `CachingConfigurerSupport`
  - `JedisConnectionFactory` bean for Redis server connection
  - `RedisTemplate` bean with JSON serialization
  - `RedisCacheManager` bean with transaction awareness and TTL settings

- **REST API**
  - GET `/api/employees` - Retrieve all employees (cached)
  - GET `/api/employees/{id}` - Retrieve employee by ID (cached)
  - POST `/api/employees` - Create new employee
  - PUT `/api/employees/{id}` - Update employee (cache updated via `@CachePut`)
  - DELETE `/api/employees/{id}` - Delete employee (cache evicted via `@CacheEvict`)
  - DELETE `/api/employees/cache` - Clear all caches
  - GET `/api/employees/info` - API documentation and test instructions

- **Caching Features**
  - `@Cacheable` for read operations with key-based caching
  - `@CachePut` for update operations to maintain cache consistency
  - `@CacheEvict` for delete operations to remove stale cache entries
  - `@CacheConfig` for class-level cache configuration
  - Configurable cache TTL (default: 10 minutes)
  - Response time tracking to demonstrate cache performance

- **Database Support**
  - H2 in-memory database for easy testing (default)
  - MySQL configuration (commented, ready to enable)
  - Sample data initialization via `data.sql`
  - Spring Data JPA repository

- **Documentation**
  - Comprehensive README.md with setup instructions
  - Detailed USAGE.md with API examples and Redis CLI commands
  - Code comments explaining caching concepts from the course

- **Testing**
  - Integration tests demonstrating cache behavior
  - Performance comparison tests (cached vs uncached)

### Technical Details

- **Spring Boot**: 2.7.18
- **Java**: 11
- **Redis Client**: Jedis
- **Database**: H2 (default), MySQL (configurable)
- **Build Tool**: Maven

### Configuration

Default settings:
- Redis Host: `127.0.0.1`
- Redis Port: `6379`
- Cache TTL: 10 minutes
- Simulated DB delay: 2 seconds (to demonstrate caching benefit)

### Course Reference

Implements concepts from:
- Lecture 42: Spring Boot Caching using Redis
- Lecture 43: Installing Redis in Spring Caching
- Lecture 44: Example of Spring Boot using Redis
- Lecture 45: Example of Spring Boot using Redis Continues

---

## Future Improvements (Roadmap)

### [1.1.0] - Planned

- [ ] Add Spring Boot Actuator for cache metrics
- [ ] Implement cache warming on startup
- [ ] Add Redis Cluster support
- [ ] Implement distributed locking with Redis

### [1.2.0] - Planned

- [ ] Add Lettuce as alternative Redis client
- [ ] Implement cache-aside pattern explicitly
- [ ] Add cache statistics endpoint
- [ ] Support for Redis Sentinel
