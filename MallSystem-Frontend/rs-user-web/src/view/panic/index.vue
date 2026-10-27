<template>
  <div class="panic-page">
    <!-- 顶部 Banner -->
    <div class="panic-banner">
      <div class="max-w-7xl mx-auto px-4 py-12 text-center">
        <h1 class="text-4xl font-extrabold text-white mb-3">限时抢购</h1>
        <p class="text-white/80 text-lg">超值好物，先到先得，抢完即止</p>
      </div>
    </div>

    <!-- 抢购商品列表 -->
    <div class="max-w-7xl mx-auto px-4 py-10">
      <div v-if="loading" class="text-center text-slate-400 py-20">加载中...</div>

      <div v-else-if="panicList.length === 0" class="text-center text-slate-400 py-20">
        暂无抢购商品
      </div>

      <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <div
          v-for="item in panicList"
          :key="item.id"
          class="bg-white rounded-2xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 border border-slate-100"
        >
          <!-- 商品图 -->
          <div class="relative h-48 bg-slate-100 flex items-center justify-center overflow-hidden">
            <img
              v-if="item.image"
              :src="item.image"
              :alt="item.name"
              class="w-full h-full object-cover"
            />
            <i v-else class="ri-shopping-bag-3-line text-6xl text-slate-300"></i>
            <div v-if="!canBuy(item)" class="absolute top-3 right-3 bg-slate-900/70 text-white text-xs px-2 py-1 rounded-full">
              即将开始
            </div>
            <div v-else-if="item.stock <= 0" class="absolute top-3 right-3 bg-red-500 text-white text-xs px-2 py-1 rounded-full">
              已抢光
            </div>
          </div>

          <!-- 商品信息 -->
          <div class="p-5">
            <h3 class="font-bold text-slate-800 text-lg mb-1 line-clamp-1">{{ item.name }}</h3>
            <p class="text-xs text-slate-400 mb-3">{{ item.category || '抢购商品' }} · 已抢 {{ item.sold || 0 }} 件</p>

            <div class="flex items-end justify-between mb-3">
              <div>
                <span class="text-2xl font-extrabold text-red-500">¥{{ fenToYuan(item.price) }}</span>
                <span class="text-xs text-slate-400 ml-1">库存 {{ item.stock }}</span>
              </div>
            </div>

            <!-- 倒计时 -->
            <div v-if="!canBuy(item)" class="mb-3">
              <div class="text-xs text-slate-500 mb-1">距开始还有</div>
              <div class="flex gap-1">
                <span v-for="(seg, i) in countdownOf(item)" :key="i" class="bg-slate-800 text-white rounded px-1.5 py-1 text-sm font-mono min-w-[2rem] text-center">
                  {{ seg }}
                </span>
              </div>
            </div>

            <!-- 抢购按钮 -->
            <button
              :disabled="!canBuy(item) || item.stock <= 0"
              @click="openBuyDialog(item)"
              class="w-full py-2.5 rounded-xl font-semibold transition-all disabled:cursor-not-allowed"
              :class="canBuy(item) && item.stock > 0
                ? 'bg-red-500 hover:bg-red-600 text-white shadow-lg shadow-red-500/30'
                : 'bg-slate-100 text-slate-400'"
            >
              {{ canBuy(item) ? (item.stock > 0 ? '立即抢购' : '已抢光') : '即将开始' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 购买确认对话框 -->
    <a-modal
      v-model:open="buyDialogVisible"
      :title="`抢购 - ${currentItem?.name || ''}`"
      :confirm-loading="submitting"
      ok-text="确认支付"
      cancel-text="取消"
      @ok="confirmPurchase"
    >
      <div class="space-y-4 py-2">
        <div class="bg-slate-50 rounded-lg p-3 flex justify-between items-center">
          <span class="text-slate-600 text-sm">商品单价</span>
          <span class="font-bold text-red-500">¥{{ fenToYuan(currentItem?.price) }}</span>
        </div>
        <div>
          <label class="block text-sm text-slate-600 mb-1.5">购买数量</label>
          <a-input-number v-model:value="buyForm.quantity" :min="1" :max="currentItem?.stock || 1" class="w-full" />
        </div>
        <div class="bg-slate-50 rounded-lg p-3 flex justify-between items-center">
          <span class="text-slate-600 text-sm">应付金额</span>
          <span class="font-extrabold text-red-500 text-lg">¥{{ totalAmount }}</span>
        </div>
        <div>
          <label class="block text-sm text-slate-600 mb-1.5">收货人</label>
          <a-input v-model:value="buyForm.recipientName" placeholder="请输入收货人姓名" />
        </div>
        <div>
          <label class="block text-sm text-slate-600 mb-1.5">联系电话</label>
          <a-input v-model:value="buyForm.recipientPhone" placeholder="请输入联系电话" />
        </div>
        <div>
          <label class="block text-sm text-slate-600 mb-1.5">收货地址</label>
          <a-input v-model:value="buyForm.recipientAddress" placeholder="请输入收货地址" />
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { message } from 'ant-design-vue'
import { getPanicList, purchase } from '@/api/panic'

const loading = ref(false)
const panicList = ref([])
const now = ref(Date.now())
let timer = null

const buyDialogVisible = ref(false)
const submitting = ref(false)
const currentItem = ref(null)
const buyForm = ref({
  quantity: 1,
  recipientName: '',
  recipientPhone: '',
  recipientAddress: ''
})

const totalAmount = computed(() => {
  if (!currentItem.value) return '0.00'
  const price = currentItem.value.price || 0
  const qty = buyForm.value.quantity || 1
  return fenToYuan(price * qty)
})

// 分转元
function fenToYuan(fen) {
  if (fen == null) return '0.00'
  return (fen / 100).toFixed(2)
}

// 是否已到抢购时间（可购买）
function canBuy(item) {
  if (!item.panicStartTime) return true
  return now.value >= new Date(item.panicStartTime.replace(' ', 'T')).getTime()
}

// 倒计时（返回 [时, 分, 秒] 或 null）
function countdownOf(item) {
  if (!item.panicStartTime) return ['0', '0', '0']
  const target = new Date(item.panicStartTime.replace(' ', 'T')).getTime()
  const diff = target - now.value
  if (diff <= 0) return null
  const h = Math.floor(diff / 3600000)
  const m = Math.floor((diff % 3600000) / 60000)
  const s = Math.floor((diff % 60000) / 1000)
  return [pad(h), pad(m), pad(s)]
}

function pad(n) {
  return n < 10 ? '0' + n : '' + n
}

function openBuyDialog(item) {
  if (!canBuy(item)) {
    message.warning('抢购尚未开始')
    return
  }
  currentItem.value = item
  buyForm.value = { quantity: 1, recipientName: '', recipientPhone: '', recipientAddress: '' }
  buyDialogVisible.value = true
}

async function confirmPurchase() {
  if (!currentItem.value) return
  if (!buyForm.value.recipientName || !buyForm.value.recipientPhone || !buyForm.value.recipientAddress) {
    message.warning('请填写完整的收货信息')
    return
  }
  submitting.value = true
  try {
    const response = await purchase({
      itemId: currentItem.value.id,
      quantity: buyForm.value.quantity,
      recipientName: buyForm.value.recipientName,
      recipientPhone: buyForm.value.recipientPhone,
      recipientAddress: buyForm.value.recipientAddress
    })
    if (response.code === 200) {
      message.success('抢购成功！')
      buyDialogVisible.value = false
      await loadPanicList()
    } else {
      message.error(response.message || '抢购失败')
    }
  } catch (error) {
    message.error(error?.response?.data?.message || '抢购失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

async function loadPanicList() {
  loading.value = true
  try {
    const response = await getPanicList({ page: 1, size: 50 })
    if (response.code === 200) {
      panicList.value = response.data?.records || response.data?.list || []
    }
  } catch (error) {
    message.error('加载抢购商品失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPanicList()
  timer = setInterval(() => {
    now.value = Date.now()
  }, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.panic-page {
  min-height: 100vh;
  background-color: #f8f9fa;
}
.panic-banner {
  background: linear-gradient(135deg, #f43f5e 0%, #e11d48 50%, #be123c 100%);
}
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
