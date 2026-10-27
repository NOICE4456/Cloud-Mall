<template>
  <div class="relative pt-24 pb-32 overflow-hidden bg-background">
    <!-- Background Patterns -->
    <div class="absolute inset-0 hero-pattern z-0"></div>
    <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] bg-red-100/50 rounded-full blur-3xl z-0"></div>
    <div class="absolute top-0 right-0 w-[400px] h-[400px] bg-orange-100/40 rounded-full blur-3xl z-0"></div>

    <div class="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex flex-col items-center text-center z-10">
      <span class="inline-flex items-center px-3 py-1 rounded-full bg-red-50 text-red-500 text-xs font-semibold tracking-wide uppercase mb-6 border border-red-100">
        Flash Sale
      </span>
      <h1 class="text-5xl md:text-6xl font-extrabold tracking-tight text-slate-900 mb-6 leading-tight">
        限时抢购<br/>
        <span class="text-transparent bg-clip-text bg-gradient-to-r from-red-500 to-orange-500">好物不等人</span>
      </h1>
      <p class="mt-4 max-w-2xl text-xl text-slate-500 mb-12 font-light">
        精选超值商品限时秒杀，先到先得，抢完即止。
      </p>

      <!-- 抢购商品预览 -->
      <div class="w-full max-w-5xl grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">
        <div
          v-for="item in previewList"
          :key="item.id"
          class="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden hover:shadow-xl transition-all duration-300"
        >
          <div class="relative h-40 bg-slate-100 flex items-center justify-center">
            <img v-if="item.image" :src="item.image" :alt="item.name" class="w-full h-full object-cover" />
            <i v-else class="ri-shopping-bag-3-line text-5xl text-slate-300"></i>
          </div>
          <div class="p-5 text-left">
            <h3 class="font-bold text-slate-800 mb-1 line-clamp-1">{{ item.name }}</h3>
            <div class="flex items-center justify-between mb-3">
              <span class="text-xl font-extrabold text-red-500">¥{{ fenToYuan(item.price) }}</span>
              <span class="text-xs text-slate-400">已抢 {{ item.sold || 0 }} 件</span>
            </div>
            <div v-if="countdownOf(item)" class="flex items-center gap-1">
              <span class="text-xs text-slate-500 mr-1">距开始</span>
              <span v-for="(seg, i) in countdownOf(item)" :key="i" class="bg-slate-800 text-white rounded px-1.5 py-0.5 text-xs font-mono">{{ seg }}</span>
            </div>
            <div v-else class="text-xs text-red-500 font-semibold">🔥 抢购进行中</div>
          </div>
        </div>
      </div>

      <!-- 进入抢购按钮 -->
      <button
        @click="goPanic"
        class="px-8 py-4 bg-red-500 hover:bg-red-600 text-white rounded-2xl font-semibold text-lg shadow-lg shadow-red-500/40 hover:shadow-red-500/60 transition-all duration-300 flex items-center gap-2"
      >
        进入抢购专区 <i class="ri-arrow-right-line group-hover:translate-x-1 transition-transform"></i>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPanicList } from '@/api/panic'

const router = useRouter()
const previewList = ref([])
const now = ref(Date.now())
let timer = null

function fenToYuan(fen) {
  if (fen == null) return '0.00'
  return (fen / 100).toFixed(2)
}

function countdownOf(item) {
  if (!item.panicStartTime) return null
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

function goPanic() {
  router.push('/panic')
}

async function loadPreview() {
  try {
    const response = await getPanicList({ page: 1, size: 3 })
    if (response.code === 200) {
      previewList.value = response.data?.records || response.data?.list || []
    }
  } catch (e) {
    // 静默失败，首页不阻塞
  }
}

onMounted(() => {
  loadPreview()
  timer = setInterval(() => { now.value = Date.now() }, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style>
.hero-pattern {
  background-color: #f8fafc;
  background-image: radial-gradient(#e2e8f0 1px, transparent 1px);
  background-size: 24px 24px;
}
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
