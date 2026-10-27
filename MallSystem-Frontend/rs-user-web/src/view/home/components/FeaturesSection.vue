<template>
  <div class="py-24 bg-white relative z-10">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="text-center max-w-3xl mx-auto mb-16">
        <h2 class="text-3xl font-bold text-slate-900 mb-4">为您提供优质的购物体验</h2>
        <p class="text-slate-500">限时抢购，余额支付，让每一次购物都更省心。</p>
      </div>
      
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
        <div v-for="(feature, index) in featureList" :key="index" class="group p-8 rounded-3xl bg-slate-50 hover:bg-white border border-transparent hover:border-slate-100 hover:shadow-soft transition-all duration-300 cursor-pointer" @click="handleFeatureClick(feature)">
          <div class="w-14 h-14 rounded-2xl bg-white border border-slate-100 shadow-sm flex items-center justify-center text-2xl mb-6 group-hover:scale-110 group-hover:rotate-3 transition-transform duration-300" :class="feature.iconColor">
            <i :class="feature.icon"></i>
          </div>
          <h3 class="text-lg font-bold text-slate-900 mb-3">{{ feature.title }}</h3>
          <p class="text-slate-500 text-sm leading-relaxed mb-6">{{ feature.description }}</p>
          
          <div class="flex items-center text-sm font-medium text-primary opacity-0 group-hover:opacity-100 transition-opacity transform translate-y-2 group-hover:translate-y-0 duration-300">
            了解更多 <i class="ri-arrow-right-line ml-1"></i>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const featureList = ref([
  {
    id: 'panic',
    title: '限时抢购',
    description: '精选好物限时秒杀，倒计时开抢，先到先得手慢无',
    icon: 'ri-flashlight-line',
    iconColor: 'text-red-500'
  },
  {
    id: 'mall',
    title: '购物商城',
    description: '海量商品随心选购，余额支付便捷安全，一站式购物体验',
    icon: 'ri-shopping-cart-2-line',
    iconColor: 'text-emerald-500'
  },
  {
    id: 'balance',
    title: '余额钱包',
    description: '账户余额一目了然，充值消费明细清晰可查',
    icon: 'ri-wallet-3-line',
    iconColor: 'text-purple-600'
  },
  {
    id: 'security',
    title: '安全保障',
    description: '银行级安全防护，多重身份验证，保障您的资金和账户安全',
    icon: 'ri-shield-check-line',
    iconColor: 'text-orange-500'
  },
  {
    id: 'orders',
    title: '我的订单',
    description: '订单状态实时跟踪，待发货、已发货、已完成一目了然',
    icon: 'ri-file-list-3-line',
    iconColor: 'text-teal-500'
  },
  {
    id: 'contact',
    title: '收货管理',
    description: '便捷管理收货信息，下单更快捷，购物更省心',
    icon: 'ri-contacts-book-line',
    iconColor: 'text-pink-500'
  }
])

const handleFeatureClick = (feature) => {
  switch (feature.id) {
    case 'panic':
      router.push('/panic')
      break
    case 'mall':
      router.push('/mall')
      break
    case 'balance':
      router.push('/user/balance')
      break
    case 'security':
      router.push('/user/security')
      break
    case 'orders':
      router.push('/user/order')
      break
    case 'contact':
      router.push('/user/contact')
      break
    default:
  }
}
</script>
