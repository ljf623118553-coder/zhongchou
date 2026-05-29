<template>
  <el-container class="app-shell">
    <el-header class="topbar">
      <div class="brand">
        <span class="brand-icon">&#9733;</span>
        产品众筹平台
      </div>
      <el-menu mode="horizontal" router :default-active="$route.path" class="top-menu">
        <el-menu-item index="/user/home">首页</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/user/projects">我的项目</el-menu-item>
        <el-menu-item v-if="isLoggedIn" index="/user/orders">我的订单</el-menu-item>
      </el-menu>
      <div class="user-area">
        <template v-if="isLoggedIn">
          <div class="user-info" @click="$router.push('/user/profile')">
            <el-avatar :size="32" class="user-avatar">
              {{ (userStore.user?.nickname || userStore.user?.username || 'U')[0] }}
            </el-avatar>
            <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          </div>
          <el-button text type="info" @click="handleLogout">退出登录</el-button>
        </template>
        <template v-else>
          <el-button type="primary" @click="$router.push('/login')">登录</el-button>
          <el-button @click="$router.push('/login')">注册</el-button>
        </template>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { logout } from '../api/auth'

const router = useRouter()
const userStore = useUserStore()

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

async function handleLogout() {
  try { await logout() } catch {}
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.user-area {
  display: flex;
  align-items: center;
  gap: 10px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-info:hover {
  background: #f5f7fa;
}
.user-avatar {
  background: linear-gradient(135deg, #409eff, #764abc);
  color: #fff;
  font-weight: 600;
  font-size: 14px;
}
.username {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}
.brand-icon {
  margin-right: 4px;
}
</style>
