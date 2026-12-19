package com.candidatemanager.candidate_service.repository;

import com.candidatemanager.candidate_service.entity.Candidate;
import com.candidatemanager.candidate_service.entity.CandidateStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class CandidateSpecification {

    public static Specification<Candidate> filterCandidates(
            String query,
            String location,
            CandidateStatus status,
            Integer minExperience,
            Integer maxExperience,
            String skill
    ) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            criteriaQuery.distinct(true);

            // Free-text search across firstName, lastName, email, or skills
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                Join<Candidate, String> skillsJoin = root.join("skills", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern),
                        cb.like(cb.lower(skillsJoin), pattern)
                ));
            }

            if (location != null && !location.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("location")),
                        "%" + location.trim().toLowerCase() + "%"
                ));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (minExperience != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("experienceYears"), minExperience));
            }

            if (maxExperience != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("experienceYears"), maxExperience));
            }

            if (skill != null && !skill.isBlank()) {
                Join<Candidate, String> skillsJoin = root.join("skills", JoinType.INNER);
                predicates.add(cb.like(
                        cb.lower(skillsJoin),
                        "%" + skill.trim().toLowerCase() + "%"
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}