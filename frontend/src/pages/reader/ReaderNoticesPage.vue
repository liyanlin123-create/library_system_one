<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as noticeApi from '../../api/modules/notices'

const loading = ref(false)
const query = reactive({ topic: '', pageNum: 1, limit: 10 })
const total = ref(0)
const rows = ref<noticeApi.Notice[]>([])

const detailOpen = ref(false)
const current = ref<noticeApi.Notice | null>(null)

async function load() {
  loading.value = true
  try {
    const res = await noticeApi.listNotices({ ...query })
    if (res.code !== 0) throw new Error(res.msg)
    rows.value = res.data
    total.value = res.count || 0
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
      <div style="font-weight: 700">公告</div>
    </template>

    <el-form inline @submit.prevent>
      <el-form-item label="标题">
        <el-input v-model="query.topic" placeholder="模糊查询" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="(query.pageNum = 1), load()">查询</el-button>
        <el-button @click="(query.topic = ''), (query.pageNum = 1), load()">重置</el-button>
      </el-form-item>
    </el-form>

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

    <div style="margin-top: 12px; display: flex; justify-content: flex-end">
      <el-pagination
        background
        layout="prev, pager, next, sizes, total"
        :page-size="query.limit"
        :current-page="query.pageNum"
        :total="total"
        @current-change="(p: number) => ((query.pageNum = p), load())"
        @size-change="(s: number) => ((query.limit = s), (query.pageNum = 1), load())"
      />
    </div>
  </el-card>

  <el-dialog v-model="detailOpen" title="公告详情" width="720px">
    <div v-if="current">
      <div style="font-weight: 700; margin-bottom: 8px">{{ current.topic }}</div>
      <div style="color: var(--el-text-color-secondary); margin-bottom: 12px">
        {{ current.author }} · {{ current.createDate }}
      </div>
      <div style="white-space: pre-wrap; line-height: 1.7">{{ current.content }}</div>
    </div>
  </el-dialog>
</template>

