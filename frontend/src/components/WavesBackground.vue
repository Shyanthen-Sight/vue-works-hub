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

onMounted(() => {
  if (!vantaRef.value) {
    emit('ready')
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
  } finally {
    // 等 canvas 真正绘制一帧后再通知，保证背景和内容同步出现、不闪空白
    requestAnimationFrame(() => emit('ready'))
  }
})

onBeforeUnmount(() => {
  // 离开页面时销毁 canvas，避免 WebGL 上下文泄漏
  vantaEffect?.destroy()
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
}
</style>
