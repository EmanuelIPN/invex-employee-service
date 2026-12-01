package com.invex.evaluation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.evaluation.constant.AppConstants;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for employee data.
 */
public record EmployeeResponse(

    Long id,

    String firstName,

    String middleName,

    String paternalLastName,

    String maternalLastName,

    Integer age,

    String gender,

    @JsonFormat(pattern = AppConstants.BIRTH_DATE_PATTERN)
    LocalDate birthDate,

    String position,

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime createdAt,

    Boolean active,

    String fullName
) {
    // Helper method to create response from entity
    public static EmployeeResponse from(com.invex.evaluation.entity.Employee employee) {
        return new EmployeeResponse(
            employee.id,
            employee.firstName,
            employee.middleName,
            employee.paternalLastName,
            employee.maternalLastName,
            employee.age,
            employee.gender,
            employee.birthDate,
            employee.position,
            employee.createdAt,
            employee.active,
            employee.getFullName()
        );
    }
}