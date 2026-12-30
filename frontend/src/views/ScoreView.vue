<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getScoreSummary, submitScore, updateScore } from '@/api/score'
import { getWorks } from '@/api/work'
import { useUserStore } from '@/stores/user'
import type { ScoreSummary, Work, WorkStatus } from '@/types'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'admin')

const loading = ref(false)
const works = ref<Work[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: '' as '' | WorkStatus,
})

const statusOptions: { label: string; value: WorkStatus }[] = [
  { label: '待审核', value: 'pending' },
  { label: '已通过', value: 'passed' },
  { label: '优秀', value: 'excellent' },
  { label: '已下架', value: 'offline' },
]

const statusLabel: Record<WorkStatus, string> = {
  pending: '待审核',
  passed: '已通过',
  excellent: '优秀',
  offline: '已下架',
}

// 明细弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const summary = ref<ScoreSummary | null>(null)
const activeWork = ref<Work | null>(null)

// 评分弹窗（四维 1~5 整数）
const editVisible = ref(false)
const submitting = ref(false)
const dimensions = reactive({
  uiUx: 5,
  codeQuality: 5,
  completeness: 5,
  innovation: 5,
})

async function loadWorks(): Promise<void> {
  loading.value = true
  try {
    const res = await getWorks({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      status: query.status || undefined,
    })
    works.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

function handleSearch(): void {
  query.pageNum = 1
  loadWorks()
}

function handleReset(): void {
  query.keyword = ''
  query.status = ''
  query.pageNum = 1
  loadWorks()
}

async function openDetail(work: Work): Promise<void> {
  activeWork.value = work
  detailVisible.value = true
  detailLoading.value = true
  summary.value = null
  try {
    summary.value = await getScoreSummary(work.id)
  } catch {
    // 拦截器已弹错误提示
  } finally {
    detailLoading.value = false
  }
}

async function openEdit(work: Work): Promise<void> {
  activeWork.value = work
  try {
    const data = await getScoreSummary(work.id)
    summary.value = data
    const mine = data.records.find((r) => r.raterId === userStore.userId)
    dimensions.uiUx = mine?.uiUx ?? 5
    dimensions.codeQuality = mine?.codeQuality ?? 5
    dimensions.completeness = mine?.completeness ?? 5
    dimensions.innovation = mine?.innovation ?? 5
    editVisible.value = true
  } catch {
    // 拦截器已弹错误提示
  }
}

async function handleSubmit(): Promise<void> {
  if (!activeWork.value) return
  const mine = summary.value?.records.find((r) => r.raterId === userStore.userId)
  submitting.value = true
  try {
    const payload = { ...dimensions }
    if (mine) {
      await updateScore(activeWork.value.id, payload)
      ElMessage.success('评分已修改')
    } else {
      await submitScore({ workId: activeWork.value.id, ...payload })
      ElMessage.success('评分已提交')
    }
    editVisible.value = false
    await loadWorks()
  } catch {
    // 拦截器已弹错误提示
  } finally {
    submitting.value = false
  }
}

// 自适应每页行数
const tableWrap = ref<HTMLElement | null>(null)
const MIN_ROW_HEIGHT = 44
let resizeObserver: ResizeObserver | null = null

function applyPageSize(): boolean {
  const wrap = tableWrap.value
  if (!wrap) return false
  const headerHeight =
    wrap.querySelector<HTMLElement>('.el-table__header-wrapper')?.offsetHeight ?? MIN_ROW_HEIGHT
  const bodyHeight = wrap.clientHeight - headerHeight
  if (bodyHeight <= 0) return false
  const size = Math.max(1, Math.floor(bodyHeight / MIN_ROW_HEIGHT))
  wrap.style.setProperty('--score-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

onMounted(async () => {
  await nextTick()
  applyPageSize()
  loadWorks()
  if (tableWrap.value) {
    resizeObserver = new ResizeObserver(() => {
      if (applyPageSize()) loadWorks()
    })
    resizeObserver.observe(tableWrap.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <el-main class="score-main">
    <el-card class="score-card" shadow="never">
      <div class="score-toolbar">
        <div class="score-filters">
          <el-input
            v-model="query.keyword"
            class="filter-keyword"
            placeholder="搜索作品标题 / 简介"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="query.status" class="filter-select" @change="handleSearch">
            <el-option label="全部状态" value="" />
            <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <div ref="tableWrap" class="score-table">
        <el-table v-loading="loading" :data="works" style="width: 100%">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="title" label="作品标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="studentName" label="作者" width="100" />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag effect="plain" size="small">{{ statusLabel[row.status as WorkStatus] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="均分" width="100" align="center">
            <template #default="{ row }">
              <span class="score-value">{{ row.avgScore.toFixed(1) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="left" class-name="score-actions-col">
            <template #default="{ row }">
              <div class="score-actions">
                <el-button link type="primary" @click="openDetail(row)">评分详情</el-button>
                <template v-if="isAdmin">
                  <span class="action-divider" />
                  <el-button link type="primary" @click="openEdit(row)">评分</el-button>
                </template>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="score-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadWorks"
      />
    </el-card>

    <!-- 评分明细 -->
    <el-dialog v-model="detailVisible" :title="`评分明细 · ${activeWork?.title ?? ''}`" width="720px">
      <div v-loading="detailLoading" class="summary-head">
        <span>均分：<strong>{{ (summary?.avgScore ?? 0).toFixed(1) }}</strong></span>
        <span>评分人数：{{ summary?.scoreCount ?? 0 }}</span>
      </div>
      <el-table :data="summary?.records ?? []" style="width: 100%" size="small">
        <el-table-column prop="raterName" label="评分人" width="110" />
        <el-table-column prop="uiUx" label="界面体验" width="90" align="center" />
        <el-table-column prop="codeQuality" label="代码质量" width="90" align="center" />
        <el-table-column prop="completeness" label="完成度" width="90" align="center" />
        <el-table-column prop="innovation" label="创新性" width="90" align="center" />
        <el-table-column label="单条均分" width="90" align="center">
          <template #default="{ row }">{{ row.avgScore.toFixed(1) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="评分时间" min-width="160" />
      </el-table>
    </el-dialog>

    <!-- 四维评分表单（admin） -->
    <el-dialog v-model="editVisible" :title="`作品评分 · ${activeWork?.title ?? ''}`" width="460px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="界面体验">
          <el-input-number v-model="dimensions.uiUx" :min="1" :max="5" :step="1" />
        </el-form-item>
        <el-form-item label="代码质量">
          <el-input-number v-model="dimensions.codeQuality" :min="1" :max="5" :step="1" />
        </el-form-item>
        <el-form-item label="完成度">
          <el-input-number v-model="dimensions.completeness" :min="1" :max="5" :step="1" />
        </el-form-item>
        <el-form-item label="创新性">
          <el-input-number v-model="dimensions.innovation" :min="1" :max="5" :step="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存评分</el-button>
      </template>
    </el-dialog>
  </el-main>
</template>

<style scoped>
.score-main {
  padding: 0;
  display: flex;
  flex-direction: column;
}
.score-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.score-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.score-table {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}
.score-table :deep(th.el-table__cell) {
  height: 44px;
  padding-top: 0;
  padding-bottom: 0;
}
.score-table :deep(td.el-table__cell) {
  height: var(--score-row-height, 44px);
  padding-top: 0;
  padding-bottom: 0;
}
.score-actions-col .cell,
.score-table :deep(.score-actions-col .cell) {
  white-space: nowrap;
}
.score-actions {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding-left: 16px;
}
.action-divider {
  width: 1px;
  height: 14px;
  background: var(--vwh-border);
}
.score-toolbar {
  margin-bottom: 16px;
}
.score-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.filter-keyword {
  width: 220px;
}
.filter-select {
  width: 140px;
}
.score-value {
  font-weight: 600;
}
.score-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.summary-head {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  font-size: 14px;
}
</style>
