<template>
  <el-container class="admin-shell">
    <el-aside width="220px" class="admin-aside">
      <div class="admin-brand">
        <span class="brand-icon">&#9881;</span>
        众筹后台
      </div>
      <el-menu router :default-active="$route.path" background-color="transparent" text-color="rgba(255,255,255,0.65)" active-text-color="#ffffff">
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/projects">
          <el-icon><Folder /></el-icon>
          <span>项目管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <span class="header-title">后台管理端</span>
        <div class="admin-user-area">
          <div class="admin-user-info" @click="$router.push('/admin/profile')">
            <el-avatar :size="32" class="admin-avatar">
              {{ (userStore.user?.nickname || userStore.user?.username || 'A')[0] }}
            </el-avatar>
            <span class="admin-username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          </div>
          <el-button text type="info" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { logout } from '../api/auth'
import { DataBoard, UserFilled, Folder, List } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

async function handleLogout() {
  try { await logout() } catch {}
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
  border-bottom: none;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  padding: 0 24px;
  height: 60px;
}
.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.admin-user-area {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #606266;
}
.admin-user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}
.admin-user-info:hover {
  background: #f5f7fa;
}
.admin-avatar {
  background: linear-gradient(135deg, #409eff, #764abc);
  color: #fff;
  font-weight: 600;
  font-size: 14px;
}
.admin-username {
  font-weight: 500;
}
.brand-icon {
  margin-right: 6px;
}
</style>
