<template>
  <div class="login-page">
    <el-card class="login-panel" shadow="always">
      <div class="login-header">
        <div class="login-logo">&#9733;</div>
        <h1>产品众筹平台</h1>
        <p>{{ isRegister ? '创建新账号' : '请选择登录角色进入对应工作台' }}</p>
      </div>

      <el-tabs v-model="activeTab" @tab-change="onTabChange" class="login-tabs">
        <el-tab-pane label="登录" name="login" />
        <el-tab-pane label="注册" name="register" />
      </el-tabs>

      <!-- 登录表单 -->
      <el-form v-if="!isRegister" :model="loginForm" label-position="top" @submit.prevent="handleLogin">
        <el-form-item label="登录角色">
          <el-segmented v-model="loginForm.role" :options="roleOptions" style="width: 100%" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" placeholder="请输入密码" type="password" show-password size="large" prefix-icon="Lock" />
        </el-form-item>
        <el-button type="primary" size="large" class="full-button" :loading="loading" @click="handleLogin">登 录</el-button>
      </el-form>

      <!-- 注册表单 -->
      <el-form v-else :model="regForm" label-position="top" :rules="regRules" ref="regFormRef" @submit.prevent="handleRegister">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="regForm.username" placeholder="请输入用户名" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="regForm.password" placeholder="请输入密码" type="password" show-password size="large" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="regForm.nickname" placeholder="请输入昵称" size="large" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="regForm.phone" placeholder="可选" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" class="full-button" :loading="loading" @click="handleRegister">注 册</el-button>
      </el-form>

      <!-- 游客入口 -->
      <div class="guest-entry">
        <el-divider>
          <span class="divider-text">或者</span>
        </el-divider>
        <el-button size="large" class="guest-button" @click="$router.push('/user/home')">
          <el-icon><View /></el-icon>
          <span>游客浏览</span>
        </el-button>
        <p class="guest-hint">无需登录，浏览众筹项目</p>
      </div>

      <div class="login-footer">
        <span>演示账号：user / admin，密码均为 123456</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View } from '@element-plus/icons-vue'
import { login, register } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const activeTab = ref('login')
const isRegister = ref(false)
const regFormRef = ref(null)

const roleOptions = [
  { label: '普通用户', value: 'USER' },
  { label: '管理员', value: 'ADMIN' }
]

const loginForm = reactive({
  role: 'USER',
  username: 'user',
  password: '123456'
})

watch(() => loginForm.role, (role) => {
  loginForm.username = role === 'ADMIN' ? 'admin' : 'user'
  loginForm.password = '123456'
})

const regForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: ''
})

const regRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
}

function onTabChange(name) {
  isRegister.value = name === 'register'
}

async function handleLogin() {
  loading.value = true
  try {
    const { data } = await login(loginForm)
    userStore.setLogin(data.data)
    ElMessage.success('登录成功')
    router.push(loginForm.role === 'ADMIN' ? '/admin/dashboard' : '/user/home')
  } catch {
    // http interceptor handles error
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  await regFormRef.value.validate()
  loading.value = true
  try {
    await register(regForm)
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    isRegister.value = false
    loginForm.username = regForm.username
    loginForm.password = regForm.password
    loginForm.role = 'USER'
  } catch {
    // http interceptor handles error
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-header {
  text-align: center;
  margin-bottom: 8px;
}
.login-logo {
  font-size: 48px;
  margin-bottom: 8px;
  background: linear-gradient(135deg, #409eff, #764abc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.login-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}
.login-tabs :deep(.el-tabs__item) {
  font-size: 15px;
}
.guest-entry {
  margin-top: 16px;
  text-align: center;
}
.divider-text {
  font-size: 12px;
  color: #c0c4cc;
  padding: 0 12px;
}
.guest-button {
  width: 100%;
  height: 44px;
  font-size: 15px;
  border: 2px dashed #dcdfe6;
  color: #606266;
  background: #fafafa;
}
.guest-button:hover {
  border-color: #409eff;
  color: #409eff;
  background: #ecf5ff;
}
.guest-hint {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 8px;
}
.login-footer {
  text-align: center;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
.login-footer span {
  font-size: 12px;
  color: #c0c4cc;
}
</style>
