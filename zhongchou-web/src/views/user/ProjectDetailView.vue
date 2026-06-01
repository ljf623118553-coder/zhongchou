<template>
  <section v-if="project" class="detail-page">
    <el-page-header @back="$router.back()">
      <template #content>{{ project.title }}</template>
    </el-page-header>

    <el-row :gutter="24" style="margin-top: 20px">
      <el-col :xs="24" :md="14">
        <el-card shadow="never" class="detail-card">
          <div class="detail-cover">
            <img v-if="project.coverUrl" :src="project.coverUrl" class="cover-image" @error="$event.target.style.display='none'" />
            <span class="cover-badge">{{ project.categoryName || '未分类' }}</span>
          </div>
          <h2 class="detail-title">{{ project.title }}</h2>
          <p class="detail-summary">{{ project.summary }}</p>
          <div v-if="project.detail" class="project-detail-text" v-html="project.detail" />
        </el-card>
      </el-col>

      <el-col :xs="24" :md="10">
        <el-card shadow="never" class="funding-card">
          <div class="funding-stats">
            <div class="funding-main">
              <span class="funding-amount">¥{{ project.currentAmount }}</span>
              <span class="funding-label">已筹金额</span>
            </div>
            <div class="funding-divider"></div>
            <div class="funding-main">
              <span class="funding-amount">{{ project.supporterCount }}</span>
              <span class="funding-label">支持人数</span>
            </div>
          </div>
          <el-progress :percentage="progress" :stroke-width="16" text-inside class="funding-progress" />
          <div class="funding-target">目标 ¥{{ project.targetAmount }}</div>
          <div v-if="project.endTime" class="end-time">
            众筹截止：{{ project.endTime.replace('T', ' ').substring(0, 16) }}
          </div>
        </el-card>

        <el-card shadow="never" style="margin-top: 16px" class="reward-card">
          <template #header>
            <span class="reward-card-title">选择回报档位</span>
          </template>
          <div
            v-for="reward in project.rewards"
            :key="reward.id"
            class="reward-item"
            :class="{ active: selectedReward?.id === reward.id }"
            @click="isLoggedIn && (selectedReward = reward)"
          >
            <div class="reward-amount">¥{{ reward.amount }}</div>
            <div class="reward-title">{{ reward.title }}</div>
            <div class="reward-desc">{{ reward.description }}</div>
            <div class="reward-info">
              <span v-if="reward.totalQuantity">限量 {{ reward.totalQuantity }} 份，剩余 {{ reward.remainingQuantity }} 份</span>
              <span v-else>不限量</span>
              <span v-if="reward.deliveryTime">预计 {{ reward.deliveryTime }} 发货</span>
            </div>
          </div>

          <template v-if="isLoggedIn">
            <el-button
              type="primary"
              size="large"
              style="width: 100%; margin-top: 16px"
              :disabled="!selectedReward"
              :loading="submitting"
              @click="handleSupport"
            >
              {{ selectedReward ? `支持 ¥${selectedReward.amount}` : '请先选择回报档位' }}
            </el-button>
          </template>
          <template v-else>
            <el-button
              type="primary"
              size="large"
              style="width: 100%; margin-top: 16px"
              @click="$router.push('/login')"
            >
              登录后参与众筹
            </el-button>
          </template>
        </el-card>
      </el-col>
    </el-row>

    <!-- 评论区 -->
    <template v-if="isLoggedIn">
      <CommentSection :project-id="Number(route.params.id)" />
    </template>
    <template v-else>
      <el-card shadow="never" style="margin-top: 24px">
        <el-empty description="登录后查看和发表评论">
          <el-button type="primary" @click="$router.push('/login')">登录</el-button>
        </el-empty>
      </el-card>
    </template>
  </section>

  <el-skeleton v-else :rows="10" animated />
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getProject } from '../../api/project'
import { createOrder } from '../../api/order'
import { mockPayConfirm } from '../../api/payment'
import CommentSection from '../../components/CommentSection.vue'

const route = useRoute()
const project = ref(null)
const selectedReward = ref(null)
const submitting = ref(false)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

const progress = computed(() => {
  if (!project.value || !project.value.targetAmount) return 0
  return Math.min(100, Math.round((project.value.currentAmount / project.value.targetAmount) * 100))
})

onMounted(async () => {
  const { data } = await getProject(route.params.id)
  project.value = data.data
  if (project.value.rewards?.length && isLoggedIn.value) {
    selectedReward.value = project.value.rewards[0]
  }
})

async function handleSupport() {
  if (!selectedReward.value) return
  submitting.value = true
  try {
    const { data: orderRes } = await createOrder({
      projectId: project.value.id,
      rewardId: selectedReward.value.id
    })

    await ElMessageBox.confirm(
      `当前为模拟支付，确认后将支付 ¥${selectedReward.value.amount}`,
      '确认支付'
    )

    await mockPayConfirm(orderRes.data.id)
    ElMessage.success('支付成功！')

    // 刷新项目数据
    const { data } = await getProject(route.params.id)
    project.value = data.data
  } catch (e) {
    // 用户取消或接口报错
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.detail-card {
  overflow: hidden;
}
.detail-cover {
  position: relative;
  height: 240px;
  margin: -20px -20px 20px -20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8f3ff 0%, #f0e8ff 100%);
  color: #409eff;
  font-weight: 700;
  font-size: 16px;
  overflow: hidden;
}
.cover-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.cover-badge {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}
.detail-title {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}
.detail-summary {
  color: #606266;
  font-size: 15px;
  line-height: 1.6;
  margin: 0 0 16px;
}
.funding-card {
  overflow: hidden;
}
.funding-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  margin-bottom: 20px;
}
.funding-main {
  text-align: center;
}
.funding-amount {
  display: block;
  font-size: 28px;
  font-weight: 700;
  color: #f56c6c;
}
.funding-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.funding-divider {
  width: 1px;
  height: 40px;
  background: #ebeef5;
}
.funding-progress {
  margin-bottom: 8px;
}
.funding-progress :deep(.el-progress-bar__outer) {
  border-radius: 100px;
}
.funding-progress :deep(.el-progress-bar__inner) {
  border-radius: 100px;
}
.funding-target {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}
.end-time {
  color: #909399;
  font-size: 13px;
}
.reward-card-title {
  font-weight: 600;
  font-size: 15px;
}
.reward-item {
  border: 2px solid #ebeef5;
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;
}
.reward-item:hover {
  border-color: #c6e2ff;
  background: #fafcff;
}
.reward-item.active {
  border-color: #409eff;
  background: #ecf5ff;
}
.reward-amount {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
  margin-bottom: 4px;
}
.reward-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 6px;
  color: #303133;
}
.reward-desc {
  color: #606266;
  font-size: 13px;
  margin-bottom: 8px;
}
.reward-info {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
}
.project-detail-text {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  line-height: 1.8;
  color: #374151;
}
</style>
