package com.invex.evaluation.service;

import com.invex.evaluation.dto.EmployeeRequest;
import com.invex.evaluation.dto.EmployeeResponse;
import com.invex.evaluation.dto.EmployeeUpdateRequest;
import com.invex.evaluation.entity.Employee;
import com.invex.evaluation.exception.EmployeeNotFoundException;
import com.invex.evaluation.mapper.EmployeeMapper;
import com.invex.evaluation.repository.EmployeeRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;

/**
 * Service for employee business logic.
 */
@ApplicationScoped
public class EmployeeService {

    @Inject
    EmployeeRepository employeeRepository;

    @Inject
    Validator validator;

    /**
     * Gets all employees with pagination.
     */
    public List<EmployeeResponse> getAllEmployees(int page, int size) {
        List<Employee> employees = employeeRepository.findAllPaged(page, size);
        return employees.stream().map(EmployeeMapper::toResponse).toList();
    }

    /**
     * Gets total count of employees.
     */
    public long getTotalCount() {
        return employeeRepository.countAllEmployees();
    }

    /**
     * Gets an employee by ID.
     */
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findByIdOptional(id)
            .orElseThrow(() -> new EmployeeNotFoundException(id));
        return EmployeeMapper.toResponse(employee);
    }

    /**
     * Creates a single employee.
     */
    @Transactional
    public EmployeeResponse createEmployee(@Valid EmployeeRequest request) {
        validateRequest(request);
        Employee employee = EmployeeMapper.toEntity(request);
        employeeRepository.persist(employee);
        return EmployeeMapper.toResponse(employee);
    }

    /**
     * Creates multiple employees.
     */
    @Transactional
    public List<EmployeeResponse> createEmployees(@Valid List<EmployeeRequest> requests) {
        for (EmployeeRequest request : requests) {
            validateRequest(request);
        }
        List<Employee> employees = requests.stream()
            .map(EmployeeMapper::toEntity)
            .toList();
        for (Employee employee : employees) {
            employeeRepository.persist(employee);
        }
        return employees.stream().map(EmployeeMapper::toResponse).toList();
    }

    /**
     * Updates an employee (partial update - null fields are ignored).
     */
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee employee = employeeRepository.findByIdOptional(id)
            .orElseThrow(() -> new EmployeeNotFoundException(id));
        EmployeeMapper.updateEntity(employee, request);
        return EmployeeMapper.toResponse(employee);
    }

    /**
     * Deletes an employee by ID.
     */
    @Transactional
    public void deleteEmployee(Long id) {
        boolean deleted = employeeRepository.deleteById(id);
        if (!deleted) {
            throw new EmployeeNotFoundException(id);
        }
    }

    /**
     * Searches employees by name (case-insensitive partial match on firstName or middleName).
     */
    public List<EmployeeResponse> searchByName(String name, int page, int size) {
        List<Employee> employees = employeeRepository.searchByNamePaged(name, page, size);
        return employees.stream().map(EmployeeMapper::toResponse).toList();
    }

    /**
     * Gets total count of employees matching search name.
     */
    public long countByName(String name) {
        return employeeRepository.countByName(name);
    }

    private void validateRequest(EmployeeRequest request) {
        Set<jakarta.validation.ConstraintViolation<EmployeeRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new com.invex.evaluation.exception.ValidationException("Validation failed", violations);
        }
    }
}