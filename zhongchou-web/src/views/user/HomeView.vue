<template>
  <section>
    <div class="page-title">
      <h2>正在众筹</h2>
      <div class="header-actions">
        <el-button v-if="isLoggedIn" type="primary" @click="$router.push('/user/projects')">我的项目</el-button>
      </div>
    </div>

    <div class="filter-bar">
      <el-input v-model="keyword" placeholder="搜索项目" clearable style="width: 260px" @keyup.enter="loadProjects" prefix-icon="Search" />
      <el-select v-model="categoryId" placeholder="全部分类" clearable style="width: 160px" @change="loadProjects">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </div>

    <el-row :gutter="20">
      <el-col v-for="project in projects" :key="project.id" :xs="24" :sm="12" :lg="8">
        <el-card class="project-card" shadow="hover" @click="$router.push(`/user/projects/${project.id}`)">
          <div class="project-cover">
            <img v-if="project.coverUrl" :src="project.coverUrl" class="project-cover-img" @error="$event.target.style.display='none'" />
            <span class="cover-badge">{{ project.categoryId ? getCategoryName(project.categoryId) : '未分类' }}</span>
          </div>
          <h3>{{ project.title }}</h3>
          <p>{{ project.summary }}</p>
          <el-progress :percentage="getProgress(project)" :stroke-width="8" :show-text="false" />
          <div class="project-meta">
            <span><strong style="color: #f56c6c">¥{{ project.currentAmount }}</strong> 已筹</span>
            <span>{{ project.supporterCount }} 人支持</span>
            <span class="progress-text">{{ getProgress(project) }}%</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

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

    <el-empty v-if="projects.length === 0 && !loading" description="暂无众筹项目" />

    <!-- 游客提示条 -->
    <el-alert
      v-if="!isLoggedIn"
      title="登录后可参与众筹和支持项目"
      type="info"
      show-icon
      :closable="false"
      style="margin-top: 20px"
    >
      <template #default>
        <span>浏览项目无需登录，参与众筹请先 <el-link type="primary" @click="$router.push('/login')">登录</el-link></span>
      </template>
    </el-alert>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { listProjects } from '../../api/project'
import { listCategories } from '../../api/category'

const projects = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(9)
const keyword = ref('')
const categoryId = ref(null)
const loading = ref(false)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))

onMounted(async () => {
  const { data } = await listCategories()
  categories.value = data.data
  loadProjects()
})

async function loadProjects() {
  loading.value = true
  try {
    const { data } = await listProjects({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      categoryId: categoryId.value || undefined,
      keyword: keyword.value || undefined
    })
    projects.value = data.data.records
    total.value = data.data.total
  } finally {
    loading.value = false
  }
}

function getProgress(project) {
  if (!project.targetAmount) return 0
  return Math.min(100, Math.round((project.currentAmount / project.targetAmount) * 100))
}

function getCategoryName(id) {
  const c = categories.value.find(item => item.id === id)
  return c ? c.name : '未分类'
}
</script>

<style scoped>
.page-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-title h2 {
  margin: 0;
}
.header-actions {
  display: flex;
  gap: 8px;
}
.project-cover {
  position: relative;
  height: 160px;
  margin: -20px -20px 16px -20px;
  background: linear-gradient(135deg, #e8f3ff 0%, #f0e8ff 100%);
  overflow: hidden;
}
.project-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.cover-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: #409eff;
}
.progress-text {
  margin-left: auto;
  color: #409eff;
  font-weight: 600;
}
</style>
