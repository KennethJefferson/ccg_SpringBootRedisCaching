package com.educba.rediscaching.service;

import com.educba.rediscaching.dto.Employee;
import com.educba.rediscaching.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Employee Service with Redis Caching
 *
 * This service demonstrates the caching annotations as explained in the course:
 *
 * CACHING ANNOTATIONS:
 *
 * 1. @Cacheable - Used for caching/retrieving data
 *    "If you use @Cacheable, you are going to get cached data"
 *    - With just 'value': caches all results
 *    - With 'key': caches specific records by ID
 *
 * 2. @CacheEvict - Used for deleting from cache
 *    "If an employee is deleted from the database, why keep it in cache?
 *    CacheEvict is used to delete things from the cache."
 *
 * 3. @CachePut - Used for updating cache
 *    "If you have updated an employee record, it's in the database but cache
 *    still holds old data. To remove that inconsistency, we use CachePut."
 *
 * 4. @CacheConfig - Class-level annotation for common cache settings
 *    "CacheConfig is a class level annotation where you specify cache names
 *    so you don't need to specify every time at method level."
 */
@Service
@CacheConfig(cacheNames = "employees")
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Get all employees - cached as a collection
     *
     * @Cacheable with value="employees" caches the entire list.
     * "This is going to store the entire values... this is going to cache many things."
     *
     * Note: Using 'allEmployees' as key to distinguish from individual employee cache
     */
    @Cacheable(value = "employees", key = "'allEmployees'")
    public List<Employee> getAllEmployees() {
        logger.info(">>> Fetching ALL employees from DATABASE (not cache)");
        simulateSlowService(); // Simulate DB latency
        return employeeRepository.findAll();
    }

    /**
     * Get employee by ID - cached individually
     *
     * @Cacheable with key="#employeeId" caches specific records.
     * "If you want to cache only particular things based on employee ID,
     * you can use the key and write it as #employeeId"
     */
    @Cacheable(value = "employee", key = "#employeeId")
    public Employee getEmployeeById(Long employeeId) {
        logger.info(">>> Fetching employee ID {} from DATABASE (not cache)", employeeId);
        simulateSlowService(); // Simulate DB latency
        Optional<Employee> employee = employeeRepository.findById(employeeId);
        return employee.orElse(null);
    }

    /**
     * Create employee - no caching needed
     *
     * "While creating you don't require any cache.
     * Cache is basically when you want to retrieve things."
     *
     * However, we evict the 'allEmployees' cache since the list changed.
     */
    @CacheEvict(value = "employees", key = "'allEmployees'")
    public Employee createEmployee(Employee employee) {
        logger.info(">>> Creating new employee: {}", employee.getEmployeeName());
        return employeeRepository.save(employee);
    }

    /**
     * Update employee - uses @CachePut
     *
     * @CachePut updates both the database AND the cache.
     * "If you have updated an employee record, it's in the database but cache
     * still holds old data. CachePut removes that inconsistency."
     *
     * We also evict the 'allEmployees' cache since the list content changed.
     */
    @CachePut(value = "employee", key = "#employeeId")
    @CacheEvict(value = "employees", key = "'allEmployees'")
    public Employee updateEmployee(Long employeeId, Employee employee) {
        logger.info(">>> Updating employee ID {} in DATABASE and CACHE", employeeId);
        Optional<Employee> existingEmployee = employeeRepository.findById(employeeId);

        if (existingEmployee.isPresent()) {
            Employee emp = existingEmployee.get();
            emp.setEmployeeName(employee.getEmployeeName());
            emp.setEmployeeEmail(employee.getEmployeeEmail());
            emp.setAddress(employee.getAddress());
            return employeeRepository.save(emp);
        }
        return null;
    }

    /**
     * Delete employee - uses @CacheEvict
     *
     * @CacheEvict removes the entry from cache when deleted.
     * "If an employee is deleted, there is no chance it is required to be in cache."
     *
     * We evict both the individual employee and the 'allEmployees' list.
     */
    @CacheEvict(value = {"employee", "employees"}, allEntries = true)
    public void deleteEmployee(Long employeeId) {
        logger.info(">>> Deleting employee ID {} from DATABASE and CACHE", employeeId);
        employeeRepository.deleteById(employeeId);
    }

    /**
     * Clear all caches
     *
     * Utility method to manually clear all employee-related caches.
     * Useful for testing or administrative purposes.
     */
    @CacheEvict(value = {"employee", "employees"}, allEntries = true)
    public void clearAllCaches() {
        logger.info(">>> Clearing ALL employee caches");
    }

    /**
     * Simulate slow database service
     *
     * This helps demonstrate the caching benefit.
     * First call: ~2 seconds (from DB)
     * Subsequent calls: instant (from cache)
     *
     * As the course explains:
     * "When you hit a particular query, the initial level without cache might take
     * 2000 milliseconds. After using cache, it might come down to 500 milliseconds
     * which is really a good improvement."
     */
    private void simulateSlowService() {
        try {
            long delay = 2000L; // 2 seconds
            logger.info(">>> Simulating slow database query ({} ms delay)...", delay);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
