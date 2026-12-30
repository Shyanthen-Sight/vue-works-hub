<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getResources } from '@/api/resource'
import type { ResourceItem, ResourceType } from '@/types'

const loading = ref(false)
const items = ref<ResourceItem[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  type: '' as '' | ResourceType,
  keyword: '',
})

const typeOptions: { label: string; value: ResourceType }[] = [
  { label: '文档', value: 'document' },
  { label: '图片', value: 'image' },
  { label: '视频', value: 'video' },
  { label: '压缩包', value: 'archive' },
  { label: '其他', value: 'other' },
]

const typeLabel: Record<ResourceType, string> = {
  document: '文档',
  image: '图片',
  video: '视频',
  archive: '压缩包',
  other: '其他',
}

function formatSize(size: number): string {
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}

async function loadResources(): Promise<void> {
  loading.value = true
  try {
    const res = await getResources({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      type: query.type || undefined,
      keyword: query.keyword.trim() || undefined,
    })
    items.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

function handleSearch(): void {
  query.pageNum = 1
  loadResources()
}

function handleReset(): void {
  query.type = ''
  query.keyword = ''
  query.pageNum = 1
  loadResources()
}

// 自适应每页行数，与日志/公告页保持一致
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
  wrap.style.setProperty('--resource-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

onMounted(async () => {
  await nextTick()
  applyPageSize()
  loadResources()
  if (tableWrap.value) {
    resizeObserver = new ResizeObserver(() => {
      if (applyPageSize()) loadResources()
    })
    resizeObserver.observe(tableWrap.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <el-main class="resource-main">
    <el-card class="resource-card" shadow="never">
      <div class="resource-toolbar">
        <el-select v-model="query.type" class="filter-select" @change="handleSearch">
          <el-option label="全部类型" value="" />
          <el-option v-for="opt in typeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
        <el-input
          v-model="query.keyword"
          class="filter-keyword"
          placeholder="搜索资源名称 / 说明"
          clearable
          @change="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <div ref="tableWrap" class="resource-table">
        <el-table v-loading="loading" :data="items" style="width: 100%" empty-text="暂无资源">
          <el-table-column prop="name" label="资源名称" min-width="200" show-overflow-tooltip />
          <el-table-column label="类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag effect="plain" size="small">{{ typeLabel[row.type as ResourceType] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="大小" width="110" align="center">
            <template #default="{ row }">{{ formatSize(row.size) }}</template>
          </el-table-column>
          <el-table-column prop="description" label="说明" min-width="180" show-overflow-tooltip />
          <el-table-column prop="updatedAt" label="更新时间" width="170" />
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-link type="primary" :href="row.url" target="_blank" rel="noopener">
                访问
              </el-link>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="resource-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadResources"
      />
    </el-card>
  </el-main>
</template>

<style scoped>
.resource-main {
  padding: 0;
  display: flex;
  flex-direction: column;
}
.resource-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.resource-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.resource-table {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}
.resource-table :deep(th.el-table__cell) {
  height: 44px;
  padding-top: 0;
  padding-bottom: 0;
}
.resource-table :deep(td.el-table__cell) {
  height: var(--resource-row-height, 44px);
  padding-top: 0;
  padding-bottom: 0;
}
.resource-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
.filter-select {
  width: 140px;
}
.filter-keyword {
  width: 220px;
}
.resource-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
