<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Download, Star, View } from '@element-plus/icons-vue'
import { createComment, deleteComment, getComments } from '@/api/comment'
import { downloadFile } from '@/api/file'
import { getScoreSummary } from '@/api/score'
import { getWorkDetail, likeWork, reportWorkView, unlikeWork } from '@/api/work'
import { useUserStore } from '@/stores/user'
import type { Comment, ScoreSummary, Work, WorkStatus } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'admin')

const loading = ref(false)
const work = ref<Work | null>(null)
const summary = ref<ScoreSummary | null>(null)
const comments = ref<Comment[]>([])
const commentTotal = ref(0)

const statusLabel: Record<WorkStatus, string> = {
  pending: '待审核',
  passed: '已通过',
  excellent: '优秀',
  offline: '已下架',
}

const commentForm = reactive({ content: '' })
const submittingComment = ref(false)

const workId = computed(() => Number(route.params.id))

async function loadAll(): Promise<void> {
  if (!workId.value) return
  loading.value = true
  try {
    const [detail, scoreSummary, commentPage, viewCount] = await Promise.all([
      getWorkDetail(workId.value),
      getScoreSummary(workId.value),
      getComments({ workId: workId.value, pageNum: 1, pageSize: 20 }),
      reportWorkView(workId.value),
    ])
    work.value = { ...detail, viewCount }
    summary.value = scoreSummary
    comments.value = commentPage.list
    commentTotal.value = commentPage.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    loading.value = false
  }
}

async function handleLike(): Promise<void> {
  if (!work.value) return
  try {
    const likeCount = work.value.liked
      ? await unlikeWork(work.value.id)
      : await likeWork(work.value.id)
    work.value = { ...work.value, liked: !work.value.liked, likeCount }
  } catch {
    // 拦截器已弹错误提示
  }
}

