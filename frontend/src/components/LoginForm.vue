<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { login, type LoginParams } from '@/api/auth'

const form = ref<LoginParams>({ username: '', password: '' })
const rememberMe = ref(false)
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

// 忘记密码：仅弹提示，不接任何业务逻辑
function showForgotTip(): void {
  ElMessageBox.alert('初始密码为学号的后六位', '忘记密码', {
    confirmButtonText: '知道了',
  }).catch(() => {})
}
</script>

<template>
  <div class="login-card">
    <!-- 右侧蓝色竖条装饰 -->
    <div class="card-accent"></div>

    <h2 class="card-title">Account</h2>

    <el-form class="login-form" label-position="top" @submit.prevent="submit">
      <el-form-item label="用户名">
        <el-input
          v-model="form.username"
          size="large"
          placeholder="请输入学号"
          clearable
          @keyup.enter="submit"
        >
          <template #prefix>
            <svg class="field-icon" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M12 12c2.7 0 4.9-2.2 4.9-4.9S14.7 2.2 12 2.2 7.1 4.4 7.1 7.1 9.3 12 12 12zm0 2.2c-3.3 0-9.8 1.7-9.8 4.9v2.2h19.6v-2.2c0-3.2-6.5-4.9-9.8-4.9z" />
            </svg>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item label="密码">
        <el-input
          v-model="form.password"
          type="password"
          size="large"
          placeholder="请输入密码"
          show-password
          @keyup.enter="submit"
        >
          <template #prefix>
            <svg class="field-icon" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M17 9V7a5 5 0 0 0-10 0v2H5v12h14V9h-2zm-8-2a3 3 0 0 1 6 0v2H9V7zm3 9a2 2 0 1 1 0-4 2 2 0 0 1 0 4z" />
            </svg>
          </template>
        </el-input>
      </el-form-item>

      <!-- 记住我（仅 UI，不挂功能）/ 忘记密码（弹提示） -->
      <div class="form-options">
        <el-checkbox v-model="rememberMe" label="记住我" />
        <el-link type="primary" :underline="false" @click="showForgotTip">忘记密码？</el-link>
      </div>

      <el-form-item class="submit-item">
        <el-button
          class="submit-btn"
          type="primary"
          size="large"
          :disabled="loading"
          @click="submit"
        >
          {{ loading ? '登录中…' : '登 录' }}
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<style scoped>
.login-card {
  position: relative;
  z-index: 1;
  flex: 0 0 420px;
  width: 420px;
  max-width: 100%;
  /* 左右各留 40px 内容间距，右侧额外给 26px 竖条让位，保证内容真正对称 */
  padding: 40px 66px 32px 40px;
  box-sizing: border-box;
  background: var(--vwh-surface);
  border-radius: 0; /* 直角卡片 */
}
/* 右侧蓝色竖条 */
.card-accent {
  position: absolute;
  top: 0;
  right: 0;
  width: 26px;
  height: 100%;
  background: var(--vwh-primary);
}
.card-title {
  position: relative;
  margin: 0 0 24px;
  font-size: 40px;
  font-weight: 800;
  letter-spacing: 0.3px;
  text-align: center;
  color: var(--vwh-primary);
}
/* 标题下方主色短线 */
.card-title::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -10px;
  width:100%;
  height: 3px;
  background: var(--vwh-primary);
}

/* 表单区：标签在输入框上方 */
.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}
.login-form :deep(.el-form-item__label) {
  padding: 0 0 8px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1px;
  color: var(--vwh-text-secondary);
}
.login-form :deep(.el-input__wrapper) {
  border-radius: 0;
  box-shadow: none;
  background-color: var(--vwh-bg);
  padding: 4px 10px;
}
/* 聚焦时左侧主色竖条，与右侧装饰条呼应 */
.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: inset 3px 0 0 var(--vwh-primary);
}
.field-icon {
  width: 17px;
  height: 17px;
  fill: var(--vwh-text-placeholder);
}

/* 记住我 / 忘记密码 同行 */
.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 4px 0 22px;
}
.form-options :deep(.el-checkbox__label) {
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.form-options :deep(.el-link) {
  font-size: 13px;
}

/* 提交按钮 */
.submit-item {
  margin-bottom: 0 !important;
}
.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 0;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  background: var(--vwh-primary-light);
  border: none;
}
.submit-btn:hover {
  background: var(--vwh-primary);
}

/* 底部提示（预留） */
.hint {
  margin: 20px 0 0;
  text-align: center;
  font-size: 12px;
  color: var(--vwh-text-placeholder);
}

/* 卡片自身的小屏适配 */
@media (max-width: 900px) {
  .login-card {
    flex: none;
    width: 100%;
    max-width: 420px;
  }
}
@media (max-width: 480px) {
  .login-card {
    padding: 32px 40px 26px 24px;
  }
}
</style>
