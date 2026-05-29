<template>
  <section>
    <div class="page-title">
      <h2>我的订单</h2>
    </div>

    <el-card shadow="never" style="border-radius: 12px">
      <el-table :data="orders" v-loading="loading" empty-text="暂无订单" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="200" show-overflow-tooltip />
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
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING_PAYMENT'" type="primary" size="small" @click="handlePay(row)">去支付</el-button>
            <el-button v-if="row.status === 'PENDING_PAYMENT'" type="danger" size="small" plain @click="handleCancel(row)">取消</el-button>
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
        @current-change="loadOrders"
      />
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getMyOrders, cancelOrder } from '../../api/order'
import { mockPayConfirm } from '../../api/payment'

const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

onMounted(() => loadOrders())

async function loadOrders() {
  loading.value = true
  try {
    const { data } = await getMyOrders({ pageNum: pageNum.value, pageSize: pageSize.value })
    orders.value = data.data.records
    total.value = data.data.total
  } finally {
    loading.value = false
  }
}

async function handlePay(row) {
  try {
    await ElMessageBox.confirm(`确认支付 ¥${row.amount}？`, '模拟支付')
    await mockPayConfirm(row.id)
    ElMessage.success('支付成功')
    loadOrders()
  } catch {}
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定取消该订单？', '提示')
    await cancelOrder(row.id)
    ElMessage.success('已取消')
    loadOrders()
  } catch {}
}

function statusLabel(status) {
  const map = {
    PENDING_PAYMENT: '待支付',
    PAID: '已支付',
    CANCELLED: '已取消',
    WAITING_SHIPMENT: '待发货',
    SHIPPED: '已发货',
    COMPLETED: '已完成',
    REFUNDED: '已退款'
  }
  return map[status] || status
}

function statusTag(status) {
  const map = {
    PENDING_PAYMENT: 'warning',
    PAID: 'success',
    CANCELLED: 'info'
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
