<template>
  <section>
    <div class="page-title">
      <h2>订单管理</h2>
      <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 140px" @change="loadOrders">
        <el-option label="待支付" value="PENDING_PAYMENT" />
        <el-option label="已支付" value="PAID" />
        <el-option label="已取消" value="CANCELLED" />
      </el-select>
    </div>

    <el-card shadow="never" style="border-radius: 12px">
      <el-table :data="orders" v-loading="loading" empty-text="暂无订单" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="200" show-overflow-tooltip />
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="projectId" label="项目ID" width="80" align="center" />
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="{ row }"><span class="money">¥{{ row.amount }}</span></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small" round>{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="paidAt" label="支付时间" width="170">
          <template #default="{ row }">{{ formatTime(row.paidAt) }}</template>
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
        @current-change="loadOrders"
      />
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAllOrders } from '../../api/admin'

const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const statusFilter = ref('')

onMounted(() => loadOrders())

async function loadOrders() {
  loading.value = true
  try {
    const { data } = await getAllOrders({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: statusFilter.value || undefined
    })
    orders.value = data.data.records
    total.value = data.data.total
  } finally {
    loading.value = false
  }
}

function statusLabel(status) {
  const map = {
    PENDING_PAYMENT: '待支付', PAID: '已支付', CANCELLED: '已取消',
    WAITING_SHIPMENT: '待发货', SHIPPED: '已发货', COMPLETED: '已完成'
  }
  return map[status] || status
}

function statusTag(status) {
  const map = {
    PENDING_PAYMENT: 'warning', PAID: 'success', CANCELLED: 'info'
  }
  return map[status] || ''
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
