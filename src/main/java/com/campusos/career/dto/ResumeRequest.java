package com.campusos.career.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResumeRequest(@NotBlank @Size(max = 160) String title,
                            @NotBlank @Size(max = 200000) String content) {
}
