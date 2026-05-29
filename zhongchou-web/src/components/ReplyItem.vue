<template>
  <div class="reply-item">
    <div class="comment-meta">
      <span class="comment-user">{{ reply.userNickname }}</span>
      <el-tag v-if="reply.isSupporter" type="success" size="small" effect="plain" round>已支持</el-tag>
      <template v-if="reply.replyToUserNickname">
        <span class="reply-arrow">回复</span>
        <span class="comment-user">@{{ reply.replyToUserNickname }}</span>
      </template>
      <span class="comment-time">{{ formatTime(reply.createdAt) }}</span>
    </div>
    <div class="comment-content">{{ reply.content }}</div>
    <div class="comment-actions">
      <span class="action-btn" :class="{ active: reply.likedByMe }" @click="$emit('like', reply)">
        <el-icon><Star /></el-icon>
        {{ reply.likeCount || '' }}
      </span>
      <span class="action-btn" @click="$emit('reply', reply)">回复</span>
      <span
        v-if="reply.userId === currentUserId"
        class="action-btn danger"
        @click="$emit('delete', reply)"
      >
        删除
      </span>
    </div>

    <!-- 递归渲染子回复 -->
    <div v-if="reply.replies?.length" class="nested-replies">
      <ReplyItem
        v-for="child in reply.replies"
        :key="child.id"
        :reply="child"
        :current-user-id="currentUserId"
        @reply="(r) => $emit('reply', r)"
        @delete="(r) => $emit('delete', r)"
      />
    </div>
  </div>
</template>

<script setup>
import { Star } from '@element-plus/icons-vue'

defineProps({
  reply: { type: Object, required: true },
  currentUserId: { type: Number, default: null }
})

defineEmits(['reply', 'delete', 'like'])

function formatTime(t) {
  if (!t) return ''
  const date = new Date(t)
  const now = new Date()
  const diff = (now - date) / 1000
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  if (diff < 2592000) return Math.floor(diff / 86400) + '天前'
  return t.replace('T', ' ').substring(0, 16)
}
</script>

<style scoped>
.reply-item {
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}
.reply-item:last-child {
  border-bottom: none;
}
.comment-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}
.comment-user {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}
.comment-time {
  font-size: 12px;
  color: #c0c4cc;
}
.comment-content {
  font-size: 14px;
  line-height: 1.6;
  color: #4b5563;
  word-break: break-all;
}
.comment-actions {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}
.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  cursor: pointer;
  user-select: none;
  transition: color 0.2s;
}
.action-btn:hover {
  color: #409eff;
}
.action-btn.active {
  color: #e6a23c;
}
.action-btn.danger:hover {
  color: #f56c6c;
}
.reply-arrow {
  font-size: 12px;
  color: #c0c4cc;
}
.nested-replies {
  margin-top: 8px;
  padding-left: 16px;
  border-left: 2px solid #e4e7ed;
}
</style>
