<template>
  <div class="p-6 h-full overflow-y-auto">
    <!-- 余额概览卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <div class="rounded-2xl p-6 text-white bg-gradient-to-r from-blue-600 to-indigo-600 shadow-lg">
        <p class="text-blue-100 text-sm mb-2">当前余额</p>
        <p class="text-4xl font-extrabold">¥{{ fenToYuan(info.balance) }}</p>
      </div>
      <div class="rounded-2xl p-6 bg-white border border-slate-100 shadow-sm">
        <p class="text-slate-400 text-sm mb-2">累计充值</p>
        <p class="text-2xl font-bold text-slate-800">¥{{ fenToYuan(info.totalRecharge) }}</p>
      </div>
      <div class="rounded-2xl p-6 bg-white border border-slate-100 shadow-sm">
        <p class="text-slate-400 text-sm mb-2">累计消费</p>
        <p class="text-2xl font-bold text-slate-800">¥{{ fenToYuan(info.totalSpend) }}</p>
      </div>
    </div>

    <!-- 余额明细 -->
    <div class="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
      <div class="px-6 py-4 border-b border-slate-100">
        <h3 class="font-bold text-slate-800">余额明细</h3>
      </div>
      <a-table
        :columns="columns"
        :data-source="detailList"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'amount'">
            <span :class="record.amount >= 0 ? 'text-emerald-600' : 'text-red-500'">
              {{ record.amount >= 0 ? '+' : '' }}{{ fenToYuan(Math.abs(record.amount)) }}
            </span>
          </template>
          <template v-else-if="column.key === 'balanceAfter'">
            ¥{{ fenToYuan(record.balanceAfter) }}
          </template>
          <template v-else-if="column.key === 'typeText'">
            <a-tag :color="typeColor(record.type)">{{ record.typeText }}</a-tag>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getBalanceInfo, getBalanceHistory } from '@/api/balance'

const info = ref({ balance: 0, totalRecharge: 0, totalSpend: 0 })
const detailList = ref([])
const loading = ref(false)
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

const columns = [
  { title: '类型', key: 'typeText', width: 120 },
  { title: '变动金额', key: 'amount', width: 140 },
  { title: '变动后余额', key: 'balanceAfter', width: 140 },
  { title: '说明', key: 'comment' },
  { title: '时间', key: 'createTime', width: 180 }
]

function fenToYuan(fen) {
  if (fen == null) return '0.00'
  return (fen / 100).toFixed(2)
}

function typeColor(type) {
  switch (type) {
    case 1: return 'green'
    case 2: return 'red'
    case 3: return 'blue'
    case 4: return 'orange'
    default: return 'default'
  }
}

function formatTime(t) {
  if (!t) return ''
  return String(t).replace('T', ' ').substring(0, 19)
}

async function loadInfo() {
  try {
    const response = await getBalanceInfo()
    if (response.code === 200) {
      info.value = response.data || { balance: 0, totalRecharge: 0, totalSpend: 0 }
    }
  } catch (e) {
    // 静默
  }
}

async function loadHistory() {
  loading.value = true
  try {
    const response = await getBalanceHistory({ page: pagination.current, size: pagination.pageSize })
    if (response.code === 200) {
      const data = response.data || {}
      detailList.value = (data.records || data.list || []).map(r => ({
        ...r,
        createTime: formatTime(r.createTime)
      }))
      pagination.total = data.total || 0
    }
  } catch (e) {
    // 静默
  } finally {
    loading.value = false
  }
}

function handleTableChange(pag) {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadHistory()
}

onMounted(() => {
  loadInfo()
  loadHistory()
})
</script>

<style scoped>
:deep(.ant-table) {
  font-size: 14px;
}
</style>
