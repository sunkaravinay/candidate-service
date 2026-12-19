package com.candidatemanager.candidate_service.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("A candidate with email '" + email + "' already exists.");
    }
}