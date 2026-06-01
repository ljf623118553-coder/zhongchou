<template>
  <section v-loading="loading">
    <el-page-header @back="$router.back()">
      <template #content>{{ editing ? '编辑项目' : '项目详情' }}</template>
      <template #extra>
        <el-button v-if="!editing && project?.status !== 'REJECTED'" type="primary" @click="startEdit">编辑</el-button>
        <el-tag v-if="!editing && project?.status === 'REJECTED'" type="danger" size="large">已驳回，不可编辑</el-tag>
        <template v-if="editing">
          <el-button @click="cancelEdit">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        </template>
      </template>
    </el-page-header>

    <div v-if="project" style="margin-top: 24px">
      <!-- 只读模式 -->
      <template v-if="!editing">
        <el-row :gutter="24">
          <el-col :span="16">
            <el-card shadow="never">
              <div v-if="project.coverUrl" class="admin-cover-wrap">
                <img :src="project.coverUrl" class="admin-cover-image" @error="$event.target.parentElement.style.display='none'" />
              </div>
              <h2 class="detail-title">{{ project.title }}</h2>
              <p class="summary">{{ project.summary }}</p>
              <el-descriptions :column="2" border style="margin-top: 16px">
                <el-descriptions-item label="项目ID">{{ project.id }}</el-descriptions-item>
                <el-descriptions-item label="发起人">{{ project.creatorName }} (ID: {{ project.creatorId }})</el-descriptions-item>
                <el-descriptions-item label="分类">{{ project.categoryName || '未分类' }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="statusTag(project.status)" round>{{ statusLabel(project.status) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="目标金额"><span class="money">¥{{ project.targetAmount }}</span></el-descriptions-item>
                <el-descriptions-item label="已筹金额"><span class="money">¥{{ project.currentAmount }}</span></el-descriptions-item>
                <el-descriptions-item label="支持人数">{{ project.supporterCount }}</el-descriptions-item>
                <el-descriptions-item label="截止时间">{{ formatTime(project.endTime) }}</el-descriptions-item>
              </el-descriptions>
              <div v-if="project.detail" class="detail-content">
                <h4>项目详情</h4>
                <div v-html="project.detail" />
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="never">
              <template #header><span class="card-header-title">回报档位</span></template>
              <div v-for="reward in project.rewards" :key="reward.id" class="reward-view-item">
                <div class="reward-amount">¥{{ reward.amount }}</div>
                <div class="reward-title">{{ reward.title }}</div>
                <div class="reward-desc">{{ reward.description }}</div>
                <div class="reward-info">
                  <span v-if="reward.totalQuantity">限量 {{ reward.totalQuantity }} 份，剩余 {{ reward.remainingQuantity }} 份</span>
                  <span v-else>不限量</span>
                </div>
              </div>
              <el-empty v-if="!project.rewards?.length" description="无回报档位" :image-size="48" />
            </el-card>
          </el-col>
        </el-row>
      </template>

      <!-- 编辑模式 -->
      <template v-else>
        <el-row :gutter="24">
          <el-col :span="16">
            <el-card shadow="never">
              <el-form :model="form" label-width="100px">
                <el-form-item label="项目标题">
                  <el-input v-model="form.title" maxlength="120" />
                </el-form-item>
                <el-form-item label="项目摘要">
                  <el-input v-model="form.summary" type="textarea" :rows="2" maxlength="255" />
                </el-form-item>
                <el-form-item label="项目分类">
                  <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                    <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
                  </el-select>
                </el-form-item>
                <el-form-item label="目标金额">
                  <el-input-number v-model="form.targetAmount" :min="1" :precision="2" style="width: 220px" />
                </el-form-item>
                <el-form-item label="截止时间">
                  <el-date-picker v-model="form.endTime" type="date" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" @change="onEndDateChange" />
                </el-form-item>
                <el-form-item label="项目状态">
                  <el-select v-model="form.status" style="width: 100%">
                    <el-option label="草稿" value="DRAFT" />
                    <el-option label="待审核" value="PENDING_AUDIT" />
                    <el-option label="已驳回" value="REJECTED" />
                    <el-option label="众筹中" value="FUNDING" />
                    <el-option label="众筹成功" value="SUCCESS" />
                    <el-option label="众筹失败" value="FAILED" />
                    <el-option label="履约中" value="FULFILLING" />
                    <el-option label="已完成" value="COMPLETED" />
                    <el-option label="已下线" value="OFFLINE" />
                  </el-select>
                </el-form-item>
                <el-form-item label="封面图">
                  <el-input v-model="form.coverUrl" placeholder="图片URL" />
                </el-form-item>
                <el-form-item label="项目详情">
                  <el-input v-model="form.detail" type="textarea" :rows="6" />
                </el-form-item>
              </el-form>

              <el-divider>回报档位</el-divider>
              <div v-for="(reward, index) in form.rewards" :key="index" class="reward-edit-item">
                <div class="reward-edit-header">
                  <span class="reward-edit-index">档位 {{ index + 1 }}</span>
                  <el-button type="danger" text size="small" @click="removeReward(index)" :disabled="form.rewards.length <= 1">删除</el-button>
                </div>
                <el-row :gutter="16">
                  <el-col :span="12">
                    <el-form-item label="回报标题" label-width="80px">
                      <el-input v-model="reward.title" placeholder="回报标题" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="金额" label-width="50px">
                      <el-input-number v-model="reward.amount" :min="1" :precision="2" style="width: 100%" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="6">
                    <el-form-item label="数量" label-width="50px">
                      <el-input-number v-model="reward.totalQuantity" :min="0" style="width: 100%" placeholder="不限量留空" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-form-item label="回报说明" label-width="80px">
                  <el-input v-model="reward.description" placeholder="回报说明" />
                </el-form-item>
              </div>
              <el-button type="primary" text @click="addReward" style="margin-top: 8px">+ 添加回报档位</el-button>
            </el-card>
          </el-col>
          <el-col :span="8">
            <CommentSection :project-id="Number(route.params.id)" />
          </el-col>
        </el-row>
      </template>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminProjectDetail, updateProject } from '../../api/admin'
import { listCategories } from '../../api/category'
import CommentSection from '../../components/CommentSection.vue'

const route = useRoute()
const project = ref(null)
const loading = ref(false)
const editing = ref(false)
const saving = ref(false)
const categories = ref([])

const form = reactive({
  title: '',
  summary: '',
  categoryId: null,
  targetAmount: 0,
  endTime: '',
  status: '',
  coverUrl: '',
  detail: '',
  rewards: []
})

onMounted(async () => {
  loading.value = true
  try {
    const [projRes, catRes] = await Promise.all([
      getAdminProjectDetail(route.params.id),
      listCategories()
    ])
    project.value = projRes.data.data
    categories.value = catRes.data.data
  } finally {
    loading.value = false
  }
})

function startEdit() {
  form.title = project.value.title
  form.summary = project.value.summary
  form.categoryId = project.value.categoryId
  form.targetAmount = project.value.targetAmount
  // 处理日期格式，确保兼容
  const endTime = project.value.endTime
  if (endTime) {
    form.endTime = endTime.replace(' ', 'T').substring(0, 19)
  } else {
    form.endTime = ''
  }
  form.status = project.value.status
  form.coverUrl = project.value.coverUrl || ''
  form.detail = project.value.detail || ''
  form.rewards = (project.value.rewards || []).map(r => ({ ...r }))
  editing.value = true
}

function cancelEdit() {
  editing.value = false
}

function onEndDateChange(val) {
  if (val) {
    try {
      const d = new Date(val)
      if (isNaN(d.getTime())) return
      const pad = n => String(n).padStart(2, '0')
      form.endTime = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T23:59:00`
    } catch (e) {
      console.error('日期解析失败:', e)
    }
  }
}

function addReward() {
  form.rewards.push({ id: null, title: '', description: '', amount: 199, totalQuantity: null, deliveryTime: '' })
}

async function removeReward(index) {
  if (form.rewards.length <= 1) {
    ElMessage.warning('至少需要一个回报档位')
    return
  }
  try {
    await ElMessageBox.confirm('确定删除该回报档位？', '提示', { type: 'warning' })
    form.rewards.splice(index, 1)
  } catch {}
}

async function handleSave() {
  // 验证回报档位
  const validRewards = form.rewards.filter(r => r.title && r.amount)
  if (validRewards.length === 0) {
    ElMessage.warning('请至少添加一个回报档位')
    return
  }
  saving.value = true
  try {
    await updateProject(route.params.id, {
      title: form.title,
      summary: form.summary,
      categoryId: form.categoryId,
      targetAmount: form.targetAmount,
      endTime: form.endTime,
      status: form.status,
      coverUrl: form.coverUrl || null,
      detail: form.detail,
      rewards: validRewards.map(r => ({
        id: r.id,
        title: r.title,
        description: r.description,
        amount: r.amount,
        totalQuantity: r.totalQuantity,
        deliveryTime: r.deliveryTime
      }))
    })
    ElMessage.success('保存成功')
    editing.value = false
    // 重新加载数据
    const { data } = await getAdminProjectDetail(route.params.id)
    project.value = data.data
  } catch {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

function statusLabel(status) {
  const map = {
    DRAFT: '草稿', PENDING_AUDIT: '待审核', REJECTED: '已驳回',
    FUNDING: '众筹中', SUCCESS: '众筹成功', FAILED: '众筹失败',
    FULFILLING: '履约中', COMPLETED: '已完成', OFFLINE: '已下线'
  }
  return map[status] || status
}

function statusTag(status) {
  const map = {
    DRAFT: 'info', PENDING_AUDIT: 'warning', REJECTED: 'danger',
    FUNDING: 'success', SUCCESS: '', FAILED: 'info'
  }
  return map[status] || 'info'
}

function formatTime(t) {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 19)
}
</script>

<style scoped>
.detail-title {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}
.admin-cover-wrap {
  margin: -20px -20px 20px -20px;
  max-height: 240px;
  overflow: hidden;
  border-radius: 4px 4px 0 0;
}
.admin-cover-image {
  width: 100%;
  height: 240px;
  object-fit: cover;
  display: block;
}
.summary {
  color: #606266;
  font-size: 15px;
  margin-bottom: 16px;
}
.money {
  color: #f56c6c;
  font-weight: 600;
}
.detail-content {
  margin-top: 24px;
  line-height: 1.8;
  color: #374151;
}
.detail-content h4 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}
.card-header-title {
  font-weight: 600;
  font-size: 15px;
}
.reward-view-item {
  padding: 14px;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  margin-bottom: 12px;
  transition: all 0.2s;
}
.reward-view-item:hover {
  border-color: #c6e2ff;
  background: #fafcff;
}
.reward-amount {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}
.reward-title {
  font-size: 14px;
  font-weight: 600;
  margin: 4px 0;
  color: #303133;
}
.reward-desc {
  font-size: 13px;
  color: #606266;
}
.reward-info {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.reward-edit-item {
  padding: 16px 20px;
  background: #f9fafb;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  margin-bottom: 16px;
}
.reward-edit-item :deep(.el-form-item) {
  margin-bottom: 12px;
}
.reward-edit-item :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}
.reward-edit-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.reward-edit-index {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
</style>
