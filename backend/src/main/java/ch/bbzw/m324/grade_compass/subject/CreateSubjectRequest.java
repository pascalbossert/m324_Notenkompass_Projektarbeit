package ch.bbzw.m324.grade_compass.subject;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Shared request body for creating and renaming a subject.
public record CreateSubjectRequest(
        @NotBlank @Size(max = 100) String name
) {
}
