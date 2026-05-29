<template>
  <el-card shadow="never" class="comment-section">
    <template #header>
      <div class="comment-header">
        <span class="comment-title">评论 ({{ total }})</span>
        <el-radio-group v-model="sort" size="small" @change="loadComments">
          <el-radio-button value="time">最新</el-radio-button>
          <el-radio-button value="like">最热</el-radio-button>
        </el-radio-group>
      </div>
    </template>

    <!-- 发表评论 -->
    <div class="comment-input">
      <el-input
        v-model="newComment"
        type="textarea"
        :rows="2"
        :placeholder="replyTo ? `回复 @${replyTo.userNickname}...` : '说点什么...'"
        maxlength="1000"
        show-word-limit
      />
      <div class="comment-input-actions">
        <el-button v-if="replyTo" text size="small" @click="cancelReply">取消回复</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">
          {{ replyTo ? '回复' : '发表评论' }}
        </el-button>
      </div>
    </div>

    <!-- 评论列表 -->
    <div v-loading="loading">
      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <div class="comment-main">
          <div class="comment-avatar">
            <el-avatar :size="40" class="avatar-inner">{{ (comment.userNickname || '?')[0] }}</el-avatar>
          </div>
          <div class="comment-body">
            <div class="comment-meta">
              <span class="comment-user">{{ comment.userNickname }}</span>
              <el-tag v-if="comment.isSupporter" type="success" size="small" effect="plain" round>已支持</el-tag>
              <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-actions">
              <span class="action-btn" :class="{ active: comment.likedByMe }" @click="handleLike(comment)">
                <el-icon><Star /></el-icon>
                {{ comment.likeCount || '' }}
              </span>
              <span class="action-btn" @click="setReply(comment)">回复</span>
              <span
                v-if="comment.userId === currentUserId"
                class="action-btn danger"
                @click="handleDelete(comment)"
              >
                删除
              </span>
            </div>

            <!-- 嵌套回复列表（递归） -->
            <div v-if="comment.replies?.length" class="reply-list">
              <ReplyItem
                v-for="reply in comment.replies"
                :key="reply.id"
                :reply="reply"
                :current-user-id="currentUserId"
                @reply="onNestedReply"
                @delete="onNestedDelete"
              />
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发吧" :image-size="80" />
    </div>

    <!-- 加载更多 -->
    <div v-if="hasMore" class="load-more">
      <el-button text @click="loadMore">加载更多</el-button>
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Star } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getComments, createComment, toggleLike, deleteComment } from '../api/comment'
import { useUserStore } from '../stores/user'
import ReplyItem from './ReplyItem.vue'

const props = defineProps({
  projectId: { type: Number, required: true }
})

const userStore = useUserStore()
const currentUserId = computed(() => userStore.user?.userId)

const comments = ref([])
const total = ref(0)
const sort = ref('time')
const pageNum = ref(1)
const pageSize = ref(20)
const loading = ref(false)
const hasMore = ref(false)
const newComment = ref('')
const submitting = ref(false)
const replyTo = ref(null)

onMounted(() => loadComments())

async function loadComments() {
  loading.value = true
  pageNum.value = 1
  try {
    const { data } = await getComments(props.projectId, {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sort: sort.value
    })
    comments.value = data.data.records
    total.value = data.data.total
    hasMore.value = comments.value.length < total.value
  } finally {
    loading.value = false
  }
}

async function loadMore() {
  pageNum.value++
  const { data } = await getComments(props.projectId, {
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    sort: sort.value
  })
  comments.value.push(...data.data.records)
  hasMore.value = comments.value.length < data.data.total
}

async function handleSubmit() {
  if (!newComment.value.trim()) return
  submitting.value = true
  try {
    await createComment({
      projectId: props.projectId,
      parentId: replyTo.value?.id || null,
      replyToUserId: replyTo.value?.userId || null,
      content: newComment.value.trim()
    })
    const isReply = !!replyTo.value
    newComment.value = ''
    replyTo.value = null
    ElMessage.success(isReply ? '回复成功' : '评论成功')
    loadComments()
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

function setReply(comment) {
  replyTo.value = comment
}

function cancelReply() {
  replyTo.value = null
}

function onNestedReply(reply) {
  replyTo.value = reply
}

async function onNestedDelete(reply) {
  try {
    await ElMessageBox.confirm('确定删除这条评论？', '提示')
    await deleteComment(reply.id)
    ElMessage.success('已删除')
    loadComments()
  } catch {}
}

async function handleLike(comment) {
  await toggleLike(comment.id)
  comment.likedByMe = !comment.likedByMe
  comment.likeCount += comment.likedByMe ? 1 : -1
}

async function handleDelete(comment) {
  try {
    await ElMessageBox.confirm('确定删除这条评论？', '提示')
    await deleteComment(comment.id)
    ElMessage.success('已删除')
    loadComments()
  } catch {}
}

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
.comment-section {
  margin-top: 24px;
  border-radius: 12px;
}
.comment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.comment-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.comment-input {
  margin-bottom: 24px;
}
.comment-input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}
.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #f2f3f5;
}
.comment-item:last-child {
  border-bottom: none;
}
.comment-main {
  display: flex;
  gap: 12px;
}
.avatar-inner {
  background: linear-gradient(135deg, #409eff, #764abc);
  color: #fff;
  font-weight: 600;
}
.comment-body {
  flex: 1;
  min-width: 0;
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
.reply-list {
  margin-top: 12px;
  padding: 12px 16px;
  background: #f9fafb;
  border-radius: 8px;
}
.load-more {
  text-align: center;
  padding: 12px 0;
}
</style>