async function handleDownload(): Promise<void> {
  if (!work.value) return
  try {
    const blob = await downloadFile(work.value.fileId)
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${work.value.title}.zip`
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(url)
  } catch {
    // 拦截器已弹错误提示
  }
}

async function handleSubmitComment(): Promise<void> {
  const content = commentForm.content.trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submittingComment.value = true
  try {
    await createComment({ workId: workId.value, content })
    ElMessage.success('评论发表成功')
    commentForm.content = ''
    const res = await getComments({ workId: workId.value, pageNum: 1, pageSize: 20 })
    comments.value = res.list
    commentTotal.value = res.total
  } catch {
    // 拦截器已弹错误提示
  } finally {
    submittingComment.value = false
  }
}

async function handleDeleteComment(row: Comment): Promise<void> {
  try {
    await ElMessageBox.confirm('确认删除这条评论吗？', '删除评论', {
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
    const res = await getComments({ workId: workId.value, pageNum: 1, pageSize: 20 })
    comments.value = res.list
    commentTotal.value = res.total
  } catch {
    // 拦截器已弹错误提示
  }
}

onMounted(loadAll)
watch(workId, () => {
  if (workId.value) loadAll()
})
</script>

<template>
  <el-main v-loading="loading" class="detail-main">
    <div class="detail-top">
      <el-button :icon="ArrowLeft" @click="router.push({ name: 'work' })">返回作品列表</el-button>
    </div>

    <template v-if="work">
      <el-card class="detail-card" shadow="never">
        <div class="detail-head">
          <div>
            <h2 class="detail-title">{{ work.title }}</h2>
            <div class="detail-meta">
              <el-tag effect="plain" size="small">{{ statusLabel[work.status] }}</el-tag>
              <span>所属任务：{{ work.taskTitle }}</span>
              <span>作者：{{ work.studentName }}</span>
              <span>提交于：{{ work.createTime }}</span>
            </div>
          </div>
          <div class="detail-actions">
            <el-button :icon="Download" @click="handleDownload">下载作品</el-button>
            <el-button
              :icon="Star"
              :type="work.liked ? 'primary' : 'default'"
              :plain="!work.liked"
              @click="handleLike"
            >
              {{ work.liked ? '已点赞' : '点赞' }} {{ work.likeCount }}
            </el-button>
          </div>
        </div>

        <p class="detail-description">{{ work.description || '暂无作品简介' }}</p>

        <div class="detail-tags">
          <el-tag v-for="tag in work.tags" :key="tag.id" effect="plain" size="small">
            {{ tag.name }}
          </el-tag>
        </div>

        <div class="detail-metrics">
          <span><el-icon><View /></el-icon> 浏览 {{ work.viewCount }}</span>
          <span><el-icon><Star /></el-icon> 点赞 {{ work.likeCount }}</span>
          <span>均分 {{ (summary?.avgScore ?? work.avgScore).toFixed(1) }}</span>
          <span>评分人数 {{ summary?.scoreCount ?? 0 }}</span>
        </div>
      </el-card>

      <div class="detail-columns">
        <el-card class="detail-panel" shadow="never">
          <template #header>评分明细</template>
          <el-table :data="summary?.records ?? []" style="width: 100%" size="small" empty-text="暂无评分记录">
            <el-table-column prop="raterName" label="评分人" width="100" />
            <el-table-column prop="uiUx" label="界面" width="70" align="center" />
            <el-table-column prop="codeQuality" label="代码" width="70" align="center" />
            <el-table-column prop="completeness" label="完成" width="70" align="center" />
            <el-table-column prop="innovation" label="创新" width="70" align="center" />
            <el-table-column label="均分" width="70" align="center">
              <template #default="{ row }">{{ row.avgScore.toFixed(1) }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" min-width="150" />
          </el-table>
        </el-card>

        <el-card class="detail-panel" shadow="never">
          <template #header>评论（{{ commentTotal }}）</template>
          <div class="comment-compose">
            <el-input
              v-model="commentForm.content"
              type="textarea"
              :rows="2"
              maxlength="500"
              show-word-limit
              placeholder="写下你的评论"
            />
            <el-button type="primary" :loading="submittingComment" @click="handleSubmitComment">
              发表
            </el-button>
          </div>
          <div class="comment-list">
            <div v-for="item in comments" :key="item.id" class="comment-item">
              <div class="comment-row">
                <span class="comment-author">{{ item.username }}</span>
                <span class="comment-time">{{ item.createTime }}</span>
                <el-button
                  v-if="isAdmin"
                  link
                  type="danger"
                  class="comment-delete"
                  @click="handleDeleteComment(item)"
                >
                  删除
                </el-button>
              </div>
              <p class="comment-content">{{ item.content }}</p>
            </div>
            <el-empty v-if="!comments.length" description="暂无评论" :image-size="60" />
          </div>
        </el-card>
      </div>
    </template>
  </el-main>
</template>

<style scoped>
.detail-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.detail-top {
  display: flex;
  justify-content: flex-start;
}
.detail-card,
.detail-panel {
  border-radius: 0;
}
.detail-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}
.detail-title {
  margin: 0 0 12px;
  font-size: 20px;
  font-weight: 600;
}
.detail-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.detail-actions {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}
.detail-description {
  margin: 18px 0;
  line-height: 1.7;
}
.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.detail-metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid var(--vwh-border);
  font-size: 13px;
  color: var(--vwh-text-secondary);
}
.detail-metrics span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.detail-columns {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 16px;
  align-items: start;
}
.comment-compose {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  margin-bottom: 16px;
}
.comment-compose :deep(.el-textarea) {
  width: 100%;
}
.comment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 320px;
  overflow-y: auto;
}
.comment-item {
  padding: 10px 12px;
  border: 1px solid var(--vwh-border);
}
.comment-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
}
.comment-author {
  font-weight: 600;
}
.comment-time {
  color: var(--vwh-text-secondary);
}
.comment-delete {
  margin-left: auto;
}
.comment-content {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.6;
}
</style>
