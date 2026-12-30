<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Present, Service } from '@element-plus/icons-vue'
import { getCurrentUser } from '@/api/auth'
import type { LoginUser } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'

const route = useRoute()
const currentUser = ref<LoginUser | null>(null)
const dialogVisible = ref(false)
const contactVisible = ref(false)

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
    <div class="header-title">{{ route.meta.title }}</div>
    <div class="header-right">
      <!-- 图标操作组-->
      <div class="header-actions">
        <el-icon
          class="service-entry"
          title="联系方式"
          role="button"
          tabindex="0"
          @click="contactVisible = true"
          @keyup.enter="contactVisible = true"
        >
          <Service />
        </el-icon>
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
      </div>
      <!-- 用户信息组-->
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

    <!-- 联系方式弹窗 -->
    <AppDialog v-model="contactVisible" title="联系方式" width="480px">
      <div class="contact-dialog">
        <div class="contact-head">
          <h3 class="contact-name">联系我们</h3>
          <p class="contact-desc">有任何问题或建议，欢迎通过以下方式联系</p>
        </div>
        <ul class="contact-list">
          <li class="contact-item">
            <span class="contact-role">邮箱</span>
            <a class="contact-value" href="mailto:3062906998@qq.com">3062906998@qq.com</a>
          </li>
        </ul>
      </div>
    </AppDialog>
  </el-header>
</template>

<style scoped>
.home-header {
  height: 66px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--vwh-surface);
  border-bottom: 1px solid var(--vwh-border);
}
/* 当前菜单名称：与卡片内容左边距对齐 */
.header-title {
  padding-left: 20px;
  font-size: 16px;
  font-weight: 600;
  color: var(--vwh-text);
}
.header-right {
  display: flex;
  align-items: center;
  gap: 0;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-right: 20px;
}
.service-entry,
.present-entry {
  font-size: 22px;
  color: var(--vwh-text-secondary);
  cursor: pointer;
  transition: color 0.2s;
}
.service-entry:hover,
.present-entry:hover {
  color: var(--vwh-primary);
}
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
.contact-dialog {
  padding: 0 4px;
}
.contact-head {
  padding-bottom: 16px;
  margin-bottom: 4px;
  border-bottom: 1px solid var(--vwh-border);
}
.contact-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 0.5px;
  color: var(--vwh-text);
}
.contact-desc {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.contact-list {
  list-style: none;
  margin: 0;
  padding: 0;
}
.contact-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed var(--vwh-border);
}
.contact-item:last-child {
  border-bottom: none;
}
.contact-role {
  font-size: 14px;
  color: var(--vwh-text-secondary);
}
.contact-value {
  font-size: 15px;
  font-weight: 600;
  color: var(--vwh-text);
  text-decoration: underline solid 0.8px var(--vwh-text-placeholder);
  transition: color 0.2s;
}
.contact-value:hover {
  color: var(--vwh-primary);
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
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding-left: 20px;
}
.header-user::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 1.5px;
  height: 25px;
  background: var(--vwh-border);
}
.user-avatar {
  background: var(--vwh-primary);
  color: var(--vwh-surface);
}
.user-name {
  font-size: 14px;
}
</style>
