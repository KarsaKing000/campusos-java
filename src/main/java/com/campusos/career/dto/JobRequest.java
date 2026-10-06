package com.campusos.career.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobRequest(@NotBlank @Size(max = 160) String company,
                         @NotBlank @Size(max = 160) String title,
                         @NotBlank @Size(max = 100000) String jdContent,
                         @Size(max = 2000) String skills,
                         @Size(max = 30) String status) {
}
