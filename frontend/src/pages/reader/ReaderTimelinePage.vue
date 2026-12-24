<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as lendApi from '../../api/modules/lends'

const loading = ref(false)
const rows = ref<lendApi.LendList[]>([])

async function load() {
  loading.value = true
  try {
    rows.value = await lendApi.myTimeline()
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <div style="font-weight: 700">我的借阅时间线</div>
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column label="图书">
        <template #default="{ row }">{{ row.bookInfo?.name || '-' }}</template>
      </el-table-column>
      <el-table-column prop="lendDate" label="借出时间" width="180" />
      <el-table-column prop="backDate" label="归还时间" width="180" />
      <el-table-column prop="backType" label="类型" width="80" />
      <el-table-column prop="exceptRemarks" label="备注" />
    </el-table>
  </el-card>
</template>

