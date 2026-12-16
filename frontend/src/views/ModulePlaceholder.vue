<script setup lang="ts">
/* 通用占位页：路由尚未开发的模块先显示这个，之后把对应子路由的 component 换成真实页面即可 */
defineProps<{ title: string }>()
</script>

<template>
  <el-main class="module-placeholder">
    <div class="placeholder-inner">
      <h2 class="placeholder-title">{{ title }}</h2>
      <p class="placeholder-desc">该模块页面正在开发中，敬请期待。</p>
    </div>
  </el-main>
</template>

<style scoped>
.module-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100%;
}
.placeholder-inner {
  text-align: center;
  color: var(--vwh-text-placeholder);
}
.placeholder-title {
  margin: 0 0 12px;
  font-size: 24px;
  font-weight: 600;
  color: var(--vwh-text-secondary);
  position: relative;
  padding-left: 14px;
}
/* 标题左侧主色竖条，延续全站视觉语言 */
.placeholder-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 3px;
  height: 20px;
  background: var(--vwh-primary);
  transform: translateY(-50%);
}
.placeholder-desc {
  margin: 0;
  font-size: 14px;
}
</style>
