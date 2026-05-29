<template>
  <section>
    <div class="page-title">
      <h2>数据概览</h2>
    </div>
    <el-row :gutter="20">
      <el-col :xs="12" :sm="6" v-for="item in cards" :key="item.label">
        <el-card
          class="stat-card"
          shadow="hover"
          :style="{ borderTop: `3px solid ${item.color}`, cursor: 'pointer' }"
          @click="handleCardClick(item)"
        >
          <div class="stat-icon" :style="{ background: item.bgColor, color: item.color }">
            <el-icon :size="24"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-label">{{ item.label }}</div>
          <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>
  </section>
</template>

<script setup>
import { onMounted, ref, markRaw } from 'vue'
import { useRouter } from 'vue-router'
import { User, Folder, Document, ShoppingCart } from '@element-plus/icons-vue'
import { getOverview } from '../../api/admin'

const router = useRouter()

const cards = ref([
  { label: '用户数', value: 0, key: 'userCount', icon: markRaw(User), color: '#409eff', bgColor: '#ecf5ff', route: '/admin/users' },
  { label: '项目数', value: 0, key: 'projectCount', icon: markRaw(Folder), color: '#67c23a', bgColor: '#f0f9eb', route: '/admin/projects' },
  { label: '待审核', value: 0, key: 'pendingAuditCount', icon: markRaw(Document), color: '#e6a23c', bgColor: '#fdf6ec', route: '/admin/projects', query: { status: 'PENDING_AUDIT' } },
  { label: '订单数', value: 0, key: 'orderCount', icon: markRaw(ShoppingCart), color: '#909399', bgColor: '#f4f4f5', route: '/admin/orders' }
])

onMounted(async () => {
  const { data } = await getOverview()
  cards.value.forEach(card => {
    card.value = data.data[card.key] || 0
  })
})

function handleCardClick(item) {
  router.push({ path: item.route, query: item.query || {} })
}
</script>

<style scoped>
.stat-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
}
.stat-card:hover {
  transform: translateY(-4px);
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}
.stat-label {
  color: #909399;
  font-size: 14px;
  margin-bottom: 4px;
}
.stat-value {
  font-size: 32px;
  font-weight: 700;
}
</style>
