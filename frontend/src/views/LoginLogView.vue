<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getLoginLogs } from '@/api/log'
import type { LoginLog } from '@/types'

const loading = ref(false)
const logs = ref<LoginLog[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  type: '' as '' | 'login' | 'logout',
  success: '' as '' | 'true' | 'false',
  dateRange: null as string[] | null,
})

function parseBool(value: '' | 'true' | 'false'): boolean | undefined {
  return value === '' ? undefined : value === 'true'
}

async function loadLogs(): Promise<void> {
  loading.value = true
  try {
    const res = await getLoginLogs({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      type: query.type || undefined,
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
  query.type = ''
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
  wrap.style.setProperty('--login-log-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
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
  <el-main class="login-log-main">
    <el-card class="login-log-card" shadow="never">
      <template #header>
        <div class="log-header">
          <span class="log-title">登录日志</span>
          <span class="log-total">共 {{ total }} 条</span>
        </div>
      </template>

      <div class="log-toolbar">
        <div class="log-filters">
          <el-input
            v-model="query.keyword"
            class="filter-keyword"
            placeholder="搜索账号 / 姓名"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="query.type" class="filter-select" @change="handleSearch">
            <el-option label="全部类型" value="" />
            <el-option label="登录" value="login" />
            <el-option label="退出" value="logout" />
          </el-select>
          <el-select v-model="query.success" class="filter-select" @change="handleSearch">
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
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="类型" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.type === 'login' ? 'primary' : 'info'" effect="plain" size="small">
                {{ row.type === 'login' ? '登录' : '退出' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="账号" min-width="140" />
          <el-table-column label="姓名" min-width="100">
            <template #default="{ row }">{{ row.realName ?? '—' }}</template>
          </el-table-column>
          <el-table-column label="角色" width="90" align="center">
            <template #default="{ row }">
              {{ row.role === 'admin' ? '管理员' : row.role === 'student' ? '学生' : '—' }}
            </template>
          </el-table-column>
          <el-table-column label="结果" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.success ? 'success' : 'danger'" effect="plain" size="small">
                {{ row.success ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="msg" label="说明" min-width="180" show-overflow-tooltip />
          <el-table-column prop="ip" label="IP" width="140" />
          <el-table-column prop="createTime" label="发生时间" width="170" />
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
  </el-main>
</template>

<style scoped>
.login-log-main {
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.login-log-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.login-log-card :deep(.el-card__body) {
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
  height: var(--login-log-row-height, 44px);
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
  width: 200px;
}
.filter-select {
  width: 120px;
}
.filter-range {
  width: 360px;
}
.log-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
