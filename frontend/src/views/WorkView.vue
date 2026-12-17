<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Search, Star, View } from '@element-plus/icons-vue'
import {
  deleteWork, getCategories, getTags, getWorks, likeWork, unlikeWork,
} from '@/api'
import { useUserStore } from '@/stores/user'
import type { Category, Work, WorkStatus } from '@/types'

const router = useRouter()
const user = useUserStore()
const isAdmin = computed(() => user.role === 'admin')

const loading = ref(false)
const works = ref<Work[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: '' as WorkStatus | '',
  categoryId: 0,
  tagId: 0,
  sort: 'createTime-desc',
})

// 四态标签的文案与颜色
const statusMeta: Record<WorkStatus, { label: string; type: string }> = {
  pending: { label: '待审核', type: 'warning' },
  passed: { label: '已通过', type: 'success' },
  excellent: { label: '优秀', type: 'primary' },
  offline: { label: '已下架', type: 'info' },
}

function statusMetaOf(status: WorkStatus) {
  return statusMeta[status]
}

// 筛选下拉的数据源
const categoryOptions = ref<{ id: number; name: string }[]>([])
const tagOptions = ref<{ id: number; name: string }[]>([])
const categoryNames = ref(new Map<number, string>())

async function loadOptions(): Promise<void> {
  try {
    const tree = await getCategories()
    const flat: { id: number; name: string }[] = []
    const walk = (list: Category[]): void => {
      list.forEach((c) => {
        flat.push({ id: c.id, name: c.name })
        categoryNames.value.set(c.id, c.name)
        walk(c.children)
      })
    }
    walk(tree)
    categoryOptions.value = flat
    tagOptions.value = await getTags()
  } catch {
    // 拦截器已提示
  }
}

