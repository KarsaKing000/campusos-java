package com.campusos.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiTaskRequest(@NotBlank @Size(max = 40) String taskType,
                            @NotBlank @Size(max = 200000) String inputText) {
}
