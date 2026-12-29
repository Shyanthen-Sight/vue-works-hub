<script setup lang="ts">
import { onBeforeUnmount, shallowRef } from 'vue'
import { Editor, Toolbar } from '@wangeditor-next/editor-for-vue'
import type { IEditorConfig, IDomEditor, IToolbarConfig } from '@wangeditor-next/editor'
import '@wangeditor-next/editor/dist/css/style.css'
import { uploadNoticeAttachment } from '@/api/notice'

/** 公告富文本编辑器：基于 wangEditor-next，正文图片走公告附件上传接口 */
const props = withDefaults(
  defineProps<{
    modelValue: string
    height?: number
  }>(),
  { height: 260 },
)

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

// 官方要求使用 shallowRef，避免深层响应式代理干扰编辑器实例
const editorRef = shallowRef<IDomEditor>()

// 工具栏收敛到后端白名单可覆盖的基础格式
const toolbarConfig: Partial<IToolbarConfig> = {
  toolbarKeys: [
    'bold',
    'italic',
    'underline',
    'through',
    '|',
    'headerSelect',
    'bulletedList',
    'numberedList',
    '|',
    'justifyLeft',
    'justifyCenter',
    'justifyRight',
    '|',
    'insertLink',
    'uploadImage',
    '|',
    'undo',
    'redo',
    'clearStyle',
  ],
}

const editorConfig: Partial<IEditorConfig> = {
  placeholder: '请输入公告正文，支持加粗、列表、链接与图片',
  MENU_CONF: {
    uploadImage: {
      allowedFileTypes: ['image/*'],
      // 项目统一响应为 Result<T>（成功码 1），不能用编辑器默认的 errno 协议
      customUpload: (file, insertFn) => {
        void (async () => {
          try {
            const att = await uploadNoticeAttachment(file, 'image')
            const url = `/api/files/download?fileId=${encodeURIComponent(att.fileId)}`
            insertFn(url, att.fileName, '')
          } catch {
            // 请求拦截器已弹出错误提示
          }
        })()
      },
    },
  },
}

function handleCreated(editor: IDomEditor): void {
  editorRef.value = editor
}

function handleChange(editor: IDomEditor): void {
  emit('update:modelValue', editor.getHtml())
}

onBeforeUnmount(() => {
  editorRef.value?.destroy()
})
</script>

<template>
  <div class="vwh-editor" :style="{ '--vwh-editor-height': `${props.height}px` }">
    <Toolbar :editor="editorRef" :default-config="toolbarConfig" mode="default" class="vwh-editor-toolbar" />
    <Editor
      :model-value="modelValue"
      :default-config="editorConfig"
      mode="default"
      class="vwh-editor-content"
      @on-created="handleCreated"
      @on-change="handleChange"
    />
  </div>
</template>

<!-- 全局样式：编辑器弹层可能脱离组件作用域，使用 vwh- 前缀隔离并贴合项目主题 -->
<style>
.vwh-editor {
  width: 100%;
  border: 1px solid var(--vwh-border);
  border-radius: 0;
}
.vwh-editor-toolbar {
  border-bottom: 1px solid var(--vwh-border);
  background: #f8fafc;
}
/* 工具按钮收紧间距，保证全部菜单在单行内完整显示 */
.vwh-editor .w-e-bar {
  padding: 0 4px;
}
.vwh-editor .w-e-bar-item {
  padding: 2px;
}
.vwh-editor .w-e-bar-item button {
  padding: 0 6px;
}
.vwh-editor .w-e-bar-divider {
  margin: 0 3px;
}
.vwh-editor-content {
  min-height: var(--vwh-editor-height, 260px);
  overflow-y: auto;
}
/* 占位符与首行光标严格重合：容器 border-top 1px + 首段 margin-top 15px = 16px，
   首段 line-height 21px，水平 left 与编辑器 padding-left 同为 10px */
.vwh-editor .w-e-text-placeholder {
  top: 16px;
  left: 10px;
  height: 21px;
  line-height: 21px;
  color: var(--vwh-text-placeholder);
  font-style: normal;
}
.vwh-editor .w-e-text-container [data-slate-editor] {
  font-family: inherit;
  font-size: 14px;
  line-height: 1.7;
  color: var(--vwh-text);
}
.vwh-editor .w-e-text-container [data-slate-editor] p {
  line-height: 21px;
}
.vwh-editor img {
  max-width: 100%;
  height: auto;
}
.vwh-editor .w-e-bar-item button:hover,
.vwh-editor .w-e-bar-item .w-e-bar-item-menus-container .w-e-bar-item:hover {
  background-color: var(--vwh-primary-lightest);
}
.vwh-editor .w-e-bar-item .active {
  color: var(--vwh-primary);
}
.w-e-drop-panel,
.w-e-modal,
.w-e-bar-tooltip {
  z-index: 3000 !important;
  border-radius: 0 !important;
}
</style>
