<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import CategoryPanel from '@/components/category/CategoryPanel.vue'
import TagPanel from '@/components/category/TagPanel.vue'

const user = useUserStore()
const isAdmin = computed(() => user.role === 'admin')
</script>

<template>
  <el-main class="category-main">
    <div class="category-layout">
      <CategoryPanel :is-admin="isAdmin" />
      <TagPanel :is-admin="isAdmin" />
    </div>
  </el-main>
</template>

<style scoped>
.category-main {
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.category-layout {
  flex: 1;
  min-height: 0;
  display: flex;
  gap: 16px;
}
</style>