async function loadWorks(): Promise<void> {
  loading.value = true
  try {
    const [sortBy, sortOrder] = query.sort.split('-') as [
      'createTime' | 'viewCount' | 'likeCount' | 'avgScore', 'asc' | 'desc'
    ]
    const res = await getWorks({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      status: query.status || undefined,
      categoryId: query.categoryId || undefined,
      tagIds: query.tagId ? String(query.tagId) : undefined,
      sortBy,
      sortOrder,
    })
    works.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已提示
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
  query.categoryId = 0
  query.tagId = 0
  query.sort = 'createTime-desc'
  query.pageNum = 1
  loadWorks()
}

// 点赞：先调接口，成功后乐观更新当前行，不重新拉整页
async function handleLike(work: Work): Promise<void> {
  try {
    if (work.liked) {
      await unlikeWork(work.id)
      work.liked = false
      work.likeCount = Math.max(0, work.likeCount - 1)
    } else {
      await likeWork(work.id)
      work.liked = true
      work.likeCount += 1
    }
  } catch {
    // 拦截器已提示，失败时本地不变
  }
}

function openDetail(work: Work): void {
  router.push({ name: 'work-detail', params: { id: work.id } })
}

async function handleDelete(work: Work): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除作品「${work.title}」吗？`, '删除作品', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteWork(work.id)
    ElMessage.success('删除成功')
    if (works.value.length === 1 && query.pageNum > 1) query.pageNum -= 1
    await loadWorks()
  } catch {
    // 拦截器已提示
  }
}

// ---------- 自适应每页行数 ----------
const tableWrap = ref<HTMLElement | null>(null)
const MIN_ROW_HEIGHT = 52
let resizeObserver: ResizeObserver | null = null

function applyPageSize(): boolean {
  const wrap = tableWrap.value
  if (!wrap) return false
  const headerHeight =
    wrap.querySelector<HTMLElement>('.el-table__header-wrapper')?.offsetHeight ?? MIN_ROW_HEIGHT
  const bodyHeight = wrap.clientHeight - headerHeight
  if (bodyHeight <= 0) return false
  const size = Math.max(1, Math.floor(bodyHeight / MIN_ROW_HEIGHT))
  wrap.style.setProperty('--work-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

onMounted(async () => {
  await loadOptions()
  await nextTick()
  applyPageSize()
  await loadWorks()
  resizeObserver = new ResizeObserver(() => {
    if (applyPageSize()) loadWorks()
  })
  if (tableWrap.value) resizeObserver.observe(tableWrap.value)
})

onBeforeUnmount(() => resizeObserver?.disconnect())
</script>

<template>
  <el-main class="work-main">
    <el-card class="work-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">作品列表</span>
          <span class="card-total">共 {{ total }} 件</span>
        </div>
      </template>

      <div class="work-toolbar">
        <div class="work-filters">
          <el-input
            v-model="query.keyword"
            class="filter-keyword"
            placeholder="搜索作品标题"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="query.status" class="filter-status" placeholder="全部状态" clearable @change="handleSearch">
            <el-option v-if="isAdmin" label="待审核" value="pending" />
            <el-option label="已通过" value="passed" />
            <el-option label="优秀" value="excellent" />
            <el-option v-if="isAdmin" label="已下架" value="offline" />
          </el-select>
          <el-select v-model="query.categoryId" class="filter-category" @change="handleSearch">
            <el-option label="全部分类" :value="0" />
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-select v-model="query.tagId" class="filter-tag" @change="handleSearch">
            <el-option label="全部标签" :value="0" />
            <el-option v-for="t in tagOptions" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
          <el-select v-model="query.sort" class="filter-sort" @change="handleSearch">
            <el-option label="最新创建" value="createTime-desc" />
            <el-option label="最早创建" value="createTime-asc" />
            <el-option label="浏览最多" value="viewCount-desc" />
            <el-option label="点赞最多" value="likeCount-desc" />
            <el-option label="评分最高" value="avgScore-desc" />
          </el-select>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <div ref="tableWrap" class="work-table">
        <el-table v-loading="loading" :data="works" style="width: 100%">
          <el-table-column label="作品标题" min-width="180">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)">{{ row.title }}</el-button>
            </template>
          </el-table-column>
          <el-table-column label="学生" width="100">
            <template #default="{ row }">{{ row.studentName }}</template>
          </el-table-column>
          <el-table-column label="分类" width="120">
            <template #default="{ row }">{{ categoryNames.get(row.categoryId) ?? '未分类' }}</template>
          </el-table-column>
          <el-table-column label="标签" min-width="140">
            <template #default="{ row }">
              <el-tag v-for="tag in row.tags.slice(0, 2)" :key="tag.id" size="small" effect="plain" class="tag-item">
                {{ tag.name }}
              </el-tag>
              <span v-if="row.tags.length > 2" class="tag-more">+{{ row.tags.length - 2 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusMetaOf(row.status).type" effect="plain">
                {{ statusMetaOf(row.status).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="评分" width="100" align="center">
            <template #default="{ row }">
              <span v-if="row.avgScore > 0" class="score">{{ row.avgScore.toFixed(1) }}</span>
              <span v-else class="muted">暂无</span>
            </template>
          </el-table-column>
          <el-table-column label="浏览" width="90" align="center">
            <template #default="{ row }">
              <span class="metric"><el-icon><View /></el-icon>{{ row.viewCount }}</span>
            </template>
          </el-table-column>
          <el-table-column label="点赞" width="90" align="center">
            <template #default="{ row }">
              <button class="like-btn" :class="{ liked: row.liked }" @click="handleLike(row)">
                <el-icon><Star /></el-icon>{{ row.likeCount }}
              </button>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="170">
            <template #default="{ row }">{{ row.createTime }}</template>
          </el-table-column>
          <el-table-column v-if="isAdmin" label="操作" width="90" align="center">
            <template #default="{ row }">
              <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="work-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadWorks"
      />
    </el-card>
  </el-main>
</template>

<style scoped>
.work-main { padding: 24px; display: flex; flex-direction: column; }
.work-card { flex: 1; min-height: 0; display: flex; flex-direction: column; border-radius: 0; }
.work-card :deep(.el-card__body) { flex: 1; min-height: 0; display: flex; flex-direction: column; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 600; color: var(--vwh-text); }
.card-total { font-size: 13px; color: var(--vwh-text-secondary); }
.work-toolbar { margin-bottom: 16px; flex-shrink: 0; }
.work-filters { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; }
.filter-keyword { width: 200px; }
.filter-status { width: 120px; }
.filter-category { width: 130px; }
.filter-tag { width: 120px; }
.filter-sort { width: 130px; }
.work-table { flex: 1; min-height: 0; overflow: auto; }
.work-table :deep(td.el-table__cell) { height: var(--work-row-height); }
.tag-item { margin-right: 4px; }
.tag-more { font-size: 12px; color: var(--vwh-text-secondary); }
.score { color: var(--el-color-primary); font-weight: 600; }
.muted { color: var(--vwh-text-secondary); font-size: 12px; }
.metric { display: inline-flex; align-items: center; gap: 4px; color: var(--vwh-text-secondary); }
.like-btn {
  display: inline-flex; align-items: center; gap: 4px;
  border: none; background: none; cursor: pointer;
  color: var(--vwh-text-secondary); font-size: 13px; padding: 4px;
}
.like-btn.liked { color: var(--el-color-danger); }
.work-pagination { display: flex; justify-content: center; margin-top: 16px; flex-shrink: 0; }
</style>
