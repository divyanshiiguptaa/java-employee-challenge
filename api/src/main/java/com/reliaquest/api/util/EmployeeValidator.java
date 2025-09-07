package com.reliaquest.api.util;

import com.reliaquest.api.model.CreateEmployeeInput;
import org.springframework.stereotype.Component;

@Component
public final class EmployeeValidator {

    private EmployeeValidator() {}

    public static void validate(CreateEmployeeInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Employee input cannot be null.");
        }
        if (input.getName() == null || input.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name cannot be null or empty.");
        }
        if (input.getSalary() == null) {
            throw new IllegalArgumentException("Salary cannot be null.");
        }
        if (input.getSalary() <= 0) {
            throw new IllegalArgumentException("Employee salary must be greater than zero.");
        }
        if (input.getAge() == null) {
            throw new IllegalArgumentException("Age cannot be null.");
        }
        if (input.getAge() > 75 || input.getAge() < 16) {
            throw new IllegalArgumentException("Age must be between 16 and 75.");
        }
        if (input.getTitle() == null) {
            throw new IllegalArgumentException("Title cannot be null.");
        }
    }
}
