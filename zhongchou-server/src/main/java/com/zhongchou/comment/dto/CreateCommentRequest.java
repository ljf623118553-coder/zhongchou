package com.zhongchou.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCommentRequest(
        @NotNull Long projectId,
        Long parentId,
        Long replyToUserId,
        @NotBlank String content
) {
}
