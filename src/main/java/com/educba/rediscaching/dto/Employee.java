package com.educba.rediscaching.dto;

import javax.persistence.*;
import java.io.Serializable;

/**
 * Employee Entity/DTO
 *
 * This class represents the Employee table in the database.
 * It implements Serializable which is REQUIRED for Redis caching -
 * objects must be serializable to be stored in Redis cache.
 */
@Entity
@Table(name = "employee")
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "employee_email")
    private String employeeEmail;

    @Column(name = "address")
    private String address;

    // Default constructor required by JPA
    public Employee() {
    }

    // Parameterized constructor
    public Employee(String employeeName, String employeeEmail, String address) {
        this.employeeName = employeeName;
        this.employeeEmail = employeeEmail;
        this.address = address;
    }

    // Full constructor
    public Employee(Long employeeId, String employeeName, String employeeEmail, String address) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.employeeEmail = employeeEmail;
        this.address = address;
    }

    // Getters and Setters
    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeId=" + employeeId +
                ", employeeName='" + employeeName + '\'' +
                ", employeeEmail='" + employeeEmail + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}
