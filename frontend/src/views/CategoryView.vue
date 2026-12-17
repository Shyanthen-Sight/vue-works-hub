<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Delete, Edit, Plus } from '@element-plus/icons-vue'
import {
  createCategory,
  deleteCategory,
  getCategories,
  updateCategory,
  type CategoryParams,
} from '@/api/category'
import { createTag, deleteTag, getTags, updateTag, type TagParams } from '@/api/tag'
import { useUserStore } from '@/stores/user'
import type { Category, Tag } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'

const user = useUserStore()
const isAdmin = computed(() => user.role === 'admin')

const loading = ref(false)
const categories = ref<Category[]>([])
const currentCategory = ref<Category | null>(null)
const treeProps = { label: 'name', children: 'children' }

async function loadCategories(): Promise<void> {
  loading.value = true
  try {
    categories.value = await getCategories()
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function handleNodeClick(data: Category): void {
  currentCategory.value = data
}

// 把树压平成下拉选项；'　' 是全角空格，用缩进表示层级
const categoryOptions = computed(() => {
  const options: { id: number; label: string }[] = [{ id: 0, label: '顶层分类' }]
  const walk = (list: Category[], depth: number): void => {
    list.forEach((item) => {
      options.push({ id: item.id, label: `${'　'.repeat(depth)}${item.name}` })
      walk(item.children, depth + 1)
    })
  }
  walk(categories.value, 0)
  return options
})

// ---------- 新增 / 编辑分类弹窗 ----------
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  name: '',
  parentId: 0,
  sort: 0,
})
const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
}

function openCreate(): void {
  editingId.value = null
  form.name = ''
  form.parentId = 0
  form.sort = 0
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

function openEdit(): void {
  const target = currentCategory.value
  if (!target) return
  editingId.value = target.id
  form.name = target.name
  form.parentId = target.parentId
  form.sort = target.sort
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

async function handleSubmit(): Promise<void> {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    const payload: CategoryParams = {
      name: form.name.trim(),
      parentId: Number(form.parentId),
      sort: Number(form.sort),
    }
    if (editingId.value === null) {
      await createCategory(payload)
      ElMessage.success('分类新增成功')
    } else {
      await updateCategory(editingId.value, payload)
      ElMessage.success('分类修改成功')
    }
    dialogVisible.value = false
    currentCategory.value = null
    await loadCategories()
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function handleDelete(): Promise<void> {
  const target = currentCategory.value
  if (!target) return
  try {
    await ElMessageBox.confirm(`确定删除分类「${target.name}」吗？`, '删除分类', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await deleteCategory(target.id)
    ElMessage.success('删除成功')
    currentCategory.value = null
    await loadCategories()
  } catch {
    // 拦截器已提示，例如：该分类下存在子分类，不可删除
  }
}

// ---------- 标签管理 ----------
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
  loadCategories()
  loadTags()
})
</script>

<template>
  <el-main class="category-main">
    <div class="category-layout">
      <!-- 左：分类树 -->
      <el-card class="panel-card" shadow="never">
        <template #header>
          <div class="card-header">
            <span class="card-title">分类管理</span>
            <el-button v-if="isAdmin" type="primary" :icon="Plus" @click="openCreate">
              新增分类
            </el-button>
          </div>
        </template>

        <div v-loading="loading" class="tree-area">
          <el-tree
            :data="categories"
            :props="treeProps"
            node-key="id"
            default-expand-all
            highlight-current
            :expand-on-click-node="false"
            @node-click="handleNodeClick"
          />
        </div>

        <div v-if="isAdmin" class="tree-actions">
          <el-button :disabled="!currentCategory" :icon="Edit" @click="openEdit">
            编辑所选
          </el-button>
          <el-button type="danger" :disabled="!currentCategory" :icon="Delete" @click="handleDelete">
            删除所选
          </el-button>
        </div>
      </el-card>

      <!-- 右：标签管理 -->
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
    </div>

    <!-- 新增 / 编辑分类弹窗 -->
    <AppDialog
      v-model="dialogVisible"
      :title="editingId === null ? '新增分类' : '编辑分类'"
      width="520px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="分类名称" prop="name">
          <el-input
            v-model="form.name"
            maxlength="20"
            show-word-limit
            placeholder="请输入分类名称"
          />
        </el-form-item>
        <el-form-item label="父分类" prop="parentId">
          <el-select v-model="form.parentId" style="width: 100%">
            <el-option
              v-for="item in categoryOptions"
              :key="item.id"
              :label="item.label"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序值" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </AppDialog>

    <!-- 新增 / 重命名标签弹窗 -->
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
  </el-main>
</template>

<style scoped>
.category-main {
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.category-layout {
  flex: 1;
  min-height: 0;
  display: flex;
  gap: 16px;
}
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
.tree-area {
  flex: 1;
  min-height: 0;
  overflow: auto;
}
.tree-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--vwh-border);
  flex-shrink: 0;
}
.tag-area {
  flex: 1;
  min-height: 0;
  overflow: auto;
}
</style>
