package com.campusos.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjectRequest(@NotBlank @Size(max = 200) String name,
                             @Size(max = 100000) String description,
                             @Size(max = 30) String status,
                             LocalDate startedAt,
                             LocalDate endedAt) {
}
