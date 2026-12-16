<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import {
  createTask,
  deleteTask,
  getTaskDetail,
  getTasks,
  updateTask,
  type TaskCreateParams,
} from '@/api/task'
import { useUserStore } from '@/stores/user'
import type { Task, TaskStatus } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'

const user = useUserStore()
// 只有老师（admin）能看到布置 / 编辑 / 删除入口
const isAdmin = computed(() => user.role === 'admin')

const loading = ref(false)
const tasks = ref<Task[]>([])
const total = ref(0)

// 查询条件集中管理：筛选、排序、分页都改这里，再统一请求
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: '' as TaskStatus | '',
  sortOrder: 'desc' as 'asc' | 'desc',
})

async function loadTasks(): Promise<void> {
  loading.value = true
  try {
    const res = await getTasks({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      // 空字符串转 undefined，不当作有效筛选条件传给后端
      keyword: query.keyword.trim() || undefined,
      status: query.status || undefined,
      sortOrder: query.sortOrder,
    })
    tasks.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

// 条件变化：回到第 1 页再查
function handleSearch(): void {
  query.pageNum = 1
  loadTasks()
}

function handleReset(): void {
  query.keyword = ''
  query.status = ''
  query.sortOrder = 'desc'
  query.pageNum = 1
  loadTasks()
}

// ---------- 自适应每页行数：让表格刚好填满卡片剩余高度，底部不留白 ----------
const tableWrap = ref<HTMLElement | null>(null)
const MIN_ROW_HEIGHT = 44 // 单行最小高度，再矮就放不下内容
let resizeObserver: ResizeObserver | null = null

// 按可用高度算每页行数，并把不足一行的余数均摊进每行高度，使 N 行正好铺满
// 返回 true 表示 pageSize 变了，调用方需要重新请求
function applyPageSize(): boolean {
  const wrap = tableWrap.value
  if (!wrap) return false
  const headerHeight =
    wrap.querySelector<HTMLElement>('.el-table__header-wrapper')?.offsetHeight ?? MIN_ROW_HEIGHT
  const bodyHeight = wrap.clientHeight - headerHeight
  if (bodyHeight <= 0) return false
  const size = Math.max(1, Math.floor(bodyHeight / MIN_ROW_HEIGHT))
  wrap.style.setProperty('--task-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

// ---------- 布置 / 编辑任务弹窗 ----------
const formVisible = ref(false)
const editingId = ref<number | null>(null) // null = 新增，有值 = 编辑
const submitting = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  title: '',
  description: '',
  deadline: '',
  status: 'open' as TaskStatus,
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }],
}

function resetForm(): void {
  form.title = ''
  form.description = ''
  form.deadline = ''
  form.status = 'open'
  formRef.value?.clearValidate()
}

function handleCreate(): void {
  editingId.value = null
  resetForm()
  formVisible.value = true
}

async function handleEdit(row: Task): Promise<void> {
  try {
    // 规范做法：编辑先拉详情回填，不直接信任列表里的旧数据
    const detail = await getTaskDetail(row.id)
    editingId.value = row.id
    form.title = detail.title
    form.description = detail.description
    form.deadline = detail.deadline
    form.status = detail.status
    formRef.value?.clearValidate()
    formVisible.value = true
  } catch {
    // 拦截器已提示
  }
}

async function handleSubmit(): Promise<void> {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return // 校验没通过，留在弹窗里
  }
  submitting.value = true
  try {
    const payload: TaskCreateParams = {
      title: form.title.trim(),
      description: form.description.trim() || undefined,
      deadline: form.deadline,
      status: form.status,
    }
    if (editingId.value === null) {
      await createTask(payload)
      ElMessage.success('任务布置成功')
      query.pageNum = 1 // 新建任务创建时间最新，回第 1 页能看到
    } else {
      await updateTask(editingId.value, payload)
      ElMessage.success('任务修改成功')
    }
    formVisible.value = false
    await loadTasks()
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}


async function handleDelete(row: Task): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除任务「${row.title}」吗？`, '删除任务', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return // 点了取消
  }
  try {
    await deleteTask(row.id)
    ElMessage.success('删除成功')
    // 当前页删空且不在第 1 页：退回上一页，避免停在空页
    if (tasks.value.length === 1 && query.pageNum > 1) query.pageNum -= 1
    await loadTasks()
  } catch {
    // 拦截器已提示，例如：该任务下已有作品，不可删除
  }
}

onMounted(async () => {
  // 等首屏布局稳定后再量高度，算出合适的每页行数，避免先按默认 10 条请求一次
  await nextTick()
  applyPageSize()
  loadTasks()
  // 窗口或布局尺寸变化时重新计算；只有行数真的变了才重新请求
  if (tableWrap.value) {
    resizeObserver = new ResizeObserver(() => {
      if (applyPageSize()) loadTasks()
    })
    resizeObserver.observe(tableWrap.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <el-main class="task-main">
    <el-card class="task-card" shadow="never">
      <template #header>
        <div class="task-header">
          <span class="task-title">任务列表</span>
          <span class="task-total">共 {{ total }} 条</span>
        </div>
      </template>

      <div class="task-toolbar">
        <div class="task-filters">
          <el-input
            v-model="query.keyword"
            class="filter-keyword"
            placeholder="搜索任务标题"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select
            v-model="query.status"
            class="filter-status"
            placeholder="全部状态"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <el-option label="进行中" value="open" />
            <el-option label="已截止" value="closed" />
          </el-select>
          <el-select v-model="query.sortOrder" class="filter-sort" @change="handleSearch">
            <el-option label="最新创建优先" value="desc" />
            <el-option label="最早创建优先" value="asc" />
          </el-select>
          <el-button @click="handleReset">重置</el-button>
        </div>
        <el-button v-if="isAdmin" type="primary" :icon="Plus" @click="handleCreate">
          布置任务
        </el-button>
      </div>

      <div ref="tableWrap" class="task-table">
        <el-table v-loading="loading" :data="tasks" style="width: 100%">
        <el-table-column prop="title" label="任务标题" min-width="160" />
        <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
        <el-table-column prop="deadline" label="截止时间" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'open' ? 'success' : 'info'" effect="plain">
              {{ row.status === 'open' ? '进行中' : '已截止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="workCount" label="作品数" width="90" align="center" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column v-if="isAdmin" label="操作" width="130" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="task-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadTasks"
      />
    </el-card>

    <!-- 布置 / 编辑任务弹窗 -->
    <AppDialog
      v-model="formVisible"
      :title="editingId === null ? '布置任务' : '编辑任务'"
      width="560px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="84px">
        <el-form-item label="任务标题" prop="title">
          <el-input
            v-model="form.title"
            maxlength="50"
            show-word-limit
            placeholder="请输入任务标题"
          />
        </el-form-item>
        <el-form-item label="任务描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="选填，简单说明任务要求"
          />
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="form.deadline"
            type="datetime"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择截止时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="任务状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="open">进行中</el-radio>
            <el-radio value="closed">已截止</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </AppDialog>

  </el-main>
</template>

<style scoped>
.task-main {
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.task-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
/* 卡片内容区撑满剩余高度，内部再分给 表格区(flex:1) + 分页区 */
.task-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
/* 表格区吃掉全部剩余高度；行高由 applyPageSize 写入的 CSS 变量控制 */
.task-table {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}
.task-table :deep(th.el-table__cell) {
  height: 44px;
  padding-top: 0;
  padding-bottom: 0;
}
.task-table :deep(td.el-table__cell) {
  height: var(--task-row-height, 44px);
  padding-top: 0;
  padding-bottom: 0;
}
.task-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.task-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--vwh-text);
}
.task-total {
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.task-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
.task-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.filter-keyword {
  width: 220px;
}
.filter-status {
  width: 130px;
}
.filter-sort {
  width: 150px;
}
.task-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
