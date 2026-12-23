<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as typeApi from '../../api/modules/types'

const loading = ref(false)
const query = reactive({ name: '', pageNum: 1, limit: 10 })
const total = ref(0)
const rows = ref<typeApi.TypeInfo[]>([])
const selection = ref<typeApi.TypeInfo[]>([])

const dialogOpen = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ name: '', remarks: '' })

async function load() {
  loading.value = true
  try {
    const res = await typeApi.listTypes({ ...query })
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
  form.name = ''
  form.remarks = ''
  dialogOpen.value = true
}

function openEdit(row: typeApi.TypeInfo) {
  editingId.value = row.id
  form.name = row.name
  form.remarks = row.remarks || ''
  dialogOpen.value = true
}

async function submit() {
  try {
    if (!form.name.trim()) throw new Error('名称不能为空')
    if (editingId.value == null) {
      await typeApi.createType(form)
      ElMessage.success('新增成功')
    } else {
      await typeApi.updateType(editingId.value, form)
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
  await ElMessageBox.confirm(`确认删除选中的 ${selection.value.length} 条？`, '提示', { type: 'warning' })
  await typeApi.deleteTypes(selection.value.map((s) => s.id))
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; gap: 12px; align-items: center; justify-content: space-between">
        <div style="font-weight: 700">类型管理</div>
        <div style="display: flex; gap: 8px">
          <el-button type="primary" @click="openCreate">新增</el-button>
          <el-button type="danger" :disabled="!selection.length" @click="removeSelected">删除</el-button>
        </div>
      </div>
    </template>

    <el-form inline @submit.prevent>
      <el-form-item label="名称">
        <el-input v-model="query.name" placeholder="模糊查询" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="(query.pageNum = 1), load()">查询</el-button>
        <el-button @click="(query.name = ''), (query.pageNum = 1), load()">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table
      v-loading="loading"
      :data="rows"
      style="width: 100%"
      @selection-change="(v: any) => (selection.value = v)"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="remarks" label="备注" />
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

  <el-dialog v-model="dialogOpen" :title="editingId == null ? '新增类型' : '编辑类型'" width="520px">
    <el-form label-width="80px">
      <el-form-item label="名称">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remarks" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" @click="submit">确定</el-button>
    </template>
  </el-dialog>
</template>

