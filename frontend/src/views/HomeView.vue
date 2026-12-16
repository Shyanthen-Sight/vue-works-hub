<script setup lang="ts">
import NavSidebar from '@/components/NavSidebar.vue'
import HomeHeader from '@/components/HomeHeader.vue'
</script>

<template>
  <el-container class="home-layout">
    <NavSidebar />
    <el-container direction="vertical" class="home-body">
      <HomeHeader />
      <!-- 主内容区：各导航模块的子路由页面在这里切换 -->
      <RouterView />
    </el-container>
  </el-container>
</template>

<style scoped>
/* Element Plus 主题桥接已移至全局 style.css 的 :root */
.home-layout {
  /* 外壳锁死成一屏：侧栏、顶栏固定，页面本身不滚动 */
  height: 100vh;
  overflow: hidden;
  background: var(--vwh-bg);
  font-family: var(--vwh-font);
  color: var(--vwh-text);
}

/* 内层列容器：吃掉外壳剩余空间，自身不滚动 */
.home-body {
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow: hidden;
}

/* 唯一滚动容器 = 路由页根元素 el-main（HomeMain / 各占位页统一适用）。
   min-height: 0 是核心：flex 子项默认 min-height:auto 会让内容撑开、滚动跑回页面。 */
.home-body > :deep(.el-main) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
}
</style>
