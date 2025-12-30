# Usage Guide - Spring Boot Redis Caching Demo

This guide provides detailed instructions for using the Redis Caching Demo application.

## Table of Contents

1. [Prerequisites Setup](#prerequisites-setup)
2. [Running the Application](#running-the-application)
3. [API Usage Examples](#api-usage-examples)
4. [Understanding Cache Behavior](#understanding-cache-behavior)
5. [Redis CLI Commands](#redis-cli-commands)
6. [Configuration Options](#configuration-options)
7. [Switching to MySQL](#switching-to-mysql)

---

## Prerequisites Setup

### Installing Redis on Windows

1. **Download Redis for Windows:**
   - Go to: https://github.com/microsoftarchive/redis/releases
   - Download: `Redis-x64-3.0.504.zip` (or latest version)

2. **Extract and Run:**
   ```cmd
   # Extract to C:\Redis (or your preferred location)
   # Open Command Prompt in that folder

   # Start Redis Server
   redis-server.exe

   # You should see:
   # [5044] ... Redis version=3.0.504, bits=64
   # [5044] ... The server is now ready to accept connections on port 6379
   ```

3. **Verify Installation:**
   ```cmd
   # Open another Command Prompt
   redis-cli.exe
   127.0.0.1:6379> PING
   PONG
   127.0.0.1:6379> exit
   ```

### Installing Redis on macOS

```bash
# Using Homebrew
brew install redis

# Start Redis
brew services start redis

# Or run directly
redis-server
```

### Installing Redis on Linux (Ubuntu/Debian)

```bash
# Install
sudo apt-get update
sudo apt-get install redis-server

# Start
sudo systemctl start redis

# Verify
redis-cli ping
# Should return: PONG
```

---

## Running the Application

### Method 1: Maven Command Line

```bash
# Navigate to project directory
cd Project_SpringBootRedisCaching

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### Method 2: Run JAR File

```bash
# Build the JAR
mvn clean package

# Run the JAR
java -jar target/redis-caching-demo-1.0.0.jar
```

### Method 3: IDE (IntelliJ/Eclipse/STS)

1. Import as Maven project
2. Run `RedisCachingDemoApplication.java` as Java Application

### Verify Application Started

You should see:
```
=================================================
  Redis Caching Demo Application Started!
  Make sure Redis server is running on port 6379
=================================================
```

Access: http://localhost:8080/api/employees/info

---

## API Usage Examples

### Using cURL

#### Get All Employees

```bash
# First call - SLOW (from database, ~2 seconds)
curl http://localhost:8080/api/employees

# Response includes timing:
# {
#   "employees": [...],
#   "count": 5,
#   "responseTimeMs": 2015,
#   "message": "Data fetched from DATABASE (slow)"
# }

# Second call - FAST (from cache, ~5ms)
curl http://localhost:8080/api/employees

# {
#   "responseTimeMs": 5,
#   "message": "Data fetched from CACHE (fast!)"
# }
```

#### Get Single Employee

```bash
# Get employee with ID 1
curl http://localhost:8080/api/employees/1
```

#### Create Employee

```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "employeeName": "New Employee",
    "employeeEmail": "new@example.com",
    "address": "123 New Street"
  }'
```

#### Update Employee

```bash
curl -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "employeeName": "Updated Name",
    "employeeEmail": "updated@example.com",
    "address": "456 Updated Ave"
  }'
```

#### Delete Employee

```bash
curl -X DELETE http://localhost:8080/api/employees/1
```

#### Clear All Caches

```bash
curl -X DELETE http://localhost:8080/api/employees/cache
```

### Using Postman

Import this collection:

```json
{
  "info": {
    "name": "Redis Caching Demo",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Get All Employees",
      "request": {
        "method": "GET",
        "url": "http://localhost:8080/api/employees"
      }
    },
    {
      "name": "Get Employee by ID",
      "request": {
        "method": "GET",
        "url": "http://localhost:8080/api/employees/1"
      }
    },
    {
      "name": "Create Employee",
      "request": {
        "method": "POST",
        "url": "http://localhost:8080/api/employees",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\"employeeName\":\"Test\",\"employeeEmail\":\"test@test.com\",\"address\":\"Test Address\"}"
        }
      }
    },
    {
      "name": "Update Employee",
      "request": {
        "method": "PUT",
        "url": "http://localhost:8080/api/employees/1",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\"employeeName\":\"Updated\",\"employeeEmail\":\"updated@test.com\",\"address\":\"Updated Address\"}"
        }
      }
    },
    {
      "name": "Delete Employee",
      "request": {
        "method": "DELETE",
        "url": "http://localhost:8080/api/employees/1"
      }
    },
    {
      "name": "Clear All Caches",
      "request": {
        "method": "DELETE",
        "url": "http://localhost:8080/api/employees/cache"
      }
    }
  ]
}
```

---

## Understanding Cache Behavior

### How Caching Works

```
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│   Client    │──────│   Cache     │──────│  Database   │
│  (Browser)  │      │   (Redis)   │      │  (H2/MySQL) │
└─────────────┘      └─────────────┘      └─────────────┘

Request Flow:
1. Check if data exists in Cache
2. If YES → Return cached data (FAST)
3. If NO  → Fetch from Database, Store in Cache, Return
```

### Annotation Behavior

| Annotation | When Executed | Effect |
|------------|---------------|--------|
| `@Cacheable` | Before method | Returns cached value if exists, otherwise executes method and caches result |
| `@CachePut` | After method | Always executes method and updates cache with result |
| `@CacheEvict` | After method | Removes specified entries from cache |

### Cache Keys

```
Cache Name: "employees"
Key: "allEmployees" → Stores list of all employees

Cache Name: "employee"
Key: "1" → Stores employee with ID 1
Key: "2" → Stores employee with ID 2
```

---

## Redis CLI Commands

### Monitor Cache Activity

```bash
# Start Redis CLI
redis-cli

# Watch all Redis commands in real-time
MONITOR

# Now make API calls and watch cache operations!
```

### View Cache Keys

```bash
# List all keys
KEYS *

# List keys with pattern
KEYS educba_cache*

# Get specific key value
GET "educba_cache::employees::allEmployees"
```

### Clear Cache Manually

```bash
# Delete specific key
DEL "educba_cache::employee::1"

# Delete all keys matching pattern
KEYS "educba_cache::*" | xargs redis-cli DEL

# Flush entire database (careful!)
FLUSHDB
```

### Cache Statistics

```bash
# Memory usage
INFO memory

# Cache hit/miss stats
INFO stats
```

---

## Configuration Options

### application.properties

```properties
# Change Redis host/port
spring.redis.host=192.168.1.100
spring.redis.port=6380

# Add password
spring.redis.password=your_password

# Change cache TTL (30 minutes)
spring.cache.redis.time-to-live=1800000

# Change key prefix
spring.cache.redis.key-prefix=myapp_cache::

# Disable caching null values
spring.cache.redis.cache-null-values=false
```

### Programmatic Cache TTL

In `RedisConfiguration.java`:

```java
RedisCacheConfiguration cacheConfig = RedisCacheConfiguration.defaultCacheConfig()
    .entryTtl(Duration.ofHours(1))  // 1 hour TTL
    .disableCachingNullValues();
```

---

## Switching to MySQL

### 1. Update application.properties

```properties
# Comment out H2 settings
# spring.datasource.url=jdbc:h2:mem:educba_caching

# Uncomment MySQL settings
spring.datasource.url=jdbc:mysql://localhost:3306/educba_caching?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Change dialect
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Disable H2 console
spring.h2.console.enabled=false
```

### 2. Create MySQL Database

```sql
CREATE DATABASE educba_caching;

USE educba_caching;

CREATE TABLE employee (
    employee_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_name VARCHAR(100),
    employee_email VARCHAR(100),
    address VARCHAR(255)
);

INSERT INTO employee (employee_name, employee_email, address) VALUES
('John Doe', 'john.doe@example.com', '123 Main Street'),
('Jane Smith', 'jane.smith@example.com', '456 Oak Avenue');
```

### 3. Rebuild and Run

```bash
mvn clean install
mvn spring-boot:run
```

---

## Performance Testing

### Simple Load Test

```bash
# Install Apache Bench (ab) if not available

# Test without cache (first hit)
ab -n 10 -c 2 http://localhost:8080/api/employees

# Results should show ~2s per request

# Test with cache (second hit)
ab -n 100 -c 10 http://localhost:8080/api/employees

# Results should show ~5ms per request
```

### Expected Performance Improvement

| Scenario | Without Cache | With Cache | Improvement |
|----------|---------------|------------|-------------|
| Get All Employees | ~2000ms | ~5ms | 400x faster |
| Get Single Employee | ~2000ms | ~5ms | 400x faster |
| 100 concurrent requests | ~200 seconds | ~0.5 seconds | 400x faster |

---

## Troubleshooting

### Common Issues

1. **Redis Connection Refused**
   ```
   Error: Cannot get Jedis connection
   ```
   Solution: Start Redis server with `redis-server`

2. **Cache Not Working**
   - Ensure `@EnableCaching` is on main class
   - Ensure methods are called through Spring proxy (not internal calls)

3. **Serialization Error**
   - Ensure entity class implements `Serializable`
   - Add `serialVersionUID` to entity class

4. **H2 Console Access**
   - URL: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:educba_caching`
   - User: `sa`, Password: (empty)
