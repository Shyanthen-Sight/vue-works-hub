<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Present } from '@element-plus/icons-vue'
import { getCurrentUser } from '@/api/auth'
import type { LoginUser } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'

const currentUser = ref<LoginUser | null>(null)
const dialogVisible = ref(false)

onMounted(async () => {
  try {
    currentUser.value = await getCurrentUser()
  } catch {
    currentUser.value = null
  }
})
</script>

<template>
  <el-header class="home-header">
    <el-tag size="small" effect="dark">
      {{ currentUser?.role === 'admin' ? '老师' : '学生' }}
    </el-tag>
    <div class="header-right">
      <el-icon
        class="present-entry"
        title="关于项目"
        role="button"
        tabindex="0"
        @click="dialogVisible = true"
        @keyup.enter="dialogVisible = true"
      >
        <Present />
      </el-icon>
      <a
        class="github-link"
        href="https://github.com/Shyanthen-Sight/vue-works-hub"
        target="_blank"
        rel="noopener noreferrer"
        aria-label="View project on GitHub"
      >
        <img src="/github.svg" alt="GitHub" />
      </a>
      <div class="header-user">
        <el-avatar :size="30" class="user-avatar">
          {{ currentUser?.realName?.slice(0, 1) ?? '?' }}
        </el-avatar>
        <span class="user-name">{{ currentUser?.realName ?? '加载中…' }}</span>
      </div>
    </div>

    <!-- 关于项目弹窗 -->
    <AppDialog v-model="dialogVisible" title="关于项目" width="480px">
      <div class="about-dialog">
        <div class="about-head">
          <h3 class="about-name">Vue Works Hub</h3>
          <p class="about-desc">Vue 实践周项目管理系统</p>
        </div>
        <ul class="about-credits">
          <li class="credit-item">
            <span class="credit-role">前端开发</span>
            <span class="credit-name">徐源振</span>
          </li>
          <li class="credit-item">
            <span class="credit-role">后端开发</span>
            <span class="credit-name">田登</span>
          </li>
          <li class="credit-item">
            <span class="credit-role">特别感谢</span>
            <span class="credit-name">陈学文老师</span>
          </li>
        </ul>
      </div>
    </AppDialog>
  </el-header>
</template>

<style scoped>
.home-header {
  /* 与侧栏顶部 .aside-brand 高度保持一致（66px），两块顶部齐平 */
  height: 66px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--vwh-surface);
  border-bottom: 1px solid var(--vwh-border);
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
/* Present 入口图标：与 GitHub 图标等大，点击打开弹窗 */
.present-entry {
  font-size: 22px;
  color: var(--vwh-text-secondary);
  cursor: pointer;
  transition: color 0.2s;
}
.present-entry:hover {
  color: var(--vwh-primary);
}
/* 关于项目弹窗（el-dialog 会 teleport 到 body，样式不带祖先选择器） */
.about-dialog {
  padding: 0 4px;
}
.about-head {
  padding-bottom: 16px;
  margin-bottom: 4px;
  border-bottom: 1px solid var(--vwh-border);
}
.about-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 0.5px;
  color: var(--vwh-text);
}
.about-desc {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.about-credits {
  list-style: none;
  margin: 0;
  padding: 0;
}
.credit-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed var(--vwh-border);
}
.credit-item:last-child {
  border-bottom: none;
}
.credit-role {
  font-size: 14px;
  color: var(--vwh-text-secondary);
}
.credit-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--vwh-text);
}
.github-link {
  display: flex;
  align-items: center;
  justify-content: center;
  transition: opacity 0.2s;
}
.github-link:hover {
  opacity: 0.65;
}
.github-link img {
  width: 22px;
  height: 22px;
  object-fit: contain;
}
.header-user {
  display: flex;
  align-items: center;
  gap: 10px;
}
.user-avatar {
  background: var(--vwh-primary);
  color: var(--vwh-surface);
}
.user-name {
  font-size: 14px;
}
</style>
