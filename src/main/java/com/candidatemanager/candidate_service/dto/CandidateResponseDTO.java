package com.candidatemanager.candidate_service.dto;

import com.candidatemanager.candidate_service.entity.Candidate;
import com.candidatemanager.candidate_service.entity.CandidateStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateResponseDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String location;
    private Integer experienceYears;
    private Set<String> skills;
    private CandidateStatus status;
    private BigDecimal expectedSalary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CandidateResponseDTO fromEntity(Candidate candidate) {
        return CandidateResponseDTO.builder()
                .id(candidate.getId())
                .firstName(candidate.getFirstName())
                .lastName(candidate.getLastName())
                .email(candidate.getEmail())
                .phone(candidate.getPhone())
                .location(candidate.getLocation())
                .experienceYears(candidate.getExperienceYears())
                .skills(candidate.getSkills())
                .status(candidate.getStatus())
                .expectedSalary(candidate.getExpectedSalary())
                .createdAt(candidate.getCreatedAt())
                .updatedAt(candidate.getUpdatedAt())
                .build();
    }
}