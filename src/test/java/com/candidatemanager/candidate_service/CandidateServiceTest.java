package com.candidatemanager.candidate_service;

import com.candidatemanager.candidate_service.dto.CandidateRequestDTO;
import com.candidatemanager.candidate_service.dto.CandidateResponseDTO;
import com.candidatemanager.candidate_service.entity.Candidate;
import com.candidatemanager.candidate_service.entity.CandidateStatus;
import com.candidatemanager.candidate_service.exception.CandidateNotFoundException;
import com.candidatemanager.candidate_service.exception.DuplicateEmailException;
import com.candidatemanager.candidate_service.repository.CandidateRepository;
import com.candidatemanager.candidate_service.service.CandidateService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateService candidateService;

    @Test
    void createCandidate_Success() {
        CandidateRequestDTO request = CandidateRequestDTO.builder()
                .firstName("Aarav")
                .lastName("Sharma")
                .email("aarav@example.com")
                .location("Hyderabad")
                .experienceYears(4)
                .skills(Set.of("Java", "Spring Boot"))
                .expectedSalary(new BigDecimal("1500000"))
                .build();

        Candidate saved = Candidate.builder()
                .id(1L)
                .firstName("Aarav")
                .lastName("Sharma")
                .email("aarav@example.com")
                .location("Hyderabad")
                .experienceYears(4)
                .skills(Set.of("Java", "Spring Boot"))
                .status(CandidateStatus.NEW)
                .build();

        when(candidateRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(candidateRepository.save(any(Candidate.class))).thenReturn(saved);

        CandidateResponseDTO response = candidateService.createCandidate(request);

        assertEquals(1L, response.getId());
        assertEquals("aarav@example.com", response.getEmail());
        assertEquals(CandidateStatus.NEW, response.getStatus());
        verify(candidateRepository).save(any(Candidate.class));
    }

    @Test
    void createCandidate_DuplicateEmail_ThrowsException() {
        CandidateRequestDTO request = CandidateRequestDTO.builder()
                .firstName("Aarav")
                .lastName("Sharma")
                .email("duplicate@example.com")
                .build();

        when(candidateRepository.existsByEmailIgnoreCase("duplicate@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> candidateService.createCandidate(request));
        verify(candidateRepository, never()).save(any());
    }

    @Test
    void getCandidateById_NotFound_ThrowsException() {
        when(candidateRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CandidateNotFoundException.class, () -> candidateService.getCandidateById(99L));
    }

    @Test
    void deleteCandidate_NotFound_ThrowsException() {
        when(candidateRepository.existsById(99L)).thenReturn(false);

        assertThrows(CandidateNotFoundException.class, () -> candidateService.deleteCandidate(99L));
    }
}