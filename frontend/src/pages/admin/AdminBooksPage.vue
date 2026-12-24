<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as bookApi from '../../api/modules/books'
import * as typeApi from '../../api/modules/types'

const loading = ref(false)
const query = reactive({ isbn: '', name: '', typeId: undefined as number | undefined, pageNum: 1, limit: 10 })
const total = ref(0)
const rows = ref<bookApi.BookInfo[]>([])
const selection = ref<bookApi.BookInfo[]>([])
const types = ref<typeApi.TypeInfo[]>([])

const dialogOpen = ref(false)
const editingId = ref<number | null>(null)
const form = reactive<Partial<bookApi.BookInfo>>({
  name: '',
  author: '',
  publish: '',
  isbn: '',
  introduction: '',
  language: '',
  price: 0,
  publishDate: '',
  typeId: undefined,
  status: 0,
})

async function loadTypes() {
  try {
    types.value = await typeApi.typeOptions()
  } catch {}
}

async function load() {
  loading.value = true
  try {
    const res = await bookApi.listBooks({ ...query })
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
  editingId.value = null
  Object.assign(form, {
    name: '',
    author: '',
    publish: '',
    isbn: '',
    introduction: '',
    language: '',
    price: 0,
    publishDate: '',
    typeId: undefined,
    status: 0,
  })
  dialogOpen.value = true
}

function openEdit(row: bookApi.BookInfo) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    author: row.author,
    publish: row.publish,
    isbn: row.isbn,
    introduction: row.introduction,
    language: row.language,
    price: row.price,
    publishDate: row.publishDate,
    typeId: row.typeId,
    status: row.status,
  })
  dialogOpen.value = true
}

async function submit() {
  try {
    if (!form.name?.toString().trim()) throw new Error('书名不能为空')
    if (!form.typeId) throw new Error('类型不能为空')
    if (editingId.value == null) {
      await bookApi.createBook(form)
      ElMessage.success('新增成功')
    } else {
      await bookApi.updateBook(editingId.value, form)
      ElMessage.success('修改成功')
    }
    dialogOpen.value = false
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '提交失败')
  }
}

async function removeSelected() {
  if (!selection.value.length) return
  await ElMessageBox.confirm(`确认删除选中的 ${selection.value.length} 本书？`, '提示', { type: 'warning' })
  await bookApi.deleteBooks(selection.value.map((s) => s.id))
  ElMessage.success('删除成功')
  await load()
}

onMounted(async () => {
  await loadTypes()
  await load()
})
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; gap: 12px; align-items: center; justify-content: space-between">
        <div style="font-weight: 700">图书管理</div>
        <div style="display: flex; gap: 8px">
          <el-button type="primary" @click="openCreate">新增</el-button>
          <el-button type="danger" :disabled="!selection.length" @click="removeSelected">删除</el-button>
        </div>
      </div>
    </template>

    <el-form inline @submit.prevent>
      <el-form-item label="编号">
        <el-input v-model="query.isbn" placeholder="ISBN/编号" />
      </el-form-item>
      <el-form-item label="书名">
        <el-input v-model="query.name" placeholder="模糊查询" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="query.typeId" clearable style="width: 200px">
          <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="(query.pageNum = 1), load()">查询</el-button>
        <el-button @click="(query.isbn = ''), (query.name = ''), (query.typeId = undefined), (query.pageNum = 1), load()"
          >重置</el-button
        >
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" style="width: 100%" @selection-change="(v:any)=>selection.value=v">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="isbn" label="编号" width="120" />
      <el-table-column prop="name" label="书名" />
      <el-table-column label="类型" width="140">
        <template #default="{ row }">{{ row.typeInfo?.name || '-' }}</template>
      </el-table-column>
      <el-table-column prop="author" label="作者" width="140" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column prop="language" label="语言" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'warning' : 'success'">{{ row.status === 1 ? '已借出' : '未借出' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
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

  <el-dialog v-model="dialogOpen" :title="editingId == null ? '新增图书' : '编辑图书'" width="720px">
    <el-form label-width="90px">
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="书名">
            <el-input v-model="form.name" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="作者">
            <el-input v-model="form.author" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="出版社">
            <el-input v-model="form.publish" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="编号">
            <el-input v-model="form.isbn" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="语言">
            <el-input v-model="form.language" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="价格">
            <el-input-number v-model="form.price" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="出版日期">
            <el-date-picker v-model="form.publishDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类型">
            <el-select v-model="form.typeId" style="width: 100%">
              <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="简介">
            <el-input v-model="form.introduction" type="textarea" :rows="3" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" @click="submit">确定</el-button>
    </template>
  </el-dialog>
</template>

