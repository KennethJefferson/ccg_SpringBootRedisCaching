package com.educba.rediscaching.repository;

import com.educba.rediscaching.dto.Employee;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Employee Repository
 *
 * Extends CrudRepository from Spring Data to get basic CRUD operations.
 * Spring Data JPA provides the implementation automatically.
 */
@Repository
public interface EmployeeRepository extends CrudRepository<Employee, Long> {

    /**
     * Find employee by name
     * Spring Data JPA creates the query based on method name
     */
    List<Employee> findByEmployeeName(String employeeName);

    /**
     * Find employee by email
     */
    Employee findByEmployeeEmail(String email);

    /**
     * Find all employees (override to return List)
     */
    @Override
    List<Employee> findAll();
}
