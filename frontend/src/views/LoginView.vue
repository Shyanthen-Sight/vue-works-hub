<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { login, type LoginParams } from '@/api/auth'

const form = ref<LoginParams>({ username: '', password: '' })
const loading = ref(false)
const user = useUserStore()
const router = useRouter()

async function submit(): Promise<void> {
  if (!form.value.username.trim() || !form.value.password.trim()) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const info = await login(form.value)
    user.setSession({
      token: info.token ?? '',
      userId: info.userId,
      role: info.role,
    })
    router.push({ name: 'home' })
  } catch {
    // 拦截器已经弹过错误提示，这里不用重复弹
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="page">
    <h1>登录</h1>
    <input v-model="form.username" placeholder="账号（学号/工号）" />
    <input v-model="form.password" type="password" placeholder="密码" />
    <button type="button" :disabled="loading" @click="submit">
      {{ loading ? '登录中…' : '登录' }}
    </button>
  </section>
</template>

<style scoped>
.page { padding: 32px; display: flex; gap: 8px; align-items: center; }
h1 { font-size: 18px; margin: 0; }
</style>
