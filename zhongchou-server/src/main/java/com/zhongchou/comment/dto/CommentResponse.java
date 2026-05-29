package com.zhongchou.comment.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(
        Long id,
        Long projectId,
        Long userId,
        String userNickname,
        String userAvatar,
        boolean isSupporter,
        Long parentId,
        Long replyToUserId,
        String replyToUserNickname,
        String content,
        int likeCount,
        boolean likedByMe,
        LocalDateTime createdAt,
        List<CommentResponse> replies
) {
}
