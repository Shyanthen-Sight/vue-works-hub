<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getUsers, updateUserRole } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { Role, UserItem } from '@/types'

const user = useUserStore()
const currentUserId = computed(() => user.userId)

const loading = ref(false)
const users = ref<UserItem[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  role: '' as '' | Role,
})

async function loadUsers(): Promise<void> {
  loading.value = true
  try {
    const res = await getUsers({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      role: query.role || undefined,
    })
    users.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

function handleSearch(): void {
  query.pageNum = 1
  loadUsers()
}

function handleReset(): void {
  query.keyword = ''
  query.role = ''
  query.pageNum = 1
  loadUsers()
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
  wrap.style.setProperty('--role-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

// ---------- 角色变更 ----------
const updatingId = ref<number | null>(null)

async function handleChangeRole(row: UserItem): Promise<void> {
  if (row.id === currentUserId.value) return
  const nextRole: Role = row.role === 'admin' ? 'student' : 'admin'
  const action = nextRole === 'admin' ? '授予管理员' : '撤销管理员'
  try {
    await ElMessageBox.confirm(
      `确定${action}「${row.realName}（${row.username}）」吗？角色变更后该用户需重新登录才会生效。`,
      action,
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      },
    )
  } catch {
    return
  }
  updatingId.value = row.id
  try {
    await updateUserRole(row.id, nextRole)
    ElMessage.success('角色已更新，该用户需重新登录生效')
    await loadUsers()
  } catch {
    // 拦截器已提示：不能改自己 / 至少保留一名管理员 / 非法角色
  } finally {
    updatingId.value = null
  }
}

onMounted(async () => {
  await nextTick()
  applyPageSize()
  loadUsers()
  if (tableWrap.value) {
    resizeObserver = new ResizeObserver(() => {
      if (applyPageSize()) loadUsers()
    })
    resizeObserver.observe(tableWrap.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <el-main class="role-main">
    <el-card class="role-card" shadow="never">
      <template #header>
        <div class="role-header">
          <span class="role-title">角色管理</span>
          <span class="role-total">共 {{ total }} 位用户</span>
        </div>
      </template>

      <div class="role-toolbar">
        <div class="role-filters">
          <el-input
            v-model="query.keyword"
            class="filter-keyword"
            placeholder="搜索学号 / 姓名"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select
            v-model="query.role"
            class="filter-role"
            @change="handleSearch"
          >
            <el-option label="全部角色" value="" />
            <el-option label="管理员" value="admin" />
            <el-option label="学生" value="student" />
          </el-select>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <div ref="tableWrap" class="role-table">
        <el-table v-loading="loading" :data="users" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="学号 / 账号" min-width="150" />
          <el-table-column prop="realName" label="姓名" min-width="110" />
          <el-table-column label="角色" width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="row.role === 'admin' ? 'danger' : 'info'" effect="plain" size="small">
                {{ row.role === 'admin' ? '管理员' : '学生' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="注册时间" min-width="180" />
          <el-table-column label="操作" width="150" align="center" fixed="right">
            <template #default="{ row }">
              <el-tooltip
                v-if="row.id === currentUserId"
                content="不能修改自己的角色"
                placement="top"
              >
                <span class="disabled-action">不可操作</span>
              </el-tooltip>
              <el-button
                v-else
                link
                :type="row.role === 'admin' ? 'danger' : 'primary'"
                :loading="updatingId === row.id"
                @click="handleChangeRole(row)"
              >
                {{ row.role === 'admin' ? '撤销管理员' : '授予管理员' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="role-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadUsers"
      />
    </el-card>
  </el-main>
</template>

<style scoped>
.role-main {
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.role-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.role-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.role-table {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}
.role-table :deep(th.el-table__cell) {
  height: 44px;
  padding-top: 0;
  padding-bottom: 0;
}
.role-table :deep(td.el-table__cell) {
  height: var(--role-row-height, 44px);
  padding-top: 0;
  padding-bottom: 0;
}
.role-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.role-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--vwh-text);
}
.role-total {
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.role-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
.role-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.filter-keyword {
  width: 220px;
}
.filter-role {
  width: 140px;
}
.role-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.disabled-action {
  font-size: 13px;
  color: var(--vwh-text-placeholder);
  cursor: not-allowed;
}
</style>
