<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as lendApi from '../../api/modules/lends'

const loading = ref(false)
const query = reactive({
  readerNumber: '',
  name: '',
  backType: undefined as number | undefined,
  status: undefined as number | undefined,
  pageNum: 1,
  limit: 10,
})
const total = ref(0)
const rows = ref<lendApi.LendList[]>([])
const selection = ref<lendApi.LendList[]>([])

const lendDialog = ref(false)
const lendForm = reactive({ readerNumber: '', bookIdsText: '' })

const exceptDialog = ref(false)
const exceptForm = reactive({ id: 0, bookId: 0, backType: 1, exceptRemarks: '' })

const timelineDialog = ref(false)
const timelineRows = ref<lendApi.LendList[]>([])
const timelineTitle = ref('借阅时间线')

async function load() {
  loading.value = true
  try {
    const res = await lendApi.listLends({ ...query })
    if (res.code !== 0) throw new Error(res.msg)
    rows.value = res.data
    total.value = res.count || 0
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function openLend() {
  lendForm.readerNumber = ''
  lendForm.bookIdsText = ''
  lendDialog.value = true
}

async function submitLend() {
  try {
    const bookIds = lendForm.bookIdsText
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => Number(s))
      .filter((n) => Number.isFinite(n))
    if (!lendForm.readerNumber.trim()) throw new Error('读者编号不能为空')
    if (!bookIds.length) throw new Error('请输入图书ID（用逗号分隔）')
    await lendApi.lendBooks({ readerNumber: lendForm.readerNumber, bookIds })
    ElMessage.success('借书成功')
    lendDialog.value = false
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '借书失败')
  }
}

async function doReturn() {
  const targets = selection.value.filter((r) => !r.backDate)
  if (!targets.length) return ElMessage.warning('请选择“未归还”的记录')
  await ElMessageBox.confirm(`确认归还 ${targets.length} 条记录？`, '提示', { type: 'warning' })
  await lendApi.returnBooks({
    lendIds: targets.map((t) => t.id),
    bookIds: targets.map((t) => t.bookId),
  })
  ElMessage.success('归还成功')
  await load()
}

function openExcept(row: lendApi.LendList) {
  exceptForm.id = row.id
  exceptForm.bookId = row.bookId
  exceptForm.backType = 1
  exceptForm.exceptRemarks = ''
  exceptDialog.value = true
}

async function submitExcept() {
  try {
    await lendApi.returnException({ ...exceptForm })
    ElMessage.success('处理成功')
    exceptDialog.value = false
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '提交失败')
  }
}

async function removeSelected() {
  if (!selection.value.length) return
  await ElMessageBox.confirm(`确认删除选中的 ${selection.value.length} 条记录？`, '提示', { type: 'warning' })
  await lendApi.deleteLends(
    selection.value.map((s) => s.id),
    selection.value.map((s) => s.bookId),
  )
  ElMessage.success('删除成功')
  await load()
}

async function openTimeline(flag: 'book' | 'user', id: number, title: string) {
  try {
    timelineTitle.value = title
    timelineRows.value = await lendApi.timeline(flag, id)
    timelineDialog.value = true
  } catch (e: any) {
    ElMessage.error(e?.message || '加载时间线失败')
  }
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; gap: 12px; align-items: center; justify-content: space-between">
        <div style="font-weight: 700">借阅管理</div>
        <div style="display: flex; gap: 8px">
          <el-button type="primary" @click="openLend">借书</el-button>
          <el-button type="success" :disabled="!selection.length" @click="doReturn">还书</el-button>
          <el-button type="danger" :disabled="!selection.length" @click="removeSelected">删除</el-button>
        </div>
      </div>
    </template>

    <el-form inline @submit.prevent>
      <el-form-item label="读者编号">
        <el-input v-model="query.readerNumber" />
      </el-form-item>
      <el-form-item label="书名">
        <el-input v-model="query.name" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" clearable style="width: 160px">
          <el-option label="未归还" :value="0" />
          <el-option label="已归还" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="(query.pageNum = 1), load()">查询</el-button>
        <el-button
          @click="
            (query.readerNumber = ''), (query.name = ''), (query.status = undefined), (query.pageNum = 1), load()
          "
          >重置</el-button
        >
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" style="width: 100%" @selection-change="(v:any)=>selection.value=v">
      <el-table-column type="selection" width="50" />
      <el-table-column label="图书" min-width="160">
        <template #default="{ row }">{{ row.bookInfo?.name || '-' }}</template>
      </el-table-column>
      <el-table-column label="读者编号" width="140">
        <template #default="{ row }">{{ row.readerInfo?.readerNumber || '-' }}</template>
      </el-table-column>
      <el-table-column label="读者姓名" width="120">
        <template #default="{ row }">{{ row.readerInfo?.realName || '-' }}</template>
      </el-table-column>
      <el-table-column prop="lendDate" label="借出时间" width="180" />
      <el-table-column prop="backDate" label="归还时间" width="180" />
      <el-table-column label="归还类型" width="100">
        <template #default="{ row }">{{ row.backType ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button type="primary" link @click="openTimeline('book', row.bookId, '按图书查看时间线')">书线</el-button>
          <el-button type="primary" link @click="openTimeline('user', row.readerId, '按读者查看时间线')">人线</el-button>
          <el-button type="warning" link :disabled="!!row.backDate" @click="openExcept(row)">异常还书</el-button>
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

  <el-dialog v-model="lendDialog" title="借书" width="520px">
    <el-form label-width="90px">
      <el-form-item label="读者编号">
        <el-input v-model="lendForm.readerNumber" placeholder="readerNumber" />
      </el-form-item>
      <el-form-item label="图书ID">
        <el-input v-model="lendForm.bookIdsText" placeholder="例如：1,2,3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="lendDialog = false">取消</el-button>
      <el-button type="primary" @click="submitLend">确定</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="exceptDialog" title="异常还书" width="560px">
    <el-form label-width="90px">
      <el-form-item label="异常类型">
        <el-select v-model="exceptForm.backType" style="width: 100%">
          <el-option label="损坏" :value="1" />
          <el-option label="遗失" :value="2" />
          <el-option label="其他" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="exceptForm.exceptRemarks" type="textarea" :rows="4" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="exceptDialog = false">取消</el-button>
      <el-button type="primary" @click="submitExcept">确定</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="timelineDialog" :title="timelineTitle" width="860px">
    <el-table :data="timelineRows" style="width: 100%">
      <el-table-column label="图书">
        <template #default="{ row }">{{ row.bookInfo?.name || '-' }}</template>
      </el-table-column>
      <el-table-column label="读者">
        <template #default="{ row }">{{ row.readerInfo?.realName || row.readerInfo?.username || '-' }}</template>
      </el-table-column>
      <el-table-column prop="lendDate" label="借出时间" width="180" />
      <el-table-column prop="backDate" label="归还时间" width="180" />
      <el-table-column prop="backType" label="类型" width="80" />
      <el-table-column prop="exceptRemarks" label="备注" />
    </el-table>
  </el-dialog>
</template>

