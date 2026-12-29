<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getOperationLogs } from '@/api/log'
import type { OperationLog } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'

const MODULES = ['任务', '作品', '文件', '评论', '分类标签', '评分', '公告', '角色']

const loading = ref(false)
const logs = ref<OperationLog[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  module: '',
  method: '' as '' | 'POST' | 'PUT' | 'DELETE',
  success: '' as '' | 'true' | 'false',
  dateRange: null as string[] | null,
})

function parseBool(value: '' | 'true' | 'false'): boolean | undefined {
  return value === '' ? undefined : value === 'true'
}

async function loadLogs(): Promise<void> {
  loading.value = true
  try {
    const res = await getOperationLogs({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      module: query.module || undefined,
      method: query.method || undefined,
      success: parseBool(query.success),
      startTime: query.dateRange?.[0] || undefined,
      endTime: query.dateRange?.[1] || undefined,
    })
    logs.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

function handleSearch(): void {
  query.pageNum = 1
  loadLogs()
}

function handleReset(): void {
  query.keyword = ''
  query.module = ''
  query.method = ''
  query.success = ''
  query.dateRange = null
  query.pageNum = 1
  loadLogs()
}

// ---------- 自适应每页行数 ----------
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
  wrap.style.setProperty('--op-log-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

// ---------- 参数详情弹窗 ----------
const detailVisible = ref(false)
const detail = ref<OperationLog | null>(null)

function handleDetail(row: OperationLog): void {
  detail.value = row
  detailVisible.value = true
}

onMounted(async () => {
  await nextTick()
  applyPageSize()
  loadLogs()
  if (tableWrap.value) {
    resizeObserver = new ResizeObserver(() => {
      if (applyPageSize()) loadLogs()
    })
    resizeObserver.observe(tableWrap.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <el-main class="op-log-main">
    <el-card class="op-log-card" shadow="never">
      <template #header>
        <div class="log-header">
          <span class="log-title">操作日志</span>
          <span class="log-total">共 {{ total }} 条</span>
        </div>
      </template>

      <div class="log-toolbar">
        <div class="log-filters">
          <el-input
            v-model="query.keyword"
            class="filter-keyword"
            placeholder="搜索操作人 / 动作 / URI"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="query.module" class="filter-module" @change="handleSearch">
            <el-option label="全部模块" value="" />
            <el-option v-for="m in MODULES" :key="m" :label="m" :value="m" />
          </el-select>
          <el-select v-model="query.method" class="filter-method" @change="handleSearch">
            <el-option label="全部方法" value="" />
            <el-option label="POST" value="POST" />
            <el-option label="PUT" value="PUT" />
            <el-option label="DELETE" value="DELETE" />
          </el-select>
          <el-select v-model="query.success" class="filter-result" @change="handleSearch">
            <el-option label="全部结果" value="" />
            <el-option label="成功" value="true" />
            <el-option label="失败" value="false" />
          </el-select>
          <el-date-picker
            v-model="query.dateRange"
            class="filter-range"
            type="datetimerange"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            @change="handleSearch"
            @clear="handleSearch"
          />
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <div ref="tableWrap" class="log-table">
        <el-table v-loading="loading" :data="logs" style="width: 100%">
          <el-table-column prop="id" label="ID" width="75" />
          <el-table-column label="操作人" min-width="130" show-overflow-tooltip>
            <template #default="{ row }">{{ row.realName }}（{{ row.username }}）</template>
          </el-table-column>
          <el-table-column prop="module" label="模块" width="90" />
          <el-table-column prop="action" label="动作" min-width="130" show-overflow-tooltip />
          <el-table-column label="方法" width="85" align="center">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ row.method }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="uri" label="URI" min-width="190" show-overflow-tooltip />
          <el-table-column label="结果" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.success ? 'success' : 'danger'" effect="plain" size="small">
                {{ row.success ? '成功' : '失败' }} · {{ row.code }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="httpStatus" label="HTTP" width="75" align="center" />
          <el-table-column label="耗时" width="85" align="center">
            <template #default="{ row }">{{ row.durationMs }} ms</template>
          </el-table-column>
          <el-table-column prop="ip" label="IP" width="130" />
          <el-table-column prop="createTime" label="发生时间" width="170" />
          <el-table-column label="详情" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleDetail(row)">参数</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="log-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadLogs"
      />
    </el-card>

    <!-- 参数与结果详情 -->
    <AppDialog v-model="detailVisible" title="操作日志详情" width="640px">
      <template v-if="detail">
        <el-descriptions :column="2" border size="small" class="detail-desc">
          <el-descriptions-item label="ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="操作人">
            {{ detail.realName }}（{{ detail.username }}）
          </el-descriptions-item>
          <el-descriptions-item label="模块">{{ detail.module }}</el-descriptions-item>
          <el-descriptions-item label="动作">{{ detail.action }}</el-descriptions-item>
          <el-descriptions-item label="请求方法">{{ detail.method }}</el-descriptions-item>
          <el-descriptions-item label="HTTP 状态">{{ detail.httpStatus }}</el-descriptions-item>
          <el-descriptions-item label="业务结果">
            {{ detail.success ? '成功' : '失败' }}（code={{ detail.code }}）
          </el-descriptions-item>
          <el-descriptions-item label="耗时">{{ detail.durationMs }} ms</el-descriptions-item>
          <el-descriptions-item label="IP">{{ detail.ip }}</el-descriptions-item>
          <el-descriptions-item label="发生时间">{{ detail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="URI" :span="2">{{ detail.uri }}</el-descriptions-item>
          <el-descriptions-item label="结果说明" :span="2">{{ detail.msg }}</el-descriptions-item>
        </el-descriptions>
        <div class="params-title">请求参数（已脱敏）</div>
        <pre class="params-pre">{{ detail.params ?? '（无参数）' }}</pre>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </AppDialog>
  </el-main>
</template>

<style scoped>
.op-log-main {
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.op-log-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.op-log-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.log-table {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}
.log-table :deep(th.el-table__cell) {
  height: 44px;
  padding-top: 0;
  padding-bottom: 0;
}
.log-table :deep(td.el-table__cell) {
  height: var(--op-log-row-height, 44px);
  padding-top: 0;
  padding-bottom: 0;
}
.log-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.log-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--vwh-text);
}
.log-total {
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.log-toolbar {
  margin-bottom: 16px;
}
.log-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.filter-keyword {
  width: 210px;
}
.filter-module {
  width: 125px;
}
.filter-method,
.filter-result {
  width: 115px;
}
.filter-range {
  width: 340px;
}
.log-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.detail-desc {
  margin-bottom: 16px;
}
.params-title {
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--vwh-text);
}
.params-pre {
  margin: 0;
  padding: 12px;
  max-height: 240px;
  overflow: auto;
  background: #f8fafc;
  border: 1px solid var(--vwh-border);
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
