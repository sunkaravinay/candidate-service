package com.candidatemanager.candidate_service.service;

import com.candidatemanager.candidate_service.dto.CandidateRequestDTO;
import com.candidatemanager.candidate_service.dto.CandidateResponseDTO;
import com.candidatemanager.candidate_service.entity.Candidate;
import com.candidatemanager.candidate_service.entity.CandidateStatus;
import com.candidatemanager.candidate_service.exception.CandidateNotFoundException;
import com.candidatemanager.candidate_service.exception.DuplicateEmailException;
import com.candidatemanager.candidate_service.repository.CandidateRepository;
import com.candidatemanager.candidate_service.repository.CandidateSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
@Slf4j
public class CandidateService {

    private final CandidateRepository candidateRepository;

    @Transactional
    public CandidateResponseDTO createCandidate(CandidateRequestDTO request) {
        log.info("Creating candidate with email: {}", request.getEmail());

        if (candidateRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        Candidate candidate = Candidate.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone())
                .location(request.getLocation())
                .experienceYears(request.getExperienceYears())
                .skills(request.getSkills() != null ? new HashSet<>(request.getSkills()) : new HashSet<>())
                .status(request.getStatus() != null ? request.getStatus() : CandidateStatus.NEW)
                .expectedSalary(request.getExpectedSalary())
                .build();

        Candidate saved = candidateRepository.save(candidate);
        log.info("Created candidate with id: {}", saved.getId());
        return CandidateResponseDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public CandidateResponseDTO getCandidateById(Long id) {
        log.debug("Fetching candidate with id: {}", id);
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));
        return CandidateResponseDTO.fromEntity(candidate);
    }

    @Transactional(readOnly = true)
    public Page<CandidateResponseDTO> searchAndFilterCandidates(
            String query,
            String location,
            CandidateStatus status,
            Integer minExperience,
            Integer maxExperience,
            String skill,
            Pageable pageable
    ) {
        if (minExperience != null && maxExperience != null && minExperience > maxExperience) {
            throw new IllegalArgumentException("minExperience cannot be greater than maxExperience");
        }

        log.info("Searching candidates [q={}, location={}, status={}, minExp={}, maxExp={}, skill={}]",
                query, location, status, minExperience, maxExperience, skill);

        Specification<Candidate> spec = CandidateSpecification.filterCandidates(
                query, location, status, minExperience, maxExperience, skill
        );

        return candidateRepository.findAll(spec, pageable)
                .map(CandidateResponseDTO::fromEntity);
    }

    @Transactional
    public CandidateResponseDTO updateCandidate(Long id, CandidateRequestDTO request) {
        log.info("Updating candidate with id: {}", id);

        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (!candidate.getEmail().equalsIgnoreCase(normalizedEmail)
                && candidateRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        candidate.setFirstName(request.getFirstName().trim());
        candidate.setLastName(request.getLastName().trim());
        candidate.setEmail(normalizedEmail);
        candidate.setPhone(request.getPhone());
        candidate.setLocation(request.getLocation());
        candidate.setExperienceYears(request.getExperienceYears());
        if (request.getSkills() != null) {
            candidate.setSkills(new HashSet<>(request.getSkills()));
        }
        if (request.getStatus() != null) {
            candidate.setStatus(request.getStatus());
        }
        candidate.setExpectedSalary(request.getExpectedSalary());

        Candidate updated = candidateRepository.save(candidate);
        log.info("Updated candidate with id: {}", updated.getId());
        return CandidateResponseDTO.fromEntity(updated);
    }

    @Transactional
    public void deleteCandidate(Long id) {
        log.info("Deleting candidate with id: {}", id);
        if (!candidateRepository.existsById(id)) {
            throw new CandidateNotFoundException(id);
        }
        candidateRepository.deleteById(id);
        log.info("Deleted candidate with id: {}", id);
    }
}