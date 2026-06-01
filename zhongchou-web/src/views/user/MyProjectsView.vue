<template>
  <section>
    <div class="page-title">
      <h2>我的项目</h2>
      <el-button type="primary" @click="showDialog = true">发布项目</el-button>
    </div>

    <el-card shadow="never" style="border-radius: 12px">
      <el-table :data="projects" v-loading="loading" empty-text="暂无项目" style="width: 100%">
        <el-table-column prop="title" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="targetAmount" label="目标金额" width="110">
          <template #default="{ row }"><span class="money">¥{{ row.targetAmount }}</span></template>
        </el-table-column>
        <el-table-column prop="currentAmount" label="已筹金额" width="110">
          <template #default="{ row }"><span class="money">¥{{ row.currentAmount }}</span></template>
        </el-table-column>
        <el-table-column prop="supporterCount" label="支持人数" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small" round>{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'DRAFT'" type="primary" size="small" @click="$router.push(`/user/projects/${row.id}/edit`)">编辑</el-button>
            <el-button v-if="row.status !== 'DRAFT'" type="info" size="small" @click="$router.push(`/user/projects/${row.id}/edit`)">查看</el-button>
            <el-button v-if="row.status === 'PENDING_AUDIT'" type="warning" size="small" @click="handleWithdraw(row)">撤回</el-button>
            <el-button v-if="row.status === 'REJECTED'" type="warning" size="small" @click="handleCopy(row)">复制</el-button>
            <el-button v-if="row.status === 'DRAFT'" type="danger" size="small" plain @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <div class="pagination-wrap" v-if="total > pageSize">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        v-model:current-page="pageNum"
        @current-change="loadProjects"
      />
    </div>

    <!-- 发布项目弹窗 -->
    <el-dialog v-model="showDialog" title="发布众筹项目" width="640px" destroy-on-close>
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="项目标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入项目标题" maxlength="120" />
        </el-form-item>
        <el-form-item label="项目摘要" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="一句话描述项目" maxlength="255" />
        </el-form-item>
        <el-form-item label="项目分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标金额" prop="targetAmount">
          <el-input-number v-model="form.targetAmount" :min="1" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="截止时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="date" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择众筹截止时间" style="width: 100%" @change="onEndDateChange" />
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
          </div>
        </el-form-item>
        <el-form-item label="项目详情">
          <el-input v-model="form.detail" type="textarea" :rows="4" placeholder="详细描述你的项目" />
        </el-form-item>

        <el-divider>回报档位</el-divider>
        <div v-for="(reward, index) in form.rewards" :key="index" class="reward-form-item">
          <div class="reward-form-header">
            <span>档位 {{ index + 1 }}</span>
            <el-button type="danger" text size="small" @click="removeReward(index)" :disabled="form.rewards.length <= 1">删除</el-button>
          </div>
          <el-row :gutter="12">
            <el-col :span="8">
              <el-input v-model="reward.title" placeholder="回报标题" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="reward.description" placeholder="回报说明" />
            </el-col>
            <el-col :span="8">
              <el-input-number v-model="reward.amount" :min="1" :precision="2" placeholder="金额" size="small" style="width: 100%" />
            </el-col>
          </el-row>
        </div>
        <el-button type="primary" text @click="addReward" style="margin-top: 8px">+ 添加回报档位</el-button>
      </el-form>

      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交审核</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyProjects, createProject, copyProject, withdrawProject, deleteProject } from '../../api/project'
import { listCategories } from '../../api/category'
import { uploadImage } from '../../api/upload'

const projects = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const showDialog = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  title: '',
  summary: '',
  categoryId: null,
  targetAmount: 10000,
  endTime: '',
  coverUrl: '',
  detail: '',
  rewards: [{ title: '', description: '', amount: 199 }]
})

const rules = {
  title: [{ required: true, message: '请输入项目标题', trigger: 'blur' }],
  summary: [{ required: true, message: '请输入项目摘要', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  targetAmount: [{ required: true, message: '请输入目标金额', trigger: 'blur' }],
  endTime: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

onMounted(async () => {
  const { data } = await listCategories()
  categories.value = data.data
  loadProjects()
})

async function loadProjects() {
  loading.value = true
  try {
    const { data } = await getMyProjects({ pageNum: pageNum.value, pageSize: pageSize.value })
    projects.value = data.data.records
    total.value = data.data.total
  } finally {
    loading.value = false
  }
}

function addReward() {
  form.rewards.push({ title: '', description: '', amount: 199 })
}

function removeReward(index) {
  if (form.rewards.length <= 1) {
    ElMessage.warning('至少需要一个回报档位')
    return
  }
  form.rewards.splice(index, 1)
}

const uploadingCover = ref(false)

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
    await createProject({
      title: form.title,
      summary: form.summary,
      categoryId: form.categoryId,
      targetAmount: form.targetAmount,
      endTime: form.endTime,
      coverUrl: form.coverUrl || null,
      detail: form.detail,
      rewards: validRewards
    })
    ElMessage.success('项目已提交审核')
    showDialog.value = false
    loadProjects()
  } catch {
    // http interceptor handles error
  } finally {
    submitting.value = false
  }
}

async function handleCopy(row) {
  try {
    await ElMessageBox.confirm(`将复制「${row.title}」为新项目，确定继续？`, '复制项目')
    await copyProject(row.id)
    ElMessage.success('已复制为新项目，可提交审核')
    loadProjects()
  } catch {}
}

async function handleWithdraw(row) {
  try {
    await ElMessageBox.confirm(`确定撤回「${row.title}」？撤回后将变为草稿状态，可重新编辑后提交。`, '撤回项目')
    await withdrawProject(row.id)
    ElMessage.success('已撤回，项目已变为草稿状态')
    loadProjects()
  } catch {}
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除草稿「${row.title}」？删除后不可恢复。`, '删除项目', { type: 'warning' })
    await deleteProject(row.id)
    ElMessage.success('已删除')
    loadProjects()
  } catch {}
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
    PENDING_AUDIT: 'warning', REJECTED: 'danger', FUNDING: 'success',
    SUCCESS: '', FAILED: 'info'
  }
  return map[status] || 'info'
}

function formatTime(t) {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 19)
}
</script>

<style scoped>
.money {
  color: #f56c6c;
  font-weight: 600;
}
.reward-form-item {
  margin-bottom: 12px;
  padding: 16px;
  background: #f9fafb;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}
.reward-form-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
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
