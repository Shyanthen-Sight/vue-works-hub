<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Files, Clock, CircleCheck, Star } from '@element-plus/icons-vue'
import { getDashboardStatistics } from '@/api/dashboard'
import type { Dashboard } from '@/types'

const dashboard = ref<Dashboard | null>(null)

onMounted(async () => {
  try {
    dashboard.value = await getDashboardStatistics()
  } catch {
    // 拦截器已弹错误提示，界面保留 0 值而不崩
  }
})

/* 统计条四项由 3.8.1 /api/dashboard/statistics 驱动 */
const stats = computed(() => [
  { title: '作品总数', value: dashboard.value?.workTotal ?? 0, icon: Files },
  { title: '待审核', value: dashboard.value?.pendingCount ?? 0, icon: Clock },
  { title: '已通过', value: dashboard.value?.passedCount ?? 0, icon: CircleCheck },
  { title: '优秀作品', value: dashboard.value?.excellentCount ?? 0, icon: Star },
])

const hotRanking = computed(() =>
  (dashboard.value?.hotRanking ?? []).map((item) => ({ title: item.title, views: item.viewCount })),
)

const hotTags = computed(() => (dashboard.value?.tagCloud ?? []).map((item) => item.name))

/* 最近动态占位数据：契约暂无对应接口，仅用于展示时间线结构 */
const recentActivities = [
  { time: '10:24', content: '张三 提交了作品「智能校园助手」' },
  { time: '09:18', content: '作品「可视化数据看板」已通过审核' },
  { time: '昨天 16:40', content: '李四 更新了作品「诗词小程序」' },
  { time: '昨天 14:05', content: '新增标签「AI」' },
]
</script>

<template>
  <el-main class="home-main">
    <el-row :gutter="16" class="home-columns">
      <!-- 左列 -->
      <el-col :xs="24" :md="17">
        <div class="left-column">
          <!-- 上：一整条主题色统计条，四项等分横排 -->
          <div class="stat-strip">
            <div v-for="s in stats" :key="s.title" class="stat-item">
              <span class="stat-icon-circle">
                <el-icon class="stat-icon"><component :is="s.icon" /></el-icon>
              </span>
              <div class="stat-copy">
                <div class="stat-title">{{ s.title }}</div>
                <div class="stat-value">
                  {{ s.value }}<span class="stat-trend">↑</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 下：左侧窄列（趋势 + 标签云上下堆叠）9 / 右侧宽块（分类分布）15 -->
          <el-row :gutter="16" class="lower-row">
            <el-col :xs="24" :md="9">
              <div class="stack-column">
                <el-card class="panel-card chart-card" shadow="never">
                  <template #header>月度提交趋势</template>
                  <div class="chart-placeholder chart-featured">图表区域 · 后续接入 ECharts</div>
                </el-card>
                <el-card class="panel-card" shadow="never">
                  <template #header>标签云</template>
                  <div class="tag-cloud">
                    <el-tag v-for="tag in hotTags" :key="tag" effect="plain">
                      {{ tag }}
                    </el-tag>
                  </div>
                </el-card>
              </div>
            </el-col>
            <el-col :xs="24" :md="15">
              <el-card class="panel-card chart-card" shadow="never">
                <template #header>分类分布</template>
                <div class="chart-placeholder chart-minor">图表区域 · 后续接入 ECharts</div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-col>

      <!-- 右列：上 6 最近动态 / 下 4 热门排行 -->
      <el-col :xs="24" :md="7">
        <div class="right-column">
          <el-card class="panel-card activity-panel" shadow="never">
            <template #header>最近动态</template>
            <el-timeline>
              <el-timeline-item
                v-for="a in recentActivities"
                :key="a.time + a.content"
                :timestamp="a.time"
                placement="top"
              >
                {{ a.content }}
              </el-timeline-item>
            </el-timeline>
          </el-card>
          <el-card class="panel-card ranking-panel" shadow="never">
            <template #header>热门作品排行</template>
            <el-table :data="hotRanking" size="small">
              <el-table-column prop="title" label="作品" />
              <el-table-column prop="views" label="浏览量" width="80" />
            </el-table>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </el-main>
</template>

<style scoped>
/* 主内容区：改为纵向 flex，让内容行吃掉 header 以下的剩余高度 */
.home-main {
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.home-columns {
  align-items: stretch;
  flex: 1;
  min-height: 0;
}
/* 两列都为 flex 列，撑满同高 */
.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}
/* 统计条：整条主题色背景，四项等分横排，竖线分隔 */
.stat-strip {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: stretch;
  min-height: 76px;
  background: var(--vwh-primary);
  color: var(--vwh-surface);
}
/* 背景纹理层：半透明黑色鳞片直接叠在深蓝上，不改变主色与白色文字 */
.stat-strip::before {
  content: '';
  position: absolute;
  inset: 0;
  background: url('/black-scales.png') repeat center center / 80px 80px;
  opacity: 0.5;
  pointer-events: none;
}
.stat-item {
  position: relative;
  z-index: 1;
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 14px 16px;
  box-sizing: border-box;
}
/* 分隔线：固定尺寸保证四条一致；两端渐细渐隐，呈笔锋收束感 */
.stat-item + .stat-item::before {
  content: '';
  position: absolute;
  left: -1px;
  top: 50%;
  transform: translateY(-50%);
  width: 2px;
  height: 38px;
  background: linear-gradient(
    to bottom,
    rgba(255, 255, 255, 0) 0%,
    rgba(255, 255, 255, 0.32) 50%,
    rgba(255, 255, 255, 0) 100%
  );
  clip-path: polygon(50% 0, 100% 22%, 100% 78%, 50% 100%, 0 78%, 0 22%);
}
/* 圆形图标底：半透明白，与整条背景融合 */
.stat-icon-circle {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-icon {
  font-size: 20px;
  color: var(--vwh-surface);
}
.stat-copy {
  min-width: 0;
}
.stat-title {
  font-size: 13px;
  line-height: 1.3;
  color: var(--vwh-surface);
  opacity: 0.9;
  white-space: nowrap;
}
.stat-value {
  font-size: 20px;
  font-weight: 600;
  line-height: 1.25;
  color: var(--vwh-surface);
}
.stat-trend {
  font-size: 12px;
  font-weight: 400;
  margin-left: 2px;
  opacity: 0.85;
}
/* 左列下部：弹性填充剩余高度（不再写死 400px），左侧两卡堆叠、右侧大块跨两行 */
.lower-row {
  flex: 1;
  min-height: 0;
}
.stack-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}
.stack-column > .el-card {
  flex: 1;
  min-height: 0;
}
/* 卡片撑满 + body 吃掉剩余高度（供图表占位 100% 撑满） */
.panel-card {
  display: flex;
  flex-direction: column;
  height: 100%;
}
.panel-card :deep(.el-card__body) {
  flex: 1;
  min-height: 0;
}
/* 图表占位框 */
.chart-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--vwh-text-placeholder);
  font-size: 13px;
  background: var(--vwh-bg);
  border: 1px dashed var(--vwh-border);
  box-sizing: border-box;
}
.chart-featured {
  background: var(--vwh-primary-lightest);
}
/* 标签云 */
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-content: flex-start;
}
/* 右列上下 6:4 */
.right-column > .activity-panel {
  flex: 6 1 0;
  min-height: 0;
}
.right-column > .ranking-panel {
  flex: 4 1 0;
  min-height: 0;
}
.activity-panel :deep(.el-card__body) {
  padding: 20px 20px 8px;
}
</style>
