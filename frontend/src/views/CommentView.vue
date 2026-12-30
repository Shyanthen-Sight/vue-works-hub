<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createComment, deleteComment, getComments } from '@/api/comment'
import { getWorks } from '@/api/work'
import { useUserStore } from '@/stores/user'
import type { Comment, Work } from '@/types'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'admin')

const loading = ref(false)
const comments = ref<Comment[]>([])
const total = ref(0)
const works = ref<Work[]>([])

const query = reactive({
  workId: null as number | null,
  pageNum: 1,
  pageSize: 10,
})

const dialogVisible = ref(false)
const submitting = ref(false)
const form = reactive({ workId: null as number | null, content: '' })

async function loadWorks(): Promise<void> {
  try {
    const res = await getWorks({ pageNum: 1, pageSize: 100 })
    works.value = res.list
    if (works.value.length && query.workId === null) {
      query.workId = works.value[0].id
      form.workId = works.value[0].id
    }
  } catch {
    // 拦截器已弹错误提示
  }
}

async function loadComments(): Promise<void> {
  if (query.workId === null) {
    comments.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
    const res = await getComments({
      workId: query.workId,
      pageNum: query.pageNum,
      pageSize: query.pageSize,
    })
    comments.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

function handleWorkChange(): void {
  query.pageNum = 1
  loadComments()
}

function openCreate(): void {
  form.workId = query.workId
  form.content = ''
  dialogVisible.value = true
}

async function handleSubmit(): Promise<void> {
  if (!form.workId || !form.content.trim()) {
    ElMessage.warning('请选择作品并填写评论内容')
    return
  }
  submitting.value = true
  try {
    await createComment({ workId: form.workId, content: form.content.trim() })
    ElMessage.success('评论发表成功')
    dialogVisible.value = false
    query.workId = form.workId
    query.pageNum = 1
    await loadComments()
  } catch {
    // 拦截器已弹错误提示
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: Comment): Promise<void> {
  try {
    await ElMessageBox.confirm(`确认删除「${row.username}」的这条评论吗？`, '删除评论', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    await deleteComment(row.id)
    ElMessage.success('评论已删除')
    await loadComments()
  } catch {
    // 拦截器已弹错误提示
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
  wrap.style.setProperty('--comment-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

onMounted(async () => {
  await loadWorks()
  await nextTick()
  applyPageSize()
  await loadComments()
  if (tableWrap.value) {
    resizeObserver = new ResizeObserver(() => {
      if (applyPageSize()) loadComments()
    })
    resizeObserver.observe(tableWrap.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <el-main class="comment-main">
    <el-card class="comment-card" shadow="never">
      <div class="comment-toolbar">
        <el-select
          v-model="query.workId"
          class="filter-work"
          placeholder="选择作品"
          filterable
          @change="handleWorkChange"
        >
          <el-option
            v-for="work in works"
            :key="work.id"
            :label="`#${work.id} ${work.title}`"
            :value="work.id"
          />
        </el-select>
        <el-button type="primary" @click="openCreate">发表评论</el-button>
      </div>

      <div ref="tableWrap" class="comment-table">
        <el-table v-loading="loading" :data="comments" style="width: 100%" empty-text="该作品暂无评论">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="评论人账号" min-width="150" />
          <el-table-column prop="content" label="评论内容" min-width="260" show-overflow-tooltip />
          <el-table-column prop="createTime" label="发表时间" width="170" />
          <el-table-column v-if="isAdmin" label="操作" width="100" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="comment-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadComments"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="发表评论" width="480px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="作品">
          <el-select v-model="form.workId" placeholder="选择作品" filterable style="width: 100%">
            <el-option
              v-for="work in works"
              :key="work.id"
              :label="`#${work.id} ${work.title}`"
              :value="work.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="评论内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="写下对作品的看法"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">发表</el-button>
      </template>
    </el-dialog>
  </el-main>
</template>

<style scoped>
.comment-main {
  padding: 0;
  display: flex;
  flex-direction: column;
}
.comment-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.comment-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.comment-table {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}
.comment-table :deep(th.el-table__cell) {
  height: 44px;
  padding-top: 0;
  padding-bottom: 0;
}
.comment-table :deep(td.el-table__cell) {
  height: var(--comment-row-height, 44px);
  padding-top: 0;
  padding-bottom: 0;
}
.comment-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.filter-work {
  width: 300px;
}
.comment-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
