<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import '@fontsource/noto-sans-sc/400.css'
import '@fontsource/noto-sans-sc/700.css'
import WavesBackground from '@/components/login/WavesBackground.vue'
import LoginForm from '@/components/login/LoginForm.vue'
import { useIntroAnimation } from '@/composables/useIntroAnimation'

const isReady = ref(false)
let fallbackTimer: ReturnType<typeof setTimeout> | null = null

// 文案入场动效
const titleRef = ref<HTMLElement | null>(null)
const subtitleRef = ref<HTMLElement | null>(null)
useIntroAnimation(isReady, titleRef, subtitleRef)

function onBackgroundReady(): void {
  isReady.value = true
}

onMounted(() => {
  //WebGL初始化异常或过慢时
  fallbackTimer = setTimeout(() => {
    isReady.value = true
  }, 3000)
})

onBeforeUnmount(() => {
  if (fallbackTimer) clearTimeout(fallbackTimer)
})
</script>

<template>
  <div class="login-page" :class="{ 'is-ready': isReady }">
    <WavesBackground @ready="onBackgroundReady" />
    
    <header class="site-brand">
      <div class="brand-logo">
        <img src="/logo.svg"/>
      </div>
      <div class="brand-copy">
        <h1 class="brand-title">Vue Works Hub Management System (Demo)</h1>
        <p class="brand-subtitle">Designed By Shyanthen and Tieden</p>
      </div>
    </header>

    <div class="site-social">
      <div class="brand-copy">
        <h1 class="brand-title">Vue-Works-Hub</h1>
        <p class="brand-subtitle">Find Our Project on Github</p>
      </div>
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

    <div class="login-intro">
      <h1 ref="titleRef" class="intro-title">Vue实践周项目管理系统</h1>
      <p ref="subtitleRef" class="intro-subtitle">旨在快速，批量的展示和管理学生期末作业</p>
    </div>

    <LoginForm />

    <!-- 校徽-->
    <!-- <img class="ynu-logo" src="/YnuLogo.svg" alt="Yunnan University" /> -->
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  gap: 48px;
  padding: 24px 6vw;
  box-sizing: border-box;
  overflow: hidden;
  background: var(--vwh-primary-dark); 
  font-family: var(--vwh-font);
  color: var(--vwh-text);
}
/* 背景层一直可见（自带深蓝兜底）；内容层等背景 ready 后一起淡入，避免割裂 */
.login-page > :not(.vanta-bg) {
  opacity: 0;
  transition: opacity 0.6s ease;
}
.login-page.is-ready > :not(.vanta-bg) {
  opacity: 1;
}
.site-brand {
  position: absolute;
  top: 24px;
  left: 2vw;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}
.brand-logo {
  width: 46px;
  height: 46px;
  border-radius: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.brand-logo img {
  width: 50px;
  height: 50px;
  object-fit: contain;
  filter: brightness(0) invert(1);
}
/* 校徽：固定在登录页左下角，与左上角品牌区对称 */
.ynu-logo {
  position: absolute;
  bottom: 24px;
  right: 2vw;
  z-index: 1;
  width: 90px;
  height: 90px;
  object-fit: contain;
  filter: brightness(0) invert(1);
}
/* 右上角社交区：图标 + 文字（复用品牌区样式），GitHub 链接在最右 */
.site-social {
  position: absolute;
  top: 24px;
  right: 2vw;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}
.github-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  transition: opacity 0.2s;
}
.github-link:hover {
  opacity: 0.75;
}
.github-link img {
  width: 40px;
  height: 40px;
  object-fit: contain;
  filter: brightness(0) invert(1); /* 转白，与品牌 logo 视觉一致 */
}
.brand-title {
  margin: 0;
  font-size: 13px;
  font-weight: 500;
  color: var(--vwh-surface);
}
.brand-subtitle {
  margin: 2px 0 0;
  font-size: 12px;
  color: var(--vwh-surface);
  opacity: 0.82;
}
/* 右上角社交区文字向右顶格（只作用于此处，不影响左上角品牌区） */
.site-social .brand-copy {
  text-align: right;
}

/* 左侧文案区：吃掉剩余宽度，内容水平垂直居中，叠在波浪背景上 */
.login-intro {
  position: relative;
  z-index: 1;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 24px;
  color: var(--vwh-surface);
  /* 思源黑体：字号样式在子元素单独设定，只作用于这块文案区 */
  font-family: 'Noto Sans SC', var(--vwh-font);
}
.intro-title {
  margin: 0 0 18px;
  font-size: 75px;
  font-weight: 700;
  line-height: 1.25;
  text-shadow: 0 2px 14px rgba(0, 38, 61, 0.45);
}
.intro-subtitle {
  max-width: 480px;
  margin: 0;
  font-size: 23px;
  line-height: 1.8;
  opacity: 0.88;
}

/* 小屏适配：改为上下堆叠，避免两栏挤压 */
@media (max-width: 900px) {
  .login-page {
    flex-direction: column;
    justify-content: center;
    padding: 88px 24px 24px;
    gap: 28px;
  }
  .site-brand {
    left: 24px;
    top: 20px;
  }
  .site-social {
    top: 20px;
    right: 24px;
  }
  .login-intro {
    flex: none;
    padding: 0;
  }
  .intro-title {
    font-size: 30px;
  }
  .intro-subtitle {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .intro-title {
    font-size: 26px;
  }
}
</style>
