<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Delete, Edit, Plus } from '@element-plus/icons-vue'
import { createTag, deleteTag, getTags, updateTag, type TagParams } from '@/api/tag'
import type { Tag } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'

defineProps<{ isAdmin: boolean }>()

const tags = ref<Tag[]>([])
const tagLoading = ref(false)

async function loadTags(): Promise<void> {
  tagLoading.value = true
  try {
    tags.value = await getTags()
  } catch {
    // 拦截器已提示
  } finally {
    tagLoading.value = false
  }
}

const tagDialogVisible = ref(false)
const editingTagId = ref<number | null>(null)
const tagSubmitting = ref(false)
const tagFormRef = ref<FormInstance>()
const tagForm = reactive({ name: '' })
const tagRules: FormRules = {
  name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }],
}

function openTagCreate(): void {
  editingTagId.value = null
  tagForm.name = ''
  tagFormRef.value?.clearValidate()
  tagDialogVisible.value = true
}

function openTagEdit(row: Tag): void {
  editingTagId.value = row.id
  tagForm.name = row.name
  tagFormRef.value?.clearValidate()
  tagDialogVisible.value = true
}

async function handleTagSubmit(): Promise<void> {
  if (!tagFormRef.value) return
  try {
    await tagFormRef.value.validate()
  } catch {
    return
  }
  tagSubmitting.value = true
  try {
    const payload: TagParams = { name: tagForm.name.trim() }
    if (editingTagId.value === null) {
      await createTag(payload)
      ElMessage.success('标签新增成功')
    } else {
      await updateTag(editingTagId.value, payload)
      ElMessage.success('标签修改成功')
    }
    tagDialogVisible.value = false
    await loadTags()
  } catch {
    // 拦截器已提示
  } finally {
    tagSubmitting.value = false
  }
}

async function handleTagDelete(row: Tag): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除标签「${row.name}」吗？`, '删除标签', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteTag(row.id)
    ElMessage.success('删除成功')
    await loadTags()
  } catch {
    // 拦截器已提示
  }
}

onMounted(() => {
  loadTags()
})
</script>

<template>
  <el-card class="panel-card" shadow="never">
    <template #header>
      <div class="card-header">
        <span class="card-title">标签管理</span>
        <el-button v-if="isAdmin" type="primary" :icon="Plus" @click="openTagCreate">
          新增标签
        </el-button>
      </div>
    </template>
    <div v-loading="tagLoading" class="tag-area">
      <el-table :data="tags" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="标签名称" min-width="120" />
        <el-table-column v-if="isAdmin" label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openTagEdit(row)">重命名</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleTagDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-card>

  <AppDialog
    v-model="tagDialogVisible"
    :title="editingTagId === null ? '新增标签' : '重命名标签'"
    width="420px"
  >
    <el-form ref="tagFormRef" :model="tagForm" :rules="tagRules" label-width="84px">
      <el-form-item label="标签名称" prop="name">
        <el-input
          v-model="tagForm.name"
          maxlength="20"
          show-word-limit
          placeholder="请输入标签名称"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="tagDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="tagSubmitting" @click="handleTagSubmit">保存</el-button>
    </template>
  </AppDialog>
</template>

<style scoped>
.panel-card {
  flex: 1;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.panel-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--vwh-text);
}
.tag-area {
  flex: 1;
  min-height: 0;
  overflow: auto;
}
</style>
