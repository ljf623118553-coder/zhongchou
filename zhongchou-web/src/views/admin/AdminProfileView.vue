<template>
  <section>
    <div class="page-title">
      <h2>个人中心</h2>
    </div>

    <el-row :gutter="24">
      <el-col :xs="24" :md="10">
        <el-card shadow="never">
          <template #header><span class="card-title">个人信息</span></template>
          <div class="profile-avatar">
            <el-avatar :size="80" class="avatar-lg">
              {{ (userStore.user?.nickname || userStore.user?.username || 'A')[0] }}
            </el-avatar>
          </div>
          <el-descriptions :column="1" style="margin-top: 20px">
            <el-descriptions-item label="用户名">{{ userStore.user?.username }}</el-descriptions-item>
            <el-descriptions-item label="昵称">{{ userStore.user?.nickname || '-' }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag type="danger" round>管理员</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="14">
        <el-card shadow="never">
          <template #header><span class="card-title">修改密码</span></template>
          <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="90px" style="max-width: 400px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changingPwd" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '../../api/auth'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const changingPwd = ref(false)
const pwdFormRef = ref(null)

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function handleChangePassword() {
  await pwdFormRef.value.validate()
  changingPwd.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } catch {
    // handled by interceptor
  } finally {
    changingPwd.value = false
  }
}
</script>

<style scoped>
.card-title {
  font-weight: 600;
  font-size: 15px;
}
.profile-avatar {
  display: flex;
  justify-content: center;
}
.avatar-lg {
  background: linear-gradient(135deg, #409eff, #764abc);
  color: #fff;
  font-size: 32px;
  font-weight: 700;
}
</style>
