<template>
  <section>
    <div class="page-title">
      <h2>项目管理</h2>
      <div class="filter-area">
        <el-input v-model="keyword" placeholder="搜索项目" clearable style="width: 220px" @keyup.enter="loadProjects" prefix-icon="Search" />
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 140px" @change="loadProjects">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="待审核" value="PENDING_AUDIT" />
          <el-option label="已驳回" value="REJECTED" />
          <el-option label="众筹中" value="FUNDING" />
          <el-option label="众筹成功" value="SUCCESS" />
          <el-option label="众筹失败" value="FAILED" />
        </el-select>
      </div>
    </div>

    <el-card shadow="never" style="border-radius: 12px">
      <el-table :data="projects" v-loading="loading" empty-text="暂无项目" style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" align="center" />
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
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="$router.push(`/admin/projects/${row.id}`)">查看/编辑</el-button>
            <el-button v-if="row.status === 'PENDING_AUDIT'" type="success" size="small" @click="handleAudit(row, 'APPROVED')">通过</el-button>
            <el-button v-if="row.status === 'PENDING_AUDIT'" type="danger" size="small" plain @click="handleAudit(row, 'REJECTED')">驳回</el-button>
            <el-button type="danger" size="small" plain @click="handleDelete(row)">删除</el-button>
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
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getAllProjects, auditProject, deleteProject } from '../../api/admin'

const route = useRoute()
const projects = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref('')

onMounted(() => {
  if (route.query.status) {
    statusFilter.value = route.query.status
  }
  loadProjects()
})

async function loadProjects() {
  loading.value = true
  try {
    const { data } = await getAllProjects({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: statusFilter.value || undefined,
      keyword: keyword.value || undefined
    })
    projects.value = data.data.records
    total.value = data.data.total
  } finally {
    loading.value = false
  }
}

async function handleAudit(row, result) {
  let reason = ''
  if (result === 'REJECTED') {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回项目', {
      inputType: 'textarea',
      inputValidator: (val) => val.trim() ? true : '请输入驳回原因'
    })
    reason = value
  } else {
    try {
      await ElMessageBox.confirm(`确认通过项目「${row.title}」？`, '审核通过')
    } catch {
      return
    }
  }

  await auditProject(row.id, { result, reason })
  ElMessage.success(result === 'APPROVED' ? '已通过' : '已驳回')
  loadProjects()
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除项目「${row.title}」？删除后不可恢复。`, '删除项目', { type: 'warning' })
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
.money {
  color: #f56c6c;
  font-weight: 600;
}
</style>
