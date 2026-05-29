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
              {{ (userStore.user?.nickname || userStore.user?.username || 'U')[0] }}
            </el-avatar>
          </div>
          <el-form :model="profileForm" label-width="70px" style="margin-top: 20px">
            <el-form-item label="用户名">
              <el-input :model-value="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="handleSaveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateProfile, changePassword } from '../../api/auth'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const savingProfile = ref(false)
const changingPwd = ref(false)
const pwdFormRef = ref(null)

const profileForm = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: ''
})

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

onMounted(async () => {
  const { data } = await getUserInfo()
  const user = data.data
  profileForm.username = user.username
  profileForm.nickname = user.nickname || ''
  profileForm.phone = user.phone || ''
  profileForm.email = user.email || ''
})

async function handleSaveProfile() {
  savingProfile.value = true
  try {
    await updateProfile({
      nickname: profileForm.nickname,
      phone: profileForm.phone || null,
      email: profileForm.email || null
    })
    // 刷新 store 中的用户信息
    const { data } = await getUserInfo()
    userStore.setUser(data.data)
    ElMessage.success('保存成功')
  } catch {
    // handled by interceptor
  } finally {
    savingProfile.value = false
  }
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
