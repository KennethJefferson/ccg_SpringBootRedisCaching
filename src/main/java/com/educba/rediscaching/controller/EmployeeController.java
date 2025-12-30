package com.educba.rediscaching.controller;

import com.educba.rediscaching.dto.Employee;
import com.educba.rediscaching.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Employee REST Controller
 *
 * This controller provides REST endpoints for Employee CRUD operations.
 * All caching logic is handled in the EmployeeService layer.
 *
 * Endpoints:
 * - GET    /api/employees          - Get all employees (cached)
 * - GET    /api/employees/{id}     - Get employee by ID (cached)
 * - POST   /api/employees          - Create new employee
 * - PUT    /api/employees/{id}     - Update employee (cache updated)
 * - DELETE /api/employees/{id}     - Delete employee (cache evicted)
 * - DELETE /api/employees/cache    - Clear all caches (admin)
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    @Autowired
    private EmployeeService employeeService;

    /**
     * Get all employees
     *
     * First request: Fetches from database (~2 seconds with simulated delay)
     * Subsequent requests: Returns from Redis cache (instant)
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllEmployees() {
        long startTime = System.currentTimeMillis();

        List<Employee> employees = employeeService.getAllEmployees();

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("employees", employees);
        response.put("count", employees.size());
        response.put("responseTimeMs", duration);
        response.put("message", duration > 1000
                ? "Data fetched from DATABASE (slow)"
                : "Data fetched from CACHE (fast!)");

        logger.info("GET /api/employees completed in {} ms", duration);
        return ResponseEntity.ok(response);
    }

    /**
     * Get employee by ID
     *
     * Demonstrates @Cacheable with key="#employeeId"
     * Individual employee records are cached separately.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getEmployeeById(@PathVariable("id") Long id) {
        long startTime = System.currentTimeMillis();

        Employee employee = employeeService.getEmployeeById(id);

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        if (employee == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Employee not found");
            errorResponse.put("id", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("employee", employee);
        response.put("responseTimeMs", duration);
        response.put("message", duration > 1000
                ? "Data fetched from DATABASE (slow)"
                : "Data fetched from CACHE (fast!)");

        logger.info("GET /api/employees/{} completed in {} ms", id, duration);
        return ResponseEntity.ok(response);
    }

    /**
     * Create new employee
     *
     * No caching on create - cache is for retrieval operations.
     * The 'allEmployees' cache is evicted since the list changed.
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createEmployee(@RequestBody Employee employee) {
        logger.info("POST /api/employees - Creating: {}", employee.getEmployeeName());

        Employee created = employeeService.createEmployee(employee);

        Map<String, Object> response = new HashMap<>();
        response.put("employee", created);
        response.put("message", "Employee created successfully. Cache for 'allEmployees' evicted.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update employee
     *
     * Uses @CachePut to update both database AND cache.
     * This prevents data inconsistency between DB and cache.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateEmployee(
            @PathVariable("id") Long id,
            @RequestBody Employee employee) {

        logger.info("PUT /api/employees/{} - Updating", id);

        Employee updated = employeeService.updateEmployee(id, employee);

        if (updated == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Employee not found");
            errorResponse.put("id", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("employee", updated);
        response.put("message", "Employee updated successfully. Cache updated via @CachePut.");

        return ResponseEntity.ok(response);
    }

    /**
     * Delete employee
     *
     * Uses @CacheEvict to remove from cache when deleted.
     * "If an employee is deleted, why keep it in cache?"
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteEmployee(@PathVariable("id") Long id) {
        logger.info("DELETE /api/employees/{}", id);

        employeeService.deleteEmployee(id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Employee deleted successfully. Cache evicted via @CacheEvict.");
        response.put("id", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Clear all caches (Admin endpoint)
     *
     * Utility endpoint to manually clear all employee caches.
     * Useful for testing or when you need to force cache refresh.
     */
    @DeleteMapping("/cache")
    public ResponseEntity<Map<String, Object>> clearAllCaches() {
        logger.info("DELETE /api/employees/cache - Clearing all caches");

        employeeService.clearAllCaches();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "All employee caches cleared successfully.");

        return ResponseEntity.ok(response);
    }

    /**
     * Health check / Cache demo info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", "Redis Caching Demo");
        info.put("description", "Spring Boot application demonstrating Redis caching");
        info.put("cacheAnnotations", new String[]{
                "@Cacheable - Cache retrieval results",
                "@CachePut - Update cache after modification",
                "@CacheEvict - Remove from cache after deletion",
                "@CacheConfig - Class-level cache configuration"
        });
        info.put("testInstructions", new String[]{
                "1. Call GET /api/employees - First call is slow (~2s from DB)",
                "2. Call GET /api/employees again - Second call is fast (from cache)",
                "3. Call DELETE /api/employees/cache to clear cache",
                "4. Call GET /api/employees - Slow again (cache was cleared)"
        });
        info.put("redisHost", "127.0.0.1");
        info.put("redisPort", 6379);

        return ResponseEntity.ok(info);
    }
}
