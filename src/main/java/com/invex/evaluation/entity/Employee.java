package com.invex.evaluation.entity;

import com.invex.evaluation.constant.AppConstants;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Employee entity mapped to the employees table.
 */
@Entity
@Table(name = "employees")
public class Employee extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    @Column(name = "first_name", nullable = false, length = 100)
    public String firstName;

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    @Column(name = "middle_name", length = 100)
    public String middleName;

    @NotBlank(message = "Paternal last name is required")
    @Size(max = 100, message = "Paternal last name must not exceed 100 characters")
    @Column(name = "paternal_last_name", nullable = false, length = 100)
    public String paternalLastName;

    @Size(max = 100, message = "Maternal last name must not exceed 100 characters")
    @Column(name = "maternal_last_name", length = 100)
    public String maternalLastName;

    @NotNull(message = "Age is required")
    @Column(name = "age", nullable = false)
    public Integer age;

    @NotBlank(message = "Gender is required")
    @Size(max = 20, message = "Gender must not exceed 20 characters")
    @Column(name = "gender", nullable = false, length = 20)
    public String gender;

    @NotNull(message = "Birth date is required")
    @Past(message = "Birth date must be in the past")
    @Column(name = "birth_date", nullable = false)
    public LocalDate birthDate;

    @NotBlank(message = "Position is required")
    @Size(max = 100, message = "Position must not exceed 100 characters")
    @Column(name = "position", nullable = false, length = 100)
    public String position;

    @Column(name = "created_at", nullable = false, updatable = false)
    public LocalDateTime createdAt;

    @NotNull(message = "Active status is required")
    @Column(name = "active", nullable = false)
    public Boolean active = AppConstants.DEFAULT_ACTIVE;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Returns the full name of the employee.
     */
    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        sb.append(firstName);
        if (middleName != null && !middleName.isBlank()) {
            sb.append(" ").append(middleName);
        }
        sb.append(" ").append(paternalLastName);
        if (maternalLastName != null && !maternalLastName.isBlank()) {
            sb.append(" ").append(maternalLastName);
        }
        return sb.toString();
    }
}