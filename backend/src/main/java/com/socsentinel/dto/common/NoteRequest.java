package com.socsentinel.dto.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record NoteRequest(
        @NotBlank(message = "Note content is required")
        @Size(max = 4000, message = "Note content must not exceed 4000 characters")
        String content,

        @Size(max = 40, message = "Note type must not exceed 40 characters")
        String noteType
) {
}
