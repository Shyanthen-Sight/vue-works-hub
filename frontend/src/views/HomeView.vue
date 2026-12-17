<script setup lang="ts">
import NavSidebar from '@/components/NavSidebar.vue'
import HomeHeader from '@/components/HomeHeader.vue'
</script>

<template>
  <el-container class="home-layout">
    <NavSidebar />
    <el-container direction="vertical" class="home-body">
      <HomeHeader />
      <!-- 主内容区 -->
      <RouterView />
    </el-container>
  </el-container>
</template>

<style scoped>
.home-layout {
  height: 100vh;
  overflow: hidden;
  background: var(--vwh-bg);
  font-family: var(--vwh-font);
  color: var(--vwh-text);
}

.home-body {
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow: hidden;
}

.home-body > :deep(.el-main) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
}
</style>
