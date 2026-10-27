<template>
  <div class="flex-1 w-full flex flex-col bg-white rounded-3xl shadow-sm border border-slate-100 p-6 h-full overflow-hidden">
    <!-- 页面标题 -->
    <div class="border-b border-gray-200 pb-4 mb-6 flex-shrink-0">
      <h2 class="text-2xl font-bold text-gray-900">我的订单</h2>
      <p class="mt-1 text-sm text-gray-500">查看和管理您的商城订单信息</p>
    </div>

    <!-- 筛选 -->
    <div class="flex items-center gap-3 mb-6 flex-shrink-0">
      <div class="relative w-full sm:w-48">
        <select
          v-model="filterForm.status"
          @change="handleFilter"
          class="w-full appearance-none bg-white border border-gray-300 text-gray-700 py-2 px-3 pr-8 rounded-lg leading-tight focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-shadow cursor-pointer"
        >
          <option value="">全部状态</option>
          <option :value="0">待发货</option>
          <option :value="1">已发货</option>
          <option :value="2">已完成</option>
          <option :value="3">已取消</option>
        </select>
        <div class="pointer-events-none absolute inset-y-0 right-0 flex items-center px-2 text-gray-500">
          <svg class="fill-current h-4 w-4" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20">
            <path d="M9.293 12.95l.707.707L15.657 8l-1.414-1.414L10 10.828 5.757 6.586 4.343 8z"/>
          </svg>
        </div>
      </div>

      <button
        @click="handleReset"
        class="px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg transition-colors text-sm font-medium active:bg-gray-300"
      >
        重置
      </button>
    </div>

    <!-- 订单列表 -->
    <div class="flex-1 overflow-y-auto min-h-0">
      <div v-if="loading" class="flex justify-center py-20">
        <svg class="animate-spin h-8 w-8 text-blue-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
          <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
          <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
        </svg>
      </div>

      <div v-else-if="orderList.length === 0" class="text-center py-20 bg-gray-50 rounded-xl border border-dashed border-gray-300">
        <div class="inline-flex items-center justify-center w-16 h-16 rounded-full bg-gray-100 mb-4">
          <svg class="w-8 h-8 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-3 7h3m-3 4h3m-6-4h.01M9 16h.01"></path>
          </svg>
        </div>
        <p class="text-gray-500">暂无订单数据</p>
      </div>

      <div v-else class="space-y-4">
        <div
          v-for="order in orderList"
          :key="order.orderNumber"
          class="bg-white border border-gray-200 rounded-xl overflow-hidden p-5"
        >
          <div class="flex flex-wrap justify-between items-center mb-4 pb-4 border-b border-gray-100">
            <div class="flex items-center gap-4 text-sm">
              <span class="font-medium text-gray-900">订单号：{{ order.orderNumber }}</span>
              <span class="text-gray-500">{{ formatDateTime(order.createTime) }}</span>
            </div>
            <div :class="['px-3 py-1 rounded-full text-xs font-medium', getMallStatusClass(order.status)]">
              {{ order.statusText }}
            </div>
          </div>

          <div class="flex flex-col md:flex-row gap-6">
            <div class="flex gap-4 flex-1">
              <img :src="order.itemImage" :alt="order.itemName" class="w-20 h-20 object-cover rounded-lg bg-gray-100 border border-gray-200" />
              <div>
                <div class="font-medium text-gray-900 text-lg">{{ order.itemName }}</div>
                <div class="text-gray-500 mt-1">数量：{{ order.quantity }}</div>
              </div>
            </div>

            <div class="flex-1 space-y-1 text-sm text-gray-600 bg-gray-50 p-3 rounded-lg">
              <div class="flex gap-2"><span class="font-medium min-w-[60px]">收货人:</span> {{ order.recipientName }}</div>
              <div class="flex gap-2"><span class="font-medium min-w-[60px]">电话:</span> {{ order.recipientPhone }}</div>
              <div class="flex gap-2"><span class="font-medium min-w-[60px]">地址:</span> {{ order.recipientAddress }}</div>
            </div>

            <div class="flex flex-col justify-center items-end min-w-[100px]">
              <span class="text-sm text-gray-500">总金额</span>
              <span class="text-xl font-bold text-yellow-600">¥{{ (order.totalPoints / 100).toFixed(2) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="total > 0" class="flex justify-center items-center gap-2 pt-6">
      <button
        @click="handleCurrentChange(currentPage - 1)"
        :disabled="currentPage === 1"
        class="px-3 py-1 rounded border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
      >
        上一页
      </button>
      <span class="text-sm text-gray-600">第 {{ currentPage }} 页</span>
      <button
        @click="handleCurrentChange(currentPage + 1)"
        :disabled="orderList.length < pageSize"
        class="px-3 py-1 rounded border border-gray-300 text-gray-600 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
      >
        下一页
      </button>
    </div>

    <!-- Toast Notification -->
    <Transition
      enter-active-class="transition ease-out duration-300"
      enter-from-class="transform opacity-0 translate-y-2"
      enter-to-class="transform opacity-100 translate-y-0"
      leave-active-class="transition ease-in duration-200"
      leave-from-class="transform opacity-100 translate-y-0"
      leave-to-class="transform opacity-0 translate-y-2"
    >
      <div v-if="toast.show" :class="['fixed bottom-8 left-1/2 transform -translate-x-1/2 z-[100] px-6 py-3 rounded-full shadow-xl flex items-center gap-3', toast.type === 'success' ? 'bg-green-600 text-white' : 'bg-red-600 text-white']">
        <svg v-if="toast.type === 'success'" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
        </svg>
        <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
        </svg>
        <span class="font-medium">{{ toast.message }}</span>
      </div>
    </Transition>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { getMallOrders } from '@/api/panic'

export default {
  name: 'UserOrder',
  setup() {
    const loading = ref(false)
    const orderList = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const toast = reactive({ show: false, message: '', type: 'success' })

    const filterForm = reactive({
      status: '',
    })

    const showToast = (message, type = 'success') => {
      toast.show = true
      toast.message = message
      toast.type = type
      setTimeout(() => {
        toast.show = false
      }, 3000)
    }

    const fetchOrderList = async () => {
      try {
        loading.value = true
        const params = {
          page: currentPage.value,
          size: pageSize.value,
          status: filterForm.status !== '' ? filterForm.status : undefined,
        }
        const response = await getMallOrders(params)
        const pageData = response.data || {}
        orderList.value = pageData.records || []
        total.value = pageData.total || 0
      } catch (error) {
        showToast('获取商城订单失败', 'error')
      } finally {
        loading.value = false
      }
    }

    const handleFilter = () => {
      currentPage.value = 1
      fetchOrderList()
    }

    const handleReset = () => {
      filterForm.status = ''
      currentPage.value = 1
      fetchOrderList()
    }

    const handleCurrentChange = (page) => {
      currentPage.value = page
      fetchOrderList()
    }

    const formatDateTime = (dateTimeStr) => {
      if (!dateTimeStr) return ''
      const date = new Date(dateTimeStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
      })
    }

    const getMallStatusClass = (status) => {
      const statusMap = {
        0: 'bg-blue-50 text-blue-600',
        1: 'bg-indigo-50 text-indigo-600',
        2: 'bg-green-50 text-green-600',
        3: 'bg-gray-100 text-gray-500',
      }
      return statusMap[status] || 'bg-gray-100 text-gray-500'
    }

    onMounted(() => {
      fetchOrderList()
    })

    return {
      loading,
      orderList,
      total,
      currentPage,
      pageSize,
      filterForm,
      toast,
      handleFilter,
      handleReset,
      handleCurrentChange,
      formatDateTime,
      getMallStatusClass,
    }
  },
}
</script>
