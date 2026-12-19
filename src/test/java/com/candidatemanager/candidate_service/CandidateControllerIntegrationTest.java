package com.candidatemanager.candidate_service;

import com.candidatemanager.candidate_service.repository.CandidateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class CandidateControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private CandidateRepository candidateRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        candidateRepository.deleteAll();
    }

    @Test
    void fullCrudAndMultiCriteriaSearchFlow() throws Exception {
        // 1. Create two candidates
        String candidate1 = """
                {
                  "firstName": "Priya",
                  "lastName": "Reddy",
                  "email": "priya.reddy@example.com",
                  "phone": "+91 9876543210",
                  "location": "Hyderabad",
                  "experienceYears": 5,
                  "skills": ["Java", "Spring Boot", "PostgreSQL"],
                  "status": "INTERVIEW",
                  "expectedSalary": 1800000
                }
                """;

        String candidate2 = """
                {
                  "firstName": "Rohan",
                  "lastName": "Verma",
                  "email": "rohan.verma@example.com",
                  "location": "Bengaluru",
                  "experienceYears": 2,
                  "skills": ["Python", "Django"],
                  "status": "NEW",
                  "expectedSalary": 1000000
                }
                """;

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidate1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("priya.reddy@example.com"));

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidate2))
                .andExpect(status().isCreated());

        // 2. Multi-criteria filter: location=Hyderabad & minExperience=3 & skill=Java
        mockMvc.perform(get("/api/v1/candidates")
                        .param("location", "Hyderabad")
                        .param("minExperience", "3")
                        .param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].firstName").value("Priya"));

        // 3. Free-text search across skills/name
        mockMvc.perform(get("/api/v1/candidates").param("q", "Python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].firstName").value("Rohan"));
    }

    @Test
    void createCandidate_InvalidInput_Returns400() throws Exception {
        String invalidPayload = """
                {
                  "firstName": "",
                  "lastName": "Test",
                  "email": "not-an-email",
                  "experienceYears": -2
                }
                """;

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.experienceYears").exists());
    }
}