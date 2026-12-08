package com.campusos.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDocumentRequest(@NotBlank @Size(max = 200) String title,
                                    @Size(max = 200000) String content) {
}
