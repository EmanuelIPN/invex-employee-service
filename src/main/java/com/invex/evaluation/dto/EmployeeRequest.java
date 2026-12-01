package com.invex.evaluation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.evaluation.constant.AppConstants;
import com.invex.evaluation.validation.ValidBirthDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Request DTO for creating employees. Accepts both single object and array.
 */
public record EmployeeRequest(

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    String firstName,

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    String middleName,

    @NotBlank(message = "Paternal last name is required")
    @Size(max = 100, message = "Paternal last name must not exceed 100 characters")
    String paternalLastName,

    @Size(max = 100, message = "Maternal last name must not exceed 100 characters")
    String maternalLastName,

    @NotNull(message = "Age is required")
    Integer age,

    @NotBlank(message = "Gender is required")
    @Size(max = 20, message = "Gender must not exceed 20 characters")
    String gender,

    @NotNull(message = "Birth date is required")
    @ValidBirthDate
    @JsonFormat(pattern = AppConstants.BIRTH_DATE_PATTERN)
    @Pattern(regexp = "^\\d{2}-\\d{2}-\\d{4}$", message = "Birth date must be in format dd-MM-yyyy")
    String birthDate,

    @NotBlank(message = "Position is required")
    @Size(max = 100, message = "Position must not exceed 100 characters")
    String position
) {
    // Record validation is handled by Jakarta Validation on the fields
}