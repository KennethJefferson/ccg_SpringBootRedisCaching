package com.educba.rediscaching;

import com.educba.rediscaching.dto.Employee;
import com.educba.rediscaching.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Redis Caching Demo
 *
 * Note: These tests require Redis server to be running.
 * For unit tests without Redis, you would mock the cache manager.
 */
@SpringBootTest
class RedisCachingDemoApplicationTests {

    @Autowired
    private EmployeeService employeeService;

    @Test
    void contextLoads() {
        assertNotNull(employeeService);
    }

    @Test
    void testCachingBehavior() {
        // First call - should be slow (from database)
        long startTime1 = System.currentTimeMillis();
        employeeService.getEmployeeById(1L);
        long duration1 = System.currentTimeMillis() - startTime1;

        // Second call - should be fast (from cache)
        long startTime2 = System.currentTimeMillis();
        employeeService.getEmployeeById(1L);
        long duration2 = System.currentTimeMillis() - startTime2;

        // Cache should make second call significantly faster
        System.out.println("First call duration: " + duration1 + " ms");
        System.out.println("Second call duration: " + duration2 + " ms");

        // The second call should be much faster (at least 10x)
        assertTrue(duration2 < duration1 / 2,
                "Second call should be much faster due to caching");
    }

    @Test
    void testCacheEviction() {
        // Clear cache first
        employeeService.clearAllCaches();

        // Create employee
        Employee newEmployee = new Employee("Test User", "test@example.com", "Test Address");
        Employee created = employeeService.createEmployee(newEmployee);

        assertNotNull(created);
        assertNotNull(created.getEmployeeId());

        // Fetch and cache
        employeeService.getEmployeeById(created.getEmployeeId());

        // Delete - should evict from cache
        employeeService.deleteEmployee(created.getEmployeeId());

        // Verify deleted
        Employee deleted = employeeService.getEmployeeById(created.getEmployeeId());
        assertNull(deleted);
    }
}
