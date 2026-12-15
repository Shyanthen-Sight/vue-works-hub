<script setup lang="ts">
import { ref, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import gsap from 'gsap'
import { SplitText } from 'gsap/SplitText'
import '@fontsource/noto-sans-sc/400.css'
import '@fontsource/noto-sans-sc/700.css'
import WavesBackground from '@/components/WavesBackground.vue'
import LoginForm from '@/components/LoginForm.vue'

gsap.registerPlugin(SplitText)

// 背景就绪前整页透明，收到背景 ready 后一次性淡入，避免「内容先出、背景后铺」的割裂
const isReady = ref(false)
const introTitle = ref<HTMLElement | null>(null)
const introSubtitle = ref<HTMLElement | null>(null)
let fallbackTimer: ReturnType<typeof setTimeout> | null = null
let splitInstances: SplitText[] = []
let introTimeline: ReturnType<typeof gsap.timeline> | null = null

function onBackgroundReady(): void {
  isReady.value = true
}

// 复刻 MotionKit Text Skew-In
function playIntroAnimation(): void {
  if (!introTitle.value || !introSubtitle.value) return
  const titleSplit = new SplitText(introTitle.value, { type: 'chars' })
  const subtitleSplit = new SplitText(introSubtitle.value, { type: 'chars' })
  splitInstances = [titleSplit, subtitleSplit]

  introTimeline = gsap.timeline()
  introTimeline
    .from(titleSplit.chars, {
      x: -120,
      skewX: 15,
      opacity: 0,
      duration: 0.8,
      stagger: 0.04,
      ease: 'power3.out',
    })
    .from(
      subtitleSplit.chars,
      {
        x: -120,
        skewX: 15,
        opacity: 0,
        duration: 1.5,
        stagger: 0.04,
        ease: 'power3.out',
      },
      '-=1.2', 
    )
}

watch(isReady, (ready) => {
  if (ready) nextTick(playIntroAnimation)
})

onMounted(() => {
  fallbackTimer = setTimeout(() => {
    isReady.value = true
  }, 3000)
})

onBeforeUnmount(() => {
  if (fallbackTimer) clearTimeout(fallbackTimer)
  introTimeline?.kill()
  // 还原被 SplitText 拆开的 DOM，避免离开页面后残留改动
  splitInstances.forEach((split) => split.revert())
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

    <a
      class="github-link"
      href="https://github.com/Shyanthen-Sight/vue-works-hub"
      target="_blank"
      rel="noopener noreferrer"
      aria-label="View project on GitHub"
    >
      <img src="/github.svg" alt="GitHub" />
    </a>

    <div class="login-intro">
      <h1 ref="introTitle" class="intro-title">Vue实践周项目管理系统</h1>
      <p ref="introSubtitle" class="intro-subtitle">旨在快速，批量的展示和管理学生期末作业</p>
    </div>

    <LoginForm />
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
/* GitHub 图标：右上角，与品牌区齐平 */
.github-link {
  position: absolute;
  top: 24px;
  right: 2vw;
  z-index: 1;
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
  .github-link {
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
