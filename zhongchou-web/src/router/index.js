import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import UserLayout from '../layouts/UserLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import HomeView from '../views/user/HomeView.vue'
import ProjectDetailView from '../views/user/ProjectDetailView.vue'
import MyOrdersView from '../views/user/MyOrdersView.vue'
import MyProjectsView from '../views/user/MyProjectsView.vue'
import UserProjectEditView from '../views/user/UserProjectEditView.vue'
import UserProfileView from '../views/user/UserProfileView.vue'
import AdminDashboardView from '../views/admin/AdminDashboardView.vue'
import AdminUsersView from '../views/admin/AdminUsersView.vue'
import AdminProjectsView from '../views/admin/AdminProjectsView.vue'
import AdminProjectDetailView from '../views/admin/AdminProjectDetailView.vue'
import AdminOrdersView from '../views/admin/AdminOrdersView.vue'
import AdminProfileView from '../views/admin/AdminProfileView.vue'

// 游客可以访问的页面（无需登录）
const guestRoutes = ['/user/home']

function isGuestAllowed(path) {
  // 首页
  if (guestRoutes.includes(path)) return true
  // 项目详情页 /user/projects/:id（排除 /user/projects/:id/edit）
  if (/^\/user\/projects\/\d+$/.test(path)) return true
  return false
}

const routes = [
  { path: '/', redirect: '/user/home' },
  { path: '/login', component: LoginView },
  {
    path: '/user',
    component: UserLayout,
    redirect: '/user/home',
    children: [
      { path: 'home', component: HomeView },
      { path: 'projects/:id', component: ProjectDetailView },
      { path: 'projects/:id/edit', component: UserProjectEditView },
      { path: 'orders', component: MyOrdersView },
      { path: 'projects', component: MyProjectsView },
      { path: 'profile', component: UserProfileView }
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', component: AdminDashboardView },
      { path: 'users', component: AdminUsersView },
      { path: 'projects', component: AdminProjectsView },
      { path: 'projects/:id', component: AdminProjectDetailView },
      { path: 'orders', component: AdminOrdersView },
      { path: 'profile', component: AdminProfileView }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 游客可访问的页面
  if (isGuestAllowed(to.path)) {
    next()
    return
  }
  
  // 其他页面需要登录
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
