<script setup lang="ts">
import zhCn from 'element-plus/es/locale/lang/zh-cn'
</script>

<template>
  <!-- 全局中文语言包：分页器「共 N 条 / 前往」、表格空状态、日期选择等都随之变中文 -->
  <el-config-provider :locale="zhCn">
    <RouterView />
  </el-config-provider>
</template>
