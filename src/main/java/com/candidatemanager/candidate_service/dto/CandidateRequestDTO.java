package com.candidatemanager.candidate_service.dto;

import com.candidatemanager.candidate_service.entity.CandidateStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateRequestDTO {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must be under 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must be under 100 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @Pattern(regexp = "^[0-9+\\-\\s()]{7,20}$", message = "Phone number format is invalid")
    private String phone;

    private String location;

    @Min(value = 0, message = "Experience years cannot be negative")
    @Max(value = 60, message = "Experience years seems invalid")
    private Integer experienceYears;

    private Set<String> skills;

    private CandidateStatus status;

    @DecimalMin(value = "0.0", message = "Expected salary cannot be negative")
    private BigDecimal expectedSalary;
}