<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as readerApi from '../../api/modules/readers'

const loading = ref(false)
const query = reactive({ readerNumber: '', username: '', tel: '', pageNum: 1, limit: 10 })
const total = ref(0)
const rows = ref<readerApi.ReaderInfo[]>([])
const selection = ref<readerApi.ReaderInfo[]>([])

const dialogOpen = ref(false)
const editingId = ref<number | null>(null)
const form = reactive<Partial<readerApi.ReaderInfo>>({
  username: '',
  realName: '',
  sex: '',
  birthday: '',
  address: '',
  tel: '',
  email: '',
  readerNumber: '',
})

async function load() {
  loading.value = true
  try {
    const res = await readerApi.listReaders({ ...query })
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
    username: '',
    realName: '',
    sex: '',
    birthday: '',
    address: '',
    tel: '',
    email: '',
    readerNumber: '',
  })
  dialogOpen.value = true
}

function openEdit(row: readerApi.ReaderInfo) {
  editingId.value = row.id
  Object.assign(form, row)
  dialogOpen.value = true
}

async function submit() {
  try {
    if (!form.username?.toString().trim()) throw new Error('用户名不能为空')
    if (!form.readerNumber?.toString().trim()) throw new Error('读者编号不能为空')
    if (editingId.value == null) {
      await readerApi.createReader(form)
      ElMessage.success('新增成功（默认密码 123456）')
    } else {
      await readerApi.updateReader(editingId.value, form)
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
  await ElMessageBox.confirm(`确认删除选中的 ${selection.value.length} 个读者？`, '提示', { type: 'warning' })
  await readerApi.deleteReaders(selection.value.map((s) => s.id))
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; gap: 12px; align-items: center; justify-content: space-between">
        <div style="font-weight: 700">读者管理</div>
        <div style="display: flex; gap: 8px">
          <el-button type="primary" @click="openCreate">新增</el-button>
          <el-button type="danger" :disabled="!selection.length" @click="removeSelected">删除</el-button>
        </div>
      </div>
    </template>

    <el-form inline @submit.prevent>
      <el-form-item label="读者编号">
        <el-input v-model="query.readerNumber" />
      </el-form-item>
      <el-form-item label="用户名">
        <el-input v-model="query.username" />
      </el-form-item>
      <el-form-item label="电话">
        <el-input v-model="query.tel" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="(query.pageNum = 1), load()">查询</el-button>
        <el-button
          @click="(query.readerNumber = ''), (query.username = ''), (query.tel = ''), (query.pageNum = 1), load()"
          >重置</el-button
        >
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" style="width: 100%" @selection-change="(v:any)=>selection.value=v">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="readerNumber" label="读者编号" width="140" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="sex" label="性别" width="80" />
      <el-table-column prop="tel" label="电话" width="140" />
      <el-table-column prop="email" label="邮箱" />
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

  <el-dialog v-model="dialogOpen" :title="editingId == null ? '新增读者' : '编辑读者'" width="720px">
    <el-form label-width="90px">
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="用户名">
            <el-input v-model="form.username" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="读者编号">
            <el-input v-model="form.readerNumber" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="姓名">
            <el-input v-model="form.realName" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别">
            <el-select v-model="form.sex" clearable style="width: 100%">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="生日">
            <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="电话">
            <el-input v-model="form.tel" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱">
            <el-input v-model="form.email" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="籍贯">
            <el-input v-model="form.address" />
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

