<script setup lang="ts">
import {
  computed,
  nextTick,
  onBeforeUnmount,
  onMounted,
  reactive,
  ref,
} from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { ArrowDown, Paperclip, Plus, Search, Upload } from '@element-plus/icons-vue'
import {
  confirmNotice,
  createNotice,
  deleteNotice,
  getNoticeDetail,
  getNoticeReaders,
  getNotices,
  setNoticePinned,
  updateNotice,
  uploadNoticeAttachment,
} from '@/api/notice'
import { useNoticeStore } from '@/stores/notice'
import { useUserStore } from '@/stores/user'
import type { Notice, NoticeAttachment, NoticeReader } from '@/types'
import AppDialog from '@/components/common/AppDialog.vue'
import RichTextEditor from '@/components/common/RichTextEditor.vue'

const user = useUserStore()
const noticeStore = useNoticeStore()
const isAdmin = computed(() => user.role === 'admin')

const loading = ref(false)
const notices = ref<Notice[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  confirmed: '' as '' | 'true' | 'false',
  pinned: '' as '' | 'true' | 'false',
})

function parseBool(value: '' | 'true' | 'false'): boolean | undefined {
  return value === '' ? undefined : value === 'true'
}

async function loadNotices(): Promise<void> {
  loading.value = true
  try {
    const res = await getNotices({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      confirmed: parseBool(query.confirmed),
      pinned: parseBool(query.pinned),
    })
    notices.value = res.list
    total.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

function handleSearch(): void {
  query.pageNum = 1
  loadNotices()
}

function handleReset(): void {
  query.keyword = ''
  query.confirmed = ''
  query.pinned = ''
  query.pageNum = 1
  loadNotices()
}

// ---------- 自适应每页行数：让表格刚好填满卡片剩余高度 ----------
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
  wrap.style.setProperty('--notice-row-height', `${bodyHeight / size}px`)
  if (size === query.pageSize) return false
  query.pageSize = size
  query.pageNum = 1
  return true
}

// ---------- 详情弹窗 ----------
const detailVisible = ref(false)
const detail = ref<Notice | null>(null)

async function handleDetail(row: Notice): Promise<void> {
  try {
    detail.value = await getNoticeDetail(row.id)
    detailVisible.value = true
  } catch {
    // 拦截器已提示
  }
}

function downloadUrl(fileId: string): string {
  return `/api/files/download?fileId=${encodeURIComponent(fileId)}`
}

function formatSize(size: number): string {
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}

// ---------- 已读确认 ----------
async function handleConfirm(id: number): Promise<void> {
  try {
    await confirmNotice(id)
    ElMessage.success('已读确认成功')
    if (detail.value?.id === id) {
      detail.value.confirmed = true
      detail.value.readCount += 1
    }
    await noticeStore.refreshUnreadCount()
    await loadNotices()
  } catch {
    // 拦截器已提示
  }
}

// ---------- 置顶 / 删除 ----------
async function handleTogglePin(row: Notice): Promise<void> {
  try {
    await setNoticePinned(row.id, !row.isPinned)
    ElMessage.success(row.isPinned ? '已取消置顶' : '已置顶')
    await loadNotices()
  } catch {
    // 拦截器已提示
  }
}

async function handleDelete(row: Notice): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '删除公告', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    await deleteNotice(row.id)
    ElMessage.success('删除成功')
    if (notices.value.length === 1 && query.pageNum > 1) query.pageNum -= 1
    await noticeStore.refreshUnreadCount()
    await loadNotices()
  } catch {
    // 拦截器已提示
  }
}

// ---------- 发布 / 编辑弹窗（wangEditor-next 富文本） ----------
const formVisible = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const attachmentInputRef = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

const form = reactive({
  title: '',
  content: '',
  isPinned: false,
  attachments: [] as NoticeAttachment[],
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 200, message: '标题不能超过 200 字', trigger: 'blur' },
  ],
}

async function onAttachmentChange(event: Event): Promise<void> {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return
  uploading.value = true
  try {
    const att = await uploadNoticeAttachment(file, 'attachment')
    form.attachments.push(att)
    ElMessage.success('附件上传成功')
  } catch {
    // 拦截器已提示
  } finally {
    uploading.value = false
  }
}

function removeAttachment(index: number): void {
  form.attachments.splice(index, 1)
}

function resetForm(): void {
  form.title = ''
  form.content = ''
  form.isPinned = false
  form.attachments = []
  formRef.value?.clearValidate()
}

async function handleCreate(): Promise<void> {
  editingId.value = null
  resetForm()
  formVisible.value = true
}

