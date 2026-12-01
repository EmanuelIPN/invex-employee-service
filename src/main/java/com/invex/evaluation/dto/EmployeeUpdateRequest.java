package com.invex.evaluation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.evaluation.constant.AppConstants;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Request DTO for updating employees. All fields are optional for partial updates.
 */
public record EmployeeUpdateRequest(

    @Size(max = 100, message = "First name must not exceed 100 characters")
    String firstName,

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    String middleName,

    @Size(max = 100, message = "Paternal last name must not exceed 100 characters")
    String paternalLastName,

    @Size(max = 100, message = "Maternal last name must not exceed 100 characters")
    String maternalLastName,

    Integer age,

    @Size(max = 20, message = "Gender must not exceed 20 characters")
    String gender,

    @Past(message = "Birth date must be in the past")
    @JsonFormat(pattern = AppConstants.BIRTH_DATE_PATTERN)
    @Pattern(regexp = "^\\d{2}-\\d{2}-\\d{4}$", message = "Birth date must be in format dd-MM-yyyy")
    String birthDate,

    @Size(max = 100, message = "Position must not exceed 100 characters")
    String position,

    Boolean active
) {
    // All fields are optional for partial updates - null values are ignored
}