package com.reliaquest.api.exception;

/** Thrown when an employee cannot be found by the given identifier. */
public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String id) {
        super("Employee not found with ID: " + id);
    }
}