async function handleEdit(row: Notice): Promise<void> {
  try {
    const detailData = await getNoticeDetail(row.id)
    editingId.value = row.id
    form.title = detailData.title
    form.content = detailData.content
    form.isPinned = detailData.isPinned
    form.attachments = [...detailData.attachments]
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
    return
  }
  const plainText = form.content.replace(/<[^>]*>/g, '').trim()
  if (!plainText && !form.content.includes('<img')) {
    ElMessage.warning('请输入公告正文')
    return
  }
  submitting.value = true
  try {
    const payload = {
      title: form.title.trim(),
      content: form.content,
      isPinned: form.isPinned,
      attachments: form.attachments,
    }
    if (editingId.value === null) {
      await createNotice(payload)
      ElMessage.success('公告发布成功')
      query.pageNum = 1
    } else {
      await updateNotice(editingId.value, payload)
      ElMessage.success('公告修改成功')
    }
    formVisible.value = false
    await noticeStore.refreshUnreadCount()
    await loadNotices()
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

// ---------- 确认名单弹窗（admin） ----------
const readerVisible = ref(false)
const readerLoading = ref(false)
const readerNotice = ref<Notice | null>(null)
const readers = ref<NoticeReader[]>([])
const readerTotal = ref(0)
const readerQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  confirmed: '' as '' | 'true' | 'false',
})

async function loadReaders(): Promise<void> {
  if (!readerNotice.value) return
  readerLoading.value = true
  try {
    const res = await getNoticeReaders(readerNotice.value.id, {
      pageNum: readerQuery.pageNum,
      pageSize: readerQuery.pageSize,
      confirmed: parseBool(readerQuery.confirmed),
    })
    readers.value = res.list
    readerTotal.value = res.total
  } catch {
    // 拦截器已提示
  } finally {
    readerLoading.value = false
  }
}

async function handleReaders(row: Notice): Promise<void> {
  readerNotice.value = row
  readerQuery.pageNum = 1
  readerQuery.confirmed = ''
  readerVisible.value = true
  await loadReaders()
}

function handleReaderFilter(): void {
  readerQuery.pageNum = 1
  loadReaders()
}

// ---------- 更多操作下拉 ----------
function handleMoreCommand(command: unknown): void {
  const cmd = command as { action: 'confirm' | 'pin' | 'edit' | 'readers' | 'delete'; row: Notice }
  if (!cmd?.row) return
  if (cmd.action === 'confirm') void handleConfirm(cmd.row.id)
  else if (cmd.action === 'pin') void handleTogglePin(cmd.row)
  else if (cmd.action === 'edit') void handleEdit(cmd.row)
  else if (cmd.action === 'readers') void handleReaders(cmd.row)
  else if (cmd.action === 'delete') void handleDelete(cmd.row)
}

