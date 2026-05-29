<template>
  <section>
    <div class="page-title">
      <h2>用户管理</h2>
      <el-input v-model="keyword" placeholder="搜索用户名/昵称/手机号" clearable style="width: 280px" @keyup.enter="loadUsers" prefix-icon="Search" />
    </div>

    <el-card shadow="never" style="border-radius: 12px">
      <el-table :data="users" v-loading="loading" empty-text="暂无用户" style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="130">
          <template #default="{ row }">{{ row.phone || '-' }}</template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="160">
          <template #default="{ row }">{{ row.email || '-' }}</template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : ''" size="small" round>{{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small" round>{{ row.status === 'ACTIVE' ? '正常' : '已禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button type="warning" size="small" plain @click="handleResetPassword(row)">重置密码</el-button>
            <el-button
              :type="row.status === 'ACTIVE' ? 'danger' : 'success'"
              size="small"
              plain
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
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
        @current-change="loadUsers"
      />
    </div>

    <!-- 编辑用户弹窗 -->
    <el-dialog v-model="editVisible" title="编辑用户信息" width="500px" destroy-on-close>
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input :model-value="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width: 100%">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" style="width: 100%">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="已禁用" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUsers, updateUserInfo, updateUserStatus, resetUserPassword } from '../../api/admin'

const users = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const keyword = ref('')

const editVisible = ref(false)
const saving = ref(false)
const editingUserId = ref(null)
const editForm = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  role: 'USER',
  status: 'ACTIVE'
})

onMounted(() => loadUsers())

async function loadUsers() {
  loading.value = true
  try {
    const { data } = await getUsers({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined
    })
    users.value = data.data.records
    total.value = data.data.total
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  editingUserId.value = row.id
  editForm.username = row.username
  editForm.nickname = row.nickname || ''
  editForm.phone = row.phone || ''
  editForm.email = row.email || ''
  editForm.role = row.role
  editForm.status = row.status
  editVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    await updateUserInfo(editingUserId.value, {
      nickname: editForm.nickname,
      phone: editForm.phone || null,
      email: editForm.email || null,
      role: editForm.role,
      status: editForm.status
    })
    ElMessage.success('保存成功')
    editVisible.value = false
    loadUsers()
  } catch {
    // handled by interceptor
  } finally {
    saving.value = false
  }
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  const action = newStatus === 'DISABLED' ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定${action}用户「${row.nickname || row.username}」？`, `${action}用户`)
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`已${action}`)
    loadUsers()
  } catch {}
}

async function handleResetPassword(row) {
  try {
    await ElMessageBox.confirm(
      `确定将用户「${row.nickname || row.username}」的密码重置为 123456 ？`,
      '重置密码',
      { type: 'warning' }
    )
    await resetUserPassword(row.id)
    ElMessage.success('密码已重置为 123456')
  } catch {}
}

function formatTime(t) {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 19)
}
</script>
