<script setup lang="ts">
/* 以下是布局占位用的静态数据，仅用于展示结构，后续再接真实接口 */
const stats = [
  { title: '作品总数', value: 128 },
  { title: '待审核', value: 12 },
  { title: '已通过', value: 96 },
  { title: '优秀作品', value: 20 },
]

const hotRanking = [
  { title: '智能校园助手', views: 1234 },
  { title: '可视化数据看板', views: 980 },
  { title: '诗词小程序', views: 760 },
]

const hotTags = ['Web', 'Vue', '小程序', '数据可视化', 'AI']
</script>

<template>
  <el-main class="home-main">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="section-row">
      <el-col
        v-for="s in stats"
        :key="s.title"
        :xs="24"
        :sm="12"
        :md="6"
      >
        <el-card class="stat-card" shadow="never">
          <el-statistic :title="s.title" :value="s.value" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区（占位，后续接 ECharts） -->
    <el-row :gutter="16" class="section-row">
      <el-col :xs="24" :md="16">
        <el-card class="panel-card" shadow="never">
          <template #header>月度提交趋势</template>
          <div class="chart-placeholder">图表区域 · 后续接入 ECharts</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card class="panel-card" shadow="never">
          <template #header>分类分布</template>
          <div class="chart-placeholder">图表区域 · 后续接入 ECharts</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 列表区 -->
    <el-row :gutter="16" class="section-row">
      <el-col :xs="24" :md="12">
        <el-card class="panel-card" shadow="never">
          <template #header>热门作品排行</template>
          <el-table :data="hotRanking" size="small">
            <el-table-column prop="title" label="作品" />
            <el-table-column prop="views" label="浏览量" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card class="panel-card" shadow="never">
          <template #header>标签云</template>
          <div class="tag-cloud">
            <el-tag v-for="tag in hotTags" :key="tag" effect="plain">
              {{ tag }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </el-main>
</template>

<style scoped>
/* 主内容区 */
.home-main {
  padding: 24px;
}
.section-row {
  margin-bottom: 16px;
}
.stat-card {
  border-left: 3px solid var(--vwh-primary);
}
.panel-card {
  height: 100%;
}
.chart-placeholder {
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--vwh-text-placeholder);
  font-size: 13px;
  background: var(--vwh-bg);
  border: 1px dashed var(--vwh-border);
  box-sizing: border-box;
}
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 180px;
  align-content: flex-start;
}
</style>
