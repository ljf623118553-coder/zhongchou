<template>
  <section v-loading="loading">
    <el-page-header @back="$router.back()">
      <template #content>{{ isDraft ? '编辑项目' : '项目详情' }}</template>
      <template #extra>
        <template v-if="isDraft">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
          <el-button type="success" :loading="submitting" @click="handleSubmit">保存并提交审核</el-button>
        </template>
      </template>
    </el-page-header>

    <div v-if="project" style="margin-top: 24px">
      <!-- 草稿：编辑模式 -->
      <el-row v-if="isDraft" :gutter="24">
        <el-col :span="16">
          <el-card shadow="never">
            <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
              <el-form-item label="项目标题" prop="title">
                <el-input v-model="form.title" maxlength="120" />
              </el-form-item>
              <el-form-item label="项目摘要" prop="summary">
                <el-input v-model="form.summary" type="textarea" :rows="2" maxlength="255" />
              </el-form-item>
              <el-form-item label="项目分类" prop="categoryId">
                <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                  <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="目标金额" prop="targetAmount">
                <el-input-number v-model="form.targetAmount" :min="1" :precision="2" style="width: 220px" />
              </el-form-item>
              <el-form-item label="截止时间" prop="endTime">
                <el-date-picker v-model="form.endTime" type="date" value-format="YYYY-MM-DDTHH:mm:ss" :default-time="defaultTime" style="width: 100%" @change="onEndDateChange" />
              </el-form-item>
              <el-form-item label="封面图">
                <div class="cover-upload-wrap">
                  <el-upload
                    :show-file-list="false"
                    :before-upload="handleCoverUpload"
                    accept="image/*"
                    :loading="uploadingCover"
                  >
                    <img v-if="form.coverUrl" :src="form.coverUrl" class="cover-preview" @error="form.coverUrl = ''" />
                    <div v-else class="cover-placeholder">
                      <el-icon :size="28"><Plus /></el-icon>
                      <span>点击上传封面</span>
                    </div>
                  </el-upload>
                  <el-input v-if="form.coverUrl" v-model="form.coverUrl" placeholder="或输入图片URL" style="margin-top: 8px" clearable />
                </div>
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
          <el-card shadow="never" class="preview-card">
            <template #header><span class="card-header-title">预览</span></template>
            <div class="preview-cover">
              <span class="cover-badge">{{ getCategoryName(form.categoryId) }}</span>
            </div>
            <h3 class="preview-title">{{ form.title || '未填写标题' }}</h3>
            <p class="preview-summary">{{ form.summary || '未填写摘要' }}</p>
            <div class="preview-meta">
              <span><strong class="money">¥{{ form.targetAmount }}</strong> 目标</span>
              <span>{{ form.rewards.length }} 个回报档位</span>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 非草稿：只读模式 -->
      <template v-else>
        <el-row :gutter="24">
          <el-col :span="16">
            <el-card shadow="never">
              <h2 class="detail-title">{{ project.title }}</h2>
              <p class="summary">{{ project.summary }}</p>
              <el-descriptions :column="2" border style="margin-top: 16px">
                <el-descriptions-item label="分类">{{ project.categoryName || '未分类' }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="statusTag(project.status)" round>{{ statusLabel(project.status) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="目标金额"><span class="money">¥{{ project.targetAmount }}</span></el-descriptions-item>
                <el-descriptions-item label="已筹金额"><span class="money">¥{{ project.currentAmount }}</span></el-descriptions-item>
                <el-descriptions-item label="支持人数">{{ project.supporterCount }}</el-descriptions-item>
                <el-descriptions-item label="截止时间">{{ formatTime(project.endTime) }}</el-descriptions-item>
              </el-descriptions>
              <div v-if="project.rejectReason" class="reject-reason">
                <strong>驳回原因：</strong>{{ project.rejectReason }}
              </div>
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
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyProjectDetail, updateMyProject, submitProject } from '../../api/project'
import { listCategories } from '../../api/category'
import { uploadImage } from '../../api/upload'

const route = useRoute()
const router = useRouter()
const project = ref(null)
const categories = ref([])
const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const isDraft = computed(() => project.value?.status === 'DRAFT')

const defaultTime = new Date(2000, 1, 1, 23, 59, 0)
const uploadingCover = ref(false)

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

async function handleCoverUpload(file) {
  uploadingCover.value = true
  try {
    const { data } = await uploadImage(file)
    form.coverUrl = data.data
    ElMessage.success('封面上传成功')
  } catch {
    ElMessage.error('封面上传失败')
  } finally {
    uploadingCover.value = false
  }
  return false
}

const form = reactive({
  title: '',
  summary: '',
  categoryId: null,
  targetAmount: 10000,
  endTime: '',
  coverUrl: '',
  detail: '',
  rewards: []
})

const rules = {
  title: [{ required: true, message: '请输入项目标题', trigger: 'blur' }],
  summary: [{ required: true, message: '请输入项目摘要', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  targetAmount: [{ required: true, message: '请输入目标金额', trigger: 'blur' }],
  endTime: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

onMounted(async () => {
  loading.value = true
  try {
    const [projRes, catRes] = await Promise.all([
      getMyProjectDetail(route.params.id),
      listCategories()
    ])
    project.value = projRes.data.data
    categories.value = catRes.data.data

    // 填充表单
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
    form.coverUrl = project.value.coverUrl || ''
    form.detail = project.value.detail || ''
    form.rewards = (project.value.rewards || []).map(r => ({ ...r }))
  } finally {
    loading.value = false
  }
})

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

function buildSaveData() {
  return {
    title: form.title,
    summary: form.summary,
    categoryId: form.categoryId,
    targetAmount: form.targetAmount,
    endTime: form.endTime,
    coverUrl: form.coverUrl || null,
    detail: form.detail,
    rewards: form.rewards.filter(r => r.title && r.amount).map(r => ({
      id: r.id,
      title: r.title,
      description: r.description,
      amount: r.amount,
      totalQuantity: r.totalQuantity,
      deliveryTime: r.deliveryTime
    }))
  }
}

async function handleSave() {
  await formRef.value.validate()
  // 验证回报档位
  const validRewards = form.rewards.filter(r => r.title && r.amount)
  if (validRewards.length === 0) {
    ElMessage.warning('请至少添加一个回报档位')
    return
  }
  saving.value = true
  try {
    await updateMyProject(route.params.id, buildSaveData())
    ElMessage.success('保存成功')
    router.push('/user/projects')
  } catch {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

async function handleSubmit() {
  await formRef.value.validate()
  // 验证回报档位
  const validRewards = form.rewards.filter(r => r.title && r.amount)
  if (validRewards.length === 0) {
    ElMessage.warning('请至少添加一个回报档位')
    return
  }
  submitting.value = true
  try {
    await updateMyProject(route.params.id, buildSaveData())
    await submitProject(route.params.id)
    ElMessage.success('已保存并提交审核')
    router.push('/user/projects')
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.back()
}

function getCategoryName(id) {
  const c = categories.value.find(item => item.id === id)
  return c ? c.name : '未分类'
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
    PENDING_AUDIT: 'warning', REJECTED: 'danger', FUNDING: 'success'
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
.reject-reason {
  margin-top: 16px;
  padding: 12px 16px;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 10px;
  color: #991b1b;
  font-size: 14px;
}
.card-header-title {
  font-weight: 600;
  font-size: 15px;
}
.preview-cover {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 120px;
  background: linear-gradient(135deg, #e8f3ff 0%, #f0e8ff 100%);
  border-radius: 10px;
  margin-bottom: 12px;
}
.cover-badge {
  background: rgba(255, 255, 255, 0.9);
  padding: 6px 16px;
  border-radius: 20px;
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
}
.preview-title {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.preview-summary {
  color: #606266;
  font-size: 13px;
  margin: 0 0 12px;
}
.preview-meta {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 13px;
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
.cover-upload-wrap {
  width: 100%;
}
.cover-preview {
  width: 200px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
}
.cover-placeholder {
  width: 200px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  color: #909399;
  cursor: pointer;
  transition: border-color 0.2s;
}
.cover-placeholder:hover {
  border-color: #409eff;
  color: #409eff;
}
.cover-placeholder span {
  font-size: 13px;
  margin-top: 4px;
}
</style>
