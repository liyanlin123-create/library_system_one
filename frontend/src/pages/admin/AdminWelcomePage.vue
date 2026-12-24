<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as noticeApi from '../../api/modules/notices'

const loading = ref(false)
const rows = ref<noticeApi.Notice[]>([])
const detailOpen = ref(false)
const current = ref<noticeApi.Notice | null>(null)

async function load() {
  loading.value = true
  try {
    const res = await noticeApi.listNotices({ pageNum: 1, limit: 8 })
    if (res.code !== 0) throw new Error(res.msg)
    rows.value = res.data
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function open(row: noticeApi.Notice) {
  current.value = row
  detailOpen.value = true
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span style="font-weight: 700">欢迎页</span>
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column prop="topic" label="标题" />
      <el-table-column prop="author" label="发布人" width="120" />
      <el-table-column prop="createDate" label="时间" width="180" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="primary" link @click="open(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="detailOpen" title="公告详情" width="600px">
    <div v-if="current">
      <div style="font-weight: 700; margin-bottom: 8px">{{ current.topic }}</div>
      <div style="color: var(--el-text-color-secondary); margin-bottom: 12px">
        {{ current.author }} · {{ current.createDate }}
      </div>
      <div style="white-space: pre-wrap; line-height: 1.7">{{ current.content }}</div>
    </div>
  </el-dialog>
</template>

