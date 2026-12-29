<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Component } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { logout } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { useNoticeStore } from '@/stores/notice'
import {
  SwitchButton,
  DataBoard,
  List,
  Collection,
  CollectionTag,
  Star,
  ChatDotRound,
  FolderOpened,
  Document,
  Bell,
  UserFilled,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const user = useUserStore()
const noticeStore = useNoticeStore()
const loggingOut = ref(false)

// 高亮跟随当前路由（刷新、前进后退、直接输入地址都能正确高亮）
const activeMenu = computed(() => route.path)

const isAdmin = computed(() => user.role === 'admin')
// 当前路由位于 /log 下时自动展开「系统日志」子菜单
const openedMenus = computed(() => (route.path.startsWith('/log') ? ['/log'] : []))

// 切页时刷新红点；公告页内发布 / 删除 / 确认后会直接调用 noticeStore.refreshUnreadCount()
watch(() => route.fullPath, () => void noticeStore.refreshUnreadCount(), { immediate: true })



interface MenuItem {
  index: string
  label: string
  icon: Component
  adminOnly?: boolean
  badge?: boolean
}

/* index 改为路由地址，配合 onSelect 点击跳转 */
const menuItems: MenuItem[] = [
  { index: '/dashboard', label: '首页看板', icon: DataBoard },
  { index: '/task', label: '任务管理', icon: List },
  { index: '/work', label: '作品管理', icon: Collection },
  { index: '/category', label: '分类 / 标签', icon: CollectionTag },
  { index: '/score', label: '评分管理', icon: Star },
  { index: '/comment', label: '评论管理', icon: ChatDotRound },
  { index: '/resource', label: '资源管理', icon: FolderOpened },
  { index: '/notice', label: '公告管理', icon: Bell, badge: true },
  { index: '/role', label: '角色管理', icon: UserFilled, adminOnly: true },
]

// 按角色过滤可见项；真正权限仍由后端 @RequireRole("admin") 硬校验
const visibleMenuItems = computed(() =>
  menuItems.filter((item) => !item.adminOnly || isAdmin.value),
)


function onSelect(index: string) {
  router.push(index)
}

async function onLogout() {
  if (loggingOut.value) return
  loggingOut.value = true
  try {
    await logout()
  } catch {
    // 接口失败不阻塞本地退出（拦截器已提示）
  } finally {
    user.clear()
    loggingOut.value = false
    router.replace({ name: 'login' })
  }
}
</script>

<template>
  <el-aside width="220px" class="home-aside">
    <div class="aside-brand">
      <img src="/logo.svg" alt="VWH" />
      <span>Vue Works Hub</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :default-openeds="openedMenus"
      @select="onSelect"
      class="aside-menu"
    >
      <el-menu-item
        v-for="item in visibleMenuItems"
        :key="item.index"
        :index="item.index"
      >
        <el-icon class="menu-icon"><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
        <span v-if="item.badge && noticeStore.unreadCount > 0" class="menu-badge">
          {{ noticeStore.unreadCount > 99 ? '99+' : noticeStore.unreadCount }}
        </span>
      </el-menu-item>

      <el-sub-menu v-if="isAdmin" index="/log">
        <template #title>
          <el-icon class="menu-icon"><Document /></el-icon>
          <span>系统日志</span>
        </template>
        <el-menu-item index="/log/login">登录日志</el-menu-item>
        <el-menu-item index="/log/operation">操作日志</el-menu-item>
      </el-sub-menu>
    </el-menu>
    <!-- 退出登录：固定在侧栏最底部，居中 -->
    <div class="aside-logout">
      <el-button text class="logout-btn" :disabled="loggingOut" @click="onLogout">
        <el-icon class="logout-icon"><SwitchButton /></el-icon>
        <span>退出登录</span>
      </el-button>
    </div>
  </el-aside>
</template>

<style scoped>
/* 侧栏 */
.home-aside {
  /* 固定导航：粘在视口左侧，页面滚动时侧栏保持在原位不动。
     - top:0 + sticky：滚动到顶后固定在视口顶部（水平方向本就在最左，无需 left）
     - align-self:flex-start：抵消 el-container 默认的 align-items:stretch，否则侧栏会被拉伸到整页高度而「粘不住」
     - height:100vh：侧栏自身高度恒为一屏，内部的品牌/菜单/退出仍按 flex 纵向铺满 */
  position: sticky;
  top: 0;
  height: 100vh;
  align-self: flex-start;
  z-index: 10;
  /* 侧栏色板：与主题同色相（H≈202.5°），降饱和 + 按明度分层：
     底色最暗 → 悬停提亮一档 → 选中用主题主色；文字用低饱和浅蓝灰，避免深底上纯蓝刺眼 */
  --side-bg: #0b202d;
  --side-surface: #102c3c;
  --side-hover: #153447;
  --side-border: rgba(255, 255, 255, 0.08);
  --side-text: #c9d9e3;
  --side-text-muted: #8da9b9;
  --side-text-strong: #ffffff;
  --side-accent: #42aff0;
  background: var(--side-bg);
  display: flex;
  flex-direction: column;
}
.aside-brand {
  height: 66px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 16px;
  box-sizing: border-box;
  /* 品牌栏用比侧栏底色亮一档的表面色，与菜单区区分 */
  background: var(--side-surface);
  color: var(--side-text-strong);
  font-size: 17px;
  font-weight: 600;
  border-bottom: 1px solid var(--side-border);
}
.aside-brand img {
  width: 34px;
  height: 34px;
  filter: brightness(0) invert(1);
}
.aside-menu {
  --el-menu-bg-color: var(--side-bg);
  --el-menu-text-color: var(--side-text);
  --el-menu-active-color: var(--side-text-strong);
  --el-menu-hover-bg-color: var(--side-hover);
  --el-menu-item-height: 48px;
  border-right: none;
  flex: 1;
  padding: 8px 0;
}
/* 菜单图标：比文字略大，默认用低饱和辅助色，悬停/选中时提亮 */
.aside-menu .menu-icon {
  font-size: 18px;
  margin-right: 10px;
  color: var(--side-text-muted);
  transition: color 0.2s ease;
}
.aside-menu :deep(.el-menu-item) {
  position: relative;
  font-weight: 500;
  transition: background-color 0.2s ease, color 0.2s ease;
}
/* 悬停：底色轻微提亮一档、文字与图标变亮，不抢选中态风头 */
.aside-menu :deep(.el-menu-item:hover) {
  background-color: var(--side-hover);
  color: var(--side-text-strong);
}
.aside-menu :deep(.el-menu-item:hover .menu-icon) {
  color: var(--side-text);
}
/* 当前选中项：主题主色底 + 左侧亮色指示条 + 白字加粗，与悬停态明显区分 */
.aside-menu :deep(.el-menu-item.is-active) {
  background-color: var(--vwh-primary);
  color: var(--side-text-strong);
  font-weight: 600;
  box-shadow: inset 3px 0 0 var(--side-accent);
}
.aside-menu :deep(.el-menu-item.is-active .menu-icon) {
  color: var(--side-text-strong);
}
/* 侧栏底部退出登录：居中、与菜单同高，浅色适配深蓝底 */
.aside-logout {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 48px;
  border-top: 1px solid var(--side-border);
  box-sizing: border-box;
}
.logout-btn {
  width: 100%;
  height: 100%;
  color: var(--side-text);
  font-size: 14px;
  transition: background-color 0.2s ease, color 0.2s ease;
}
.logout-icon {
  font-size: 17px;
  margin-right: 6px;
  color: var(--side-text-muted);
  transition: color 0.2s ease;
}
/* 与菜单项 hover 保持一致：底色提亮一档 + 白色文字 */
.logout-btn.el-button:not(.is-disabled):hover {
  color: var(--side-text-strong);
  background-color: var(--side-hover);
}
.logout-btn.el-button:not(.is-disabled):hover .logout-icon {
  color: var(--side-text);
}

/* 系统日志子菜单：与一级菜单同色系，子项缩进对齐 */
.aside-menu :deep(.el-sub-menu__title) {
  height: 48px;
  line-height: 48px;
  color: var(--side-text);
  border-right: none;
}
.aside-menu :deep(.el-sub-menu__title:hover) {
  background-color: var(--side-hover);
  color: var(--side-text-strong);
}
.aside-menu :deep(.el-sub-menu__title .menu-icon) {
  color: var(--side-text-muted);
}
.aside-menu :deep(.el-sub-menu .el-menu-item) {
  height: 44px;
  line-height: 44px;
  padding-left: 48px !important;
  background-color: var(--side-bg);
}
/* 公告未读红点：以整行菜单项为定位基准，固定在行内右侧垂直居中 */
.menu-badge {
  position: absolute;
  top: 50%;
  right: 16px;
  transform: translateY(-50%);
  min-width: 18px;
  height: 18px;
  line-height: 18px;
  padding: 0 5px;
  box-sizing: border-box;
  border-radius: 9px;
  background-color: #f56c6c;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  text-align: center;
  pointer-events: none;
}

/* 小屏隐藏侧栏 */
@media (max-width: 900px) {
  .home-aside {
    display: none;
  }
}
</style>
