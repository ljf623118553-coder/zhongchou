package com.zhongchou.project.dto;

import jakarta.validation.constraints.NotBlank;

public record AuditRequest(
        @NotBlank String result,
        String reason
) {
}
