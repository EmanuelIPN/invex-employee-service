package com.invex.evaluation.repository;

import com.invex.evaluation.entity.Employee;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Employee entity using PanacheRepository pattern.
 * Concrete class to enable clean Mockito mocking in tests.
 */
@ApplicationScoped
public class EmployeeRepository implements PanacheRepository<Employee> {

    /**
     * Finds all employees with pagination.
     */
    public List<Employee> findAllPaged(int page, int size) {
        return findAll(Sort.by("id"))
            .page(Page.of(page, size))
            .list();
    }

    /**
     * Counts all employees.
     */
    public long countAllEmployees() {
        return count();
    }

    /**
     * Searches employees by name (case-insensitive partial match on firstName or middleName).
     */
    public List<Employee> searchByName(String name) {
        String searchPattern = "%" + name.toLowerCase() + "%";
        return find("LOWER(firstName) LIKE ?1 OR LOWER(middleName) LIKE ?1", searchPattern)
            .list();
    }

    /**
     * Searches employees by name with pagination.
     */
    public List<Employee> searchByNamePaged(String name, int page, int size) {
        String searchPattern = "%" + name.toLowerCase() + "%";
        return find("LOWER(firstName) LIKE ?1 OR LOWER(middleName) LIKE ?1", searchPattern)
            .page(Page.of(page, size))
            .list();
    }

    /**
     * Counts employees matching the search name.
     */
    public long countByName(String name) {
        String searchPattern = "%" + name.toLowerCase() + "%";
        return count("LOWER(firstName) LIKE ?1 OR LOWER(middleName) LIKE ?1", searchPattern);
    }

    // findByIdOptional(Long id) is inherited from PanacheRepository - no override needed
}