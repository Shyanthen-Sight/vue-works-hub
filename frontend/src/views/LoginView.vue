<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const account = ref('')
const user = useUserStore()
const router = useRouter()

// 占位流程：真实登录请调用 src/api/ 下按契约封装的登录接口
function submit(): void {
  if (!account.value.trim()) {
    ElMessage.warning('请输入账号')
    return
  }
  user.setSession({ token: 'dev-placeholder-token' })
  router.push({ name: 'home' })
}
</script>

<template>
  <section class="page">
    <h1>登录占位</h1>
    <input v-model="account" placeholder="账号" />
    <button type="button" @click="submit">进入</button>
  </section>
</template>

<style scoped>
.page { padding: 32px; display: flex; gap: 8px; align-items: center; }
h1 { font-size: 18px; margin: 0; }
</style>
