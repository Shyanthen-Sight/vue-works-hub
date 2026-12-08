<script setup lang="ts">
import { useUserStore } from '@/stores/user'

const user = useUserStore()
</script>

<template>
  <section class="page">
    <h1>首页占位</h1>
    <p>登录态：{{ user.token ? '已登录' : '未登录' }}</p>
    <p>业务页面按 docs/api.md 与飞书接口文档 v3.0 实现。</p>
  </section>
</template>

<style scoped>
.page { padding: 32px; }
h1 { font-size: 20px; margin: 0 0 12px; }
p { margin: 4px 0; }
</style>