onMounted(async () => {
  await nextTick()
  applyPageSize()
  loadNotices()
  void noticeStore.refreshUnreadCount()
  if (tableWrap.value) {
    resizeObserver = new ResizeObserver(() => {
      if (applyPageSize()) loadNotices()
    })
    resizeObserver.observe(tableWrap.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
})
</script>

<template>
  <el-main class="notice-main">
    <el-card class="notice-card" shadow="never">
      <div class="notice-toolbar">
        <div class="notice-filters">
          <el-input
            v-model="query.keyword"
            class="filter-keyword"
            placeholder="搜索公告标题"
            clearable
            @change="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select
            v-model="query.confirmed"
            class="filter-select"
            @change="handleSearch"
          >
            <el-option label="全部确认状态" value="" />
            <el-option label="已确认" value="true" />
            <el-option label="未确认" value="false" />
          </el-select>
          <el-select
            v-model="query.pinned"
            class="filter-select"
            @change="handleSearch"
          >
            <el-option label="全部置顶状态" value="" />
            <el-option label="仅看置顶" value="true" />
            <el-option label="非置顶" value="false" />
          </el-select>
          <el-button @click="handleReset">重置</el-button>
        </div>
        <el-button v-if="isAdmin" type="primary" :icon="Plus" @click="handleCreate">
          发布公告
        </el-button>
      </div>

      <div ref="tableWrap" class="notice-table">
        <el-table v-loading="loading" :data="notices" style="width: 100%">
          <el-table-column label="标题" min-width="220" show-overflow-tooltip>
            <template #default="{ row }">
              <el-tag v-if="row.isPinned" type="danger" effect="plain" size="small" class="pin-tag">
                置顶
              </el-tag>
              <el-button link type="primary" @click="handleDetail(row)">{{ row.title }}</el-button>
            </template>
          </el-table-column>
          <el-table-column prop="creatorName" label="发布人" width="100" />
          <el-table-column label="确认进度" width="110" align="center">
            <template #default="{ row }">
              {{ row.readCount }} / {{ row.totalUserCount }}
            </template>
          </el-table-column>
          <el-table-column label="我的确认" width="130" align="center">
            <template #default="{ row }">
              <el-tag :type="row.confirmed ? 'success' : 'info'" effect="plain" size="small">
                {{ row.confirmed ? '已确认' : '未确认' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="附件" width="80" align="center">
            <template #default="{ row }">
              <span v-if="row.attachments.length">
                <el-icon><Paperclip /></el-icon> {{ row.attachments.length }}
              </span>
              <span v-else class="cell-muted">—</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="发布时间" width="170" />
          <el-table-column
            label="操作"
            width="160"
            align="left"
            fixed="right"
            class-name="notice-actions-col"
          >
            <template #default="{ row }">
              <div class="notice-actions">
                <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
                <span class="notice-action-divider" aria-hidden="true"></span>
                <el-dropdown @command="handleMoreCommand">
                  <el-button link type="primary">
                    更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item
                        v-if="!row.confirmed"
                        :command="{ action: 'confirm', row }"
                      >
                        已读确认
                      </el-dropdown-item>
                      <template v-if="isAdmin">
                        <el-dropdown-item
                          :command="{ action: 'pin', row }"
                          :divided="!row.confirmed"
                        >
                          {{ row.isPinned ? '取消置顶' : '置顶' }}
                        </el-dropdown-item>
                        <el-dropdown-item :command="{ action: 'edit', row }">编辑</el-dropdown-item>
                        <el-dropdown-item :command="{ action: 'readers', row }">
                          确认名单
                        </el-dropdown-item>
                        <el-dropdown-item :command="{ action: 'delete', row }" divided>
                          删除
                        </el-dropdown-item>
                      </template>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-pagination
        v-model:current-page="query.pageNum"
        class="notice-pagination"
        :total="total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadNotices"
      />
    </el-card>

    <!-- 公告详情 -->
    <AppDialog v-model="detailVisible" title="公告详情" width="680px">
      <template v-if="detail">
        <div class="detail-meta">
          <el-tag v-if="detail.isPinned" type="danger" effect="plain" size="small">置顶</el-tag>
          <span>发布人：{{ detail.creatorName }}</span>
          <span class="detail-meta-sep" aria-hidden="true"></span>
          <span>发布时间：{{ detail.createTime }}</span>
          <span class="detail-meta-sep" aria-hidden="true"></span>
          <span>确认：{{ detail.readCount }} / {{ detail.totalUserCount }}</span>
        </div>
        <div class="detail-rich" v-html="detail.content" />
        <div v-if="detail.attachments.length" class="detail-attachments">
          <div class="detail-attachments-title">附件（{{ detail.attachments.length }}）</div>
          <a
            v-for="att in detail.attachments"
            :key="att.fileId"
            class="attachment-link"
            :href="downloadUrl(att.fileId)"
            target="_blank"
            rel="noopener"
          >
            <el-icon><Paperclip /></el-icon>
            <span>{{ att.fileName }}</span>
            <span class="attachment-size">{{ formatSize(att.size) }}</span>
          </a>
        </div>
        <div v-if="detail.confirmTime" class="detail-confirm-time">
          我的确认时间：{{ detail.confirmTime }}
        </div>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="detail && !detail.confirmed"
          type="primary"
          @click="handleConfirm(detail.id)"
        >
          已读确认
        </el-button>
      </template>
    </AppDialog>

    <!-- 发布 / 编辑公告 -->
    <AppDialog
      v-model="formVisible"
      :title="editingId === null ? '发布公告' : '编辑公告'"
      width="720px"
      destroy-on-close
    >
      <el-form ref="formRef" class="notice-form" :model="form" :rules="rules" label-width="92px">
        <el-form-item label="公告标题" prop="title">
          <el-input
            v-model="form.title"
            maxlength="200"
            show-word-limit
            placeholder="请输入公告标题"
          />
        </el-form-item>
        <el-form-item label="公告正文">
          <RichTextEditor v-model="form.content" :height="260" />
        </el-form-item>
        <el-form-item label="置顶">
          <div class="pin-field">
            <el-switch v-model="form.isPinned" />
            <div class="form-hint">置顶公告按发布时间倒序排在最前，允许多条同时置顶</div>
          </div>
        </el-form-item>
        <el-form-item label="附件">
          <div class="attachment-editor">
            <el-button :loading="uploading" @click="attachmentInputRef?.click()">
              <el-icon><Upload /></el-icon> 上传附件
            </el-button>
            <input
              ref="attachmentInputRef"
              type="file"
              hidden
              @change="onAttachmentChange"
            />
            <div v-for="(att, idx) in form.attachments" :key="att.fileId" class="attachment-chip">
              <span>{{ att.fileName }}</span>
              <el-button link type="danger" @click="removeAttachment(idx)">移除</el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </AppDialog>

    <!-- 确认名单 -->
    <AppDialog v-model="readerVisible" :title="`确认名单 · ${readerNotice?.title ?? ''}`" width="680px">
      <div class="reader-filters">
        <el-select v-model="readerQuery.confirmed" class="filter-select" @change="handleReaderFilter">
          <el-option label="全部人员" value="" />
          <el-option label="已确认" value="true" />
          <el-option label="未确认" value="false" />
        </el-select>
      </div>
      <el-table v-loading="readerLoading" :data="readers" style="width: 100%">
        <el-table-column prop="userId" label="用户 ID" width="90" />
        <el-table-column prop="username" label="账号" min-width="130" />
        <el-table-column prop="realName" label="姓名" min-width="100" />
        <el-table-column label="确认状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.confirmed ? 'success' : 'info'" effect="plain" size="small">
              {{ row.confirmed ? '已确认' : '未确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="确认时间" min-width="170">
          <template #default="{ row }">{{ row.confirmTime ?? '—' }}</template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="readerQuery.pageNum"
        class="reader-pagination"
        :total="readerTotal"
        layout="total, prev, pager, next"
        @current-change="loadReaders"
      />
    </AppDialog>
  </el-main>
</template>

<style scoped>
.notice-main {
  padding: 0;
  display: flex;
  flex-direction: column;
}
.notice-card {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  border-radius: 0;
}
.notice-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.notice-table {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}
.notice-table :deep(th.el-table__cell) {
  height: 44px;
  padding-top: 0;
  padding-bottom: 0;
}
.notice-table :deep(td.el-table__cell) {
  height: var(--notice-row-height, 52px);
  padding-top: 0;
  padding-bottom: 0;
}
/* 操作列：统一「详情 | 更多」两段式，左对齐固定位置，不随行状态跳动 */
.notice-table :deep(.notice-actions-col .cell) {
  display: flex;
  align-items: center;
  padding-left: 16px;
  padding-right: 8px;
  white-space: nowrap;
}
.notice-actions {
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
}
.notice-action-divider {
  width: 1px;
  height: 12px;
  margin: 0 10px;
  background-color: var(--vwh-border);
}
.notice-actions :deep(.el-dropdown) {
  margin-left: 0;
}
.notice-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
.notice-filters {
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
.notice-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.cell-muted {
  color: var(--vwh-text-placeholder);
}
.pin-tag {
  margin-right: 6px;
}

/* 详情：浅底元信息条 + 独立正文 + 卡片化附件列表 + 弱化确认时间 */
.detail-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  margin-bottom: 20px;
  background: var(--vwh-bg);
  border-left: 3px solid var(--vwh-primary);
  font-size: 12px;
  color: var(--vwh-text-secondary);
}
.detail-meta-sep {
  width: 1px;
  height: 12px;
  background: var(--vwh-border);
}
.detail-rich {
  padding: 0 2px 4px;
  line-height: 1.8;
  font-size: 14px;
  color: var(--vwh-text);
  word-break: break-word;
}
.detail-rich :deep(img) {
  max-width: 100%;
  height: auto;
}
.detail-attachments {
  margin-top: 20px;
  padding: 14px;
  background: var(--vwh-bg);
}
.detail-attachments-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--vwh-text);
  margin-bottom: 10px;
}
.attachment-link {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  margin-top: 6px;
  background: var(--vwh-surface);
  border: 1px solid var(--vwh-border);
  color: var(--vwh-primary);
  text-decoration: none;
  font-size: 13px;
}
.attachment-link:first-of-type {
  margin-top: 0;
}
.attachment-link:hover {
  background: var(--vwh-primary-lightest);
  border-color: var(--vwh-primary-lighter);
}
.attachment-size {
  margin-left: auto;
  font-size: 12px;
  color: var(--vwh-text-secondary);
}
.detail-confirm-time {
  margin-top: 16px;
  padding-top: 10px;
  border-top: 1px dashed var(--vwh-border);
  font-size: 12px;
  color: var(--vwh-text-placeholder);
}

/* 发布/编辑弹窗表单：标签不换行，置顶说明另起一行并弱化显示 */
.notice-form :deep(.el-form-item__label) {
  white-space: nowrap;
}
.pin-field {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
}
.form-hint {
  font-size: 12px;
  line-height: 1.5;
  color: var(--vwh-text-placeholder);
}
.attachment-editor {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}
.attachment-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 3px 8px;
  background: var(--vwh-primary-lightest);
  font-size: 13px;
}

/* 确认名单 */
.reader-filters {
  margin-bottom: 12px;
}
.reader-pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
