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
import type { Category } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'

defineProps<{ isAdmin: boolean }>()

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

onMounted(() => {
  loadCategories()
})
</script>

<template>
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
</style>
