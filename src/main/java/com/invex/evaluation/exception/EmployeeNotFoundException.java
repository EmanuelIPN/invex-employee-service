package com.invex.evaluation.exception;

/**
 * Exception thrown when an employee is not found.
 */
public class EmployeeNotFoundException extends AppException {

    public EmployeeNotFoundException(Long id) {
        super("Employee not found with id: " + id, 404, "EMPLOYEE_NOT_FOUND");
    }

    public EmployeeNotFoundException(String message) {
        super(message, 404, "EMPLOYEE_NOT_FOUND");
    }
}