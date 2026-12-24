<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as noticeApi from '../../api/modules/notices'

const loading = ref(false)
const query = reactive({ topic: '', pageNum: 1, limit: 10 })
const total = ref(0)
const rows = ref<noticeApi.Notice[]>([])
const selection = ref<noticeApi.Notice[]>([])

const dialogOpen = ref(false)
const detailOpen = ref(false)
const current = ref<noticeApi.Notice | null>(null)
const form = reactive({ topic: '', content: '' })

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

function openCreate() {
  form.topic = ''
  form.content = ''
  dialogOpen.value = true
}

async function submit() {
  try {
    if (!form.topic.trim()) throw new Error('标题不能为空')
    if (!form.content.trim()) throw new Error('内容不能为空')
    await noticeApi.createNotice(form)
    ElMessage.success('发布成功')
    dialogOpen.value = false
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '提交失败')
  }
}

function openDetail(row: noticeApi.Notice) {
  current.value = row
  detailOpen.value = true
}

async function removeSelected() {
  if (!selection.value.length) return
  await ElMessageBox.confirm(`确认删除选中的 ${selection.value.length} 条公告？`, '提示', { type: 'warning' })
  await noticeApi.deleteNotices(selection.value.map((s) => s.id))
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; gap: 12px; align-items: center; justify-content: space-between">
        <div style="font-weight: 700">公告管理</div>
        <div style="display: flex; gap: 8px">
          <el-button type="primary" @click="openCreate">发布公告</el-button>
          <el-button type="danger" :disabled="!selection.length" @click="removeSelected">删除</el-button>
        </div>
      </div>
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

    <el-table v-loading="loading" :data="rows" style="width: 100%" @selection-change="(v:any)=>selection.value=v">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="topic" label="标题" />
      <el-table-column prop="author" label="发布人" width="140" />
      <el-table-column prop="createDate" label="发布时间" width="200" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="primary" link @click="openDetail(row)">查看</el-button>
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

  <el-dialog v-model="dialogOpen" title="发布公告" width="720px">
    <el-form label-width="80px">
      <el-form-item label="标题">
        <el-input v-model="form.topic" />
      </el-form-item>
      <el-form-item label="内容">
        <el-input v-model="form.content" type="textarea" :rows="6" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" @click="submit">发布</el-button>
    </template>
  </el-dialog>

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

