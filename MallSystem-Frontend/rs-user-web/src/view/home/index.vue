<script setup>
import HeroSection from '@/view/home/components/HeroSection.vue'
import FeaturesSection from '@/view/home/components/FeaturesSection.vue'
</script>

<template>
  <div class="home-page">
    <!-- 限时抢购专区 -->
    <HeroSection />

    <!-- 功能特色区域 -->
    <FeaturesSection />
  </div>
</template>

<style scoped>
.home-page {
  min-height: 100vh;
  background-color: #f8f9fa;
}
</style>
