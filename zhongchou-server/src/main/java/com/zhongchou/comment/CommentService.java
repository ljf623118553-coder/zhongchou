package com.zhongchou.comment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhongchou.comment.dto.CommentResponse;
import com.zhongchou.comment.dto.CreateCommentRequest;
import com.zhongchou.entity.*;
import com.zhongchou.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final ProjectCommentMapper commentMapper;
    private final CommentLikeMapper likeMapper;
    private final SysUserMapper userMapper;
    private final SupportOrderMapper orderMapper;

    @Transactional
    public Long createComment(Long userId, CreateCommentRequest request) {
        ProjectComment comment = new ProjectComment();
        comment.setProjectId(request.projectId());
        comment.setUserId(userId);
        comment.setParentId(request.parentId());
        comment.setReplyToUserId(request.replyToUserId());
        comment.setContent(request.content());
        comment.setLikeCount(0);
        commentMapper.insert(comment);
        return comment.getId();
    }

    public Page<CommentResponse> pageTopComments(Long projectId, int pageNum, int pageSize, String sort, Long currentUserId) {
        LambdaQueryWrapper<ProjectComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectComment::getProjectId, projectId)
                .isNull(ProjectComment::getParentId);

        if ("like".equals(sort)) {
            wrapper.orderByDesc(ProjectComment::getLikeCount)
                    .orderByDesc(ProjectComment::getCreatedAt);
        } else {
            wrapper.orderByDesc(ProjectComment::getCreatedAt);
        }

        Page<ProjectComment> page = commentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Page<CommentResponse> result = new Page<>(pageNum, pageSize, page.getTotal());

        // 查询支持者集合
        Set<Long> supporterIds = getSupporterUserIds(projectId);

        // 查询当前用户点赞的评论
        Set<Long> likedIds = currentUserId != null ? getLikedCommentIds(currentUserId) : Set.of();

        // 加载该项目所有回复（非顶层评论），递归构建评论树
        List<Long> topIds = page.getRecords().stream().map(ProjectComment::getId).toList();
        Map<Long, List<CommentResponse>> replyTree = topIds.isEmpty()
                ? Map.of()
                : buildReplyTree(projectId, topIds, supporterIds, likedIds, currentUserId);

        List<CommentResponse> records = page.getRecords().stream()
                .map(c -> toResponse(c, replyTree.getOrDefault(c.getId(), List.of()), supporterIds, likedIds, currentUserId))
                .toList();
        result.setRecords(records);

        return result;
    }

    @Transactional
    public void toggleLike(Long commentId, Long userId) {
        CommentLike existing = likeMapper.selectOne(
                new LambdaQueryWrapper<CommentLike>()
                        .eq(CommentLike::getCommentId, commentId)
                        .eq(CommentLike::getUserId, userId)
        );

        ProjectComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new IllegalArgumentException("评论不存在");
        }

        if (existing != null) {
            likeMapper.deleteById(existing.getId());
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
        } else {
            CommentLike like = new CommentLike();
            like.setCommentId(commentId);
            like.setUserId(userId);
            likeMapper.insert(like);
            comment.setLikeCount(comment.getLikeCount() + 1);
        }
        commentMapper.updateById(comment);
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId, boolean isAdmin) {
        ProjectComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new IllegalArgumentException("评论不存在");
        }
        if (!isAdmin && !comment.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权删除此评论");
        }

        // 递归收集所有子孙评论ID
        List<Long> allDescendantIds = new ArrayList<>();
        collectDescendantIds(commentId, allDescendantIds);

        // 删除所有子孙评论的点赞和评论本身
        for (Long descId : allDescendantIds) {
            likeMapper.delete(new LambdaQueryWrapper<CommentLike>().eq(CommentLike::getCommentId, descId));
            commentMapper.deleteById(descId);
        }

        // 删除当前评论的点赞和评论本身
        likeMapper.delete(new LambdaQueryWrapper<CommentLike>().eq(CommentLike::getCommentId, commentId));
        commentMapper.deleteById(commentId);
    }

    private void collectDescendantIds(Long parentId, List<Long> result) {
        List<ProjectComment> children = commentMapper.selectList(
                new LambdaQueryWrapper<ProjectComment>().eq(ProjectComment::getParentId, parentId)
        );
        for (ProjectComment child : children) {
            result.add(child.getId());
            collectDescendantIds(child.getId(), result);
        }
    }

    private Map<Long, List<CommentResponse>> buildReplyTree(Long projectId, List<Long> topIds,
                                                              Set<Long> supporterIds, Set<Long> likedIds, Long currentUserId) {
        // 加载该项目所有非顶层评论
        List<ProjectComment> allReplies = commentMapper.selectList(
                new LambdaQueryWrapper<ProjectComment>()
                        .eq(ProjectComment::getProjectId, projectId)
                        .isNotNull(ProjectComment::getParentId)
                        .orderByAsc(ProjectComment::getCreatedAt)
        );
        if (allReplies.isEmpty()) return Map.of();

        // 批量查询被回复人昵称
        Set<Long> replyToUserIds = allReplies.stream()
                .map(ProjectComment::getReplyToUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> nicknameMap = new HashMap<>();
        if (!replyToUserIds.isEmpty()) {
            userMapper.selectBatchIds(replyToUserIds)
                    .forEach(u -> nicknameMap.put(u.getId(), u.getNickname()));
        }

        // 按 parentId 分组
        Map<Long, List<ProjectComment>> childrenMap = allReplies.stream()
                .collect(Collectors.groupingBy(ProjectComment::getParentId));

        // 递归构建评论树
        Map<Long, List<CommentResponse>> result = new HashMap<>();
        for (Long topId : topIds) {
            result.put(topId, buildChildren(topId, childrenMap, supporterIds, likedIds, currentUserId, nicknameMap));
        }
        return result;
    }

    private List<CommentResponse> buildChildren(Long parentId, Map<Long, List<ProjectComment>> childrenMap,
                                                  Set<Long> supporterIds, Set<Long> likedIds,
                                                  Long currentUserId, Map<Long, String> nicknameMap) {
        List<ProjectComment> children = childrenMap.getOrDefault(parentId, List.of());
        return children.stream().map(child -> {
            String replyToName = child.getReplyToUserId() != null ? nicknameMap.get(child.getReplyToUserId()) : null;
            List<CommentResponse> nestedReplies = buildChildren(child.getId(), childrenMap, supporterIds, likedIds, currentUserId, nicknameMap);
            return toResponse(child, nestedReplies, supporterIds, likedIds, currentUserId, replyToName);
        }).toList();
    }

    private Set<Long> getSupporterUserIds(Long projectId) {
        List<SupportOrder> orders = orderMapper.selectList(
                new LambdaQueryWrapper<SupportOrder>()
                        .eq(SupportOrder::getProjectId, projectId)
                        .eq(SupportOrder::getStatus, "PAID")
        );
        return orders.stream().map(SupportOrder::getUserId).collect(Collectors.toSet());
    }

    private Set<Long> getLikedCommentIds(Long userId) {
        List<CommentLike> likes = likeMapper.selectList(
                new LambdaQueryWrapper<CommentLike>().eq(CommentLike::getUserId, userId)
        );
        return likes.stream().map(CommentLike::getCommentId).collect(Collectors.toSet());
    }

    private CommentResponse toResponse(ProjectComment c, List<CommentResponse> replies,
                                        Set<Long> supporterIds, Set<Long> likedIds, Long currentUserId) {
        return toResponse(c, replies, supporterIds, likedIds, currentUserId, null);
    }

    private CommentResponse toResponse(ProjectComment c, List<CommentResponse> replies,
                                        Set<Long> supporterIds, Set<Long> likedIds,
                                        Long currentUserId, String replyToUserNickname) {
        SysUser user = userMapper.selectById(c.getUserId());
        return new CommentResponse(
                c.getId(),
                c.getProjectId(),
                c.getUserId(),
                user != null ? user.getNickname() : "未知用户",
                user != null ? user.getAvatarUrl() : null,
                supporterIds.contains(c.getUserId()),
                c.getParentId(),
                c.getReplyToUserId(),
                replyToUserNickname,
                c.getContent(),
                c.getLikeCount(),
                likedIds.contains(c.getId()),
                c.getCreatedAt(),
                replies
        );
    }
}
