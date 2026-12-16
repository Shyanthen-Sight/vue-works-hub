<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as THREE from 'three'
import WAVESModule from 'vanta/dist/vanta.waves.min'

// Vanta 的兼容处理
const WAVES = ((WAVESModule as unknown as { default?: typeof WAVESModule }).default ?? WAVESModule)

const emit = defineEmits<{ ready: [] }>()

const vantaRef = ref<HTMLElement | null>(null)
let vantaEffect: ReturnType<typeof WAVES> | null = null

// wave 的外观参数
const wavesLook = {
  color: 0x5588,
  shininess: 30,
  waveHeight: 15,
  waveSpeed: 1,
  zoom: 0.8,
}

let readyEmitted = false
function notifyReady(): void {
  if (readyEmitted) return
  readyEmitted = true
  requestAnimationFrame(() => emit('ready'))
}

onMounted(() => {
  if (!vantaRef.value) {
    notifyReady()
    return
  }
  try {
    vantaEffect = WAVES({
      el: vantaRef.value,
      THREE,
      mouseControls: true,
      touchControls: true,
      gyroControls: false,
      minHeight: 200,
      minWidth: 200,
      scale: 1,
      scaleMobile: 1,
      ...wavesLook,
    })
  } catch (err) {
    // WebGL 创建失败（硬件加速关闭/无驱动）：降级为 CSS 渐变兜底背景，
    // 不向 Vue 冒泡异常，并照常通知就绪，保证登录内容始终可见
    vantaEffect = null
    console.warn('[WavesBackground] WebGL 初始化失败，已降级为纯色背景', err)
  } finally {
    // 等 canvas 真正绘制一帧后再通知，保证背景和内容同步出现、不闪空白
    notifyReady()
  }
})

onBeforeUnmount(() => {
  // 离开页面时销毁 canvas，避免 WebGL 上下文泄漏
  try {
    vantaEffect?.destroy()
  } catch {
    // 销毁失败不影响卸载流程
  }
  vantaEffect = null
})
</script>

<template>
  <div ref="vantaRef" class="vanta-bg"></div>
</template>

<style scoped>
.vanta-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
  /* WebGL 不可用时的兜底视觉：深蓝渐变（canvas 正常时会被覆盖） */
  background: linear-gradient(160deg, #00263d 0%, #004066 55%, #005588 100%);
}
</style>
