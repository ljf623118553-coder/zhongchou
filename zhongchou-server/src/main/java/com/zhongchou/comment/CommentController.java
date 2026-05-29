package com.zhongchou.comment;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhongchou.comment.dto.CommentResponse;
import com.zhongchou.comment.dto.CreateCommentRequest;
import com.zhongchou.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ApiResponse<Long> createComment(@Valid @RequestBody CreateCommentRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(commentService.createComment(userId, request));
    }

    @GetMapping("/project/{projectId}")
    public ApiResponse<Page<CommentResponse>> listComments(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "time") String sort) {
        Long currentUserId = null;
        try {
            currentUserId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        } catch (Exception ignored) {
        }
        return ApiResponse.success(commentService.pageTopComments(projectId, pageNum, pageSize, sort, currentUserId));
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Void> toggleLike(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        commentService.toggleLike(id, userId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        String role = (String) cn.dev33.satoken.stp.StpUtil.getSession().get("role");
        boolean isAdmin = "ADMIN".equals(role);
        commentService.deleteComment(id, userId, isAdmin);
        return ApiResponse.success();
    }
}
