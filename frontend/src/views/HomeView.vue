<script setup lang="ts">
import NavSidebar from '@/components/NavSidebar.vue'
import HomeHeader from '@/components/HomeHeader.vue'
import HomeMain from '@/components/HomeMain.vue'
</script>

<template>
  <el-container class="home-layout">
    <NavSidebar />
    <el-container direction="vertical">
      <HomeHeader />
      <HomeMain />
    </el-container>
  </el-container>
</template>

<style scoped>
/* Element Plus 主题桥接已移至全局 style.css 的 :root */
.home-layout {
  min-height: 100vh;
  background: var(--vwh-bg);
  font-family: var(--vwh-font);
  color: var(--vwh-text);
}
</style>
