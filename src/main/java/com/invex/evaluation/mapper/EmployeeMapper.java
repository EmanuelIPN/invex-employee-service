package com.invex.evaluation.mapper;

import com.invex.evaluation.dto.EmployeeRequest;
import com.invex.evaluation.dto.EmployeeResponse;
import com.invex.evaluation.dto.EmployeeUpdateRequest;
import com.invex.evaluation.entity.Employee;
import com.invex.evaluation.constant.AppConstants;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Mapper for converting between Employee entity and DTOs.
 */
public final class EmployeeMapper {

    private static final DateTimeFormatter BIRTH_DATE_FORMATTER = DateTimeFormatter.ofPattern(AppConstants.BIRTH_DATE_PATTERN);

    private EmployeeMapper() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Converts EmployeeRequest to Employee entity.
     */
    public static Employee toEntity(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.firstName = request.firstName();
        employee.middleName = request.middleName();
        employee.paternalLastName = request.paternalLastName();
        employee.maternalLastName = request.maternalLastName();
        employee.age = request.age();
        employee.gender = request.gender();
        employee.birthDate = parseBirthDate(request.birthDate());
        employee.position = request.position();
        employee.active = AppConstants.DEFAULT_ACTIVE;
        return employee;
    }

    /**
     * Updates Employee entity with non-null fields from EmployeeUpdateRequest.
     */
    public static void updateEntity(Employee employee, EmployeeUpdateRequest request) {
        if (request.firstName() != null) {
            employee.firstName = request.firstName();
        }
        if (request.middleName() != null) {
            employee.middleName = request.middleName();
        }
        if (request.paternalLastName() != null) {
            employee.paternalLastName = request.paternalLastName();
        }
        if (request.maternalLastName() != null) {
            employee.maternalLastName = request.maternalLastName();
        }
        if (request.age() != null) {
            employee.age = request.age();
        }
        if (request.gender() != null) {
            employee.gender = request.gender();
        }
        if (request.birthDate() != null) {
            employee.birthDate = parseBirthDate(request.birthDate());
        }
        if (request.position() != null) {
            employee.position = request.position();
        }
        if (request.active() != null) {
            employee.active = request.active();
        }
    }

    /**
     * Converts Employee entity to EmployeeResponse.
     */
    public static EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.from(employee);
    }

    /**
     * Parses birth date string in dd-MM-yyyy format to LocalDate.
     */
    private static LocalDate parseBirthDate(String birthDateStr) {
        if (birthDateStr == null || birthDateStr.isBlank()) {
            return null;
        }
        return LocalDate.parse(birthDateStr, BIRTH_DATE_FORMATTER);
    }
}