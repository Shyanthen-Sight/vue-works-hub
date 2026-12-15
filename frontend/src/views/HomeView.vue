<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getCurrentUser } from '@/api/auth'
import type { LoginUser } from '@/types'

const currentUser = ref<LoginUser | null>(null)

onMounted(async () => {
  try {
    currentUser.value = await getCurrentUser()
  } catch {
    currentUser.value = null
  }
})
</script>

<template>
  <section class="page">
    <h1>首页</h1>
    <p v-if="currentUser">
      欢迎，{{ currentUser.realName }}（{{ currentUser.role === 'admin' ? '老师' : '学生' }}）
    </p>
    <p v-else>正在加载用户信息…</p>
  </section>
</template>

<style scoped>
.page { padding: 32px; }
h1 { font-size: 20px; margin: 0 0 12px; }
p { margin: 4px 0; }
</style>
