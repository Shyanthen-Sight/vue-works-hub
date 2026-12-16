<script setup lang="ts">
import { computed, useSlots } from 'vue'

/**
 * AppDialog —— el-dialog 的薄包装：只统一显隐/标题/宽度并转发插槽，结构与样式沿用 Element Plus
 * 用法：
 * <AppDialog v-model="visible" title="标题">
 *   内容...
 *   <template #footer>按钮...</template>
 * </AppDialog>
 */
defineOptions({ inheritAttrs: false })

interface Props {
  /** 显隐（v-model） */
  modelValue: boolean
  /** 弹窗标题 */
  title?: string
  /** 宽度，默认 480px，可传 '640px' / 640 */
  width?: string | number
  /** 是否垂直居中，默认 true */
  alignCenter?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  width: '480px',
  alignCenter: true,
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (val: boolean) => emit('update:modelValue', val),
})

const slots = useSlots()
const hasFooter = computed(() => !!slots.footer)
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="title"
    :width="width"
    :align-center="alignCenter"
    modal-class="vwh-dialog-overlay"
    v-bind="$attrs"
  >
    <slot />
    <template v-if="hasFooter" #footer>
      <slot name="footer" />
    </template>
  </el-dialog>
</template>

<!-- 弹窗 teleport 到 body，用 overlay 命名空间做全局样式；结构沿用 Element Plus -->
<style>
/* 遮罩：深蓝半透明 + 轻微模糊，衬出弹窗 */
.vwh-dialog-overlay {
  background-color: rgba(6, 25, 40, 0.55);
  backdrop-filter: blur(4px);
}

/* 弹窗主体：直角卡片、顶部主色渐变条、双层阴影 */
.vwh-dialog-overlay .el-dialog {
  --el-dialog-border-radius: 0;
  --el-dialog-bg-color: var(--vwh-surface);
  position: relative;
  max-width: calc(100vw - 32px);
  padding: 0;
  overflow: hidden;
  background: var(--vwh-surface);
  border: 1px solid var(--vwh-border);
  box-shadow:
    0 24px 64px rgba(0, 24, 42, 0.32),
    0 4px 12px rgba(0, 24, 42, 0.12);
  font-family: var(--vwh-font);
}
.vwh-dialog-overlay .el-dialog::before {
  content: '';
  position: absolute;
  inset: 0 0 auto 0;
  height: 3px;
  background: linear-gradient(90deg, var(--vwh-primary), var(--vwh-primary-light));
}

/* 头部：浅色渐变底 + 标题左侧主色竖条 */
.vwh-dialog-overlay .el-dialog__header {
  position: relative;
  padding: 18px 56px 18px 24px;
  margin: 0;
  background: linear-gradient(180deg, #f7fbfe 0%, var(--vwh-surface) 100%);
  border-bottom: 1px solid var(--vwh-border);
}
.vwh-dialog-overlay .el-dialog__title {
  display: flex;
  align-items: center;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 0.5px;
  color: var(--vwh-text);
}
.vwh-dialog-overlay .el-dialog__title::before {
  content: '';
  display: inline-block;
  width: 3px;
  height: 16px;
  margin-right: 10px;
  background: var(--vwh-primary);
}

/* 关闭按钮：方形热区，图标用 flex 严格居中；悬停浅蓝底 + 主色图标 */
.vwh-dialog-overlay .el-dialog__headerbtn {
  top: 50%;
  right: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  border: none;
  transform: translateY(-50%);
  transition: background-color 0.2s ease;
}
.vwh-dialog-overlay .el-dialog__close {
  display: block;
  width: 16px;
  height: 16px;
  font-size: 16px;
  line-height: 1;
  color: var(--vwh-text-secondary);
  transition: color 0.2s ease;
}
.vwh-dialog-overlay .el-dialog__close svg {
  display: block;
  width: 100%;
  height: 100%;
}
.vwh-dialog-overlay .el-dialog__headerbtn:hover {
  background-color: var(--vwh-primary-lightest);
}
.vwh-dialog-overlay .el-dialog__headerbtn:hover .el-dialog__close {
  color: var(--vwh-primary);
}

/* 内容区：舒适行高，超长内容内部滚动 */
.vwh-dialog-overlay .el-dialog__body {
  max-height: 65vh;
  padding: 24px;
  overflow-y: auto;
  color: var(--vwh-text);
  font-size: 14px;
  line-height: 1.7;
}

/* 底部操作区：浅灰底 + 顶部分隔线，按钮靠右成组 */
.vwh-dialog-overlay .el-dialog__footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 10px;
  padding: 14px 24px;
  background: #f8fafc;
  border-top: 1px solid var(--vwh-border);
}
.vwh-dialog-overlay .el-dialog__footer .el-button {
  min-width: 76px;
  height: 36px;
  margin: 0;
  font-size: 14px;
}
</style>
