<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as adminApi from '../../api/modules/admins'

const loading = ref(false)
const query = reactive({ username: '', adminType: undefined as number | undefined, pageNum: 1, limit: 10 })
const total = ref(0)
const rows = ref<adminApi.Admin[]>([])
const selection = ref<adminApi.Admin[]>([])

const dialogOpen = ref(false)
const form = reactive<Partial<adminApi.Admin>>({ username: '', password: '', adminType: 0 })

async function load() {
  loading.value = true
  try {
    const res = await adminApi.listAdmins({ ...query })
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
  form.username = ''
  form.password = ''
  form.adminType = 0
  dialogOpen.value = true
}

async function submit() {
  try {
    if (!form.username?.toString().trim()) throw new Error('用户名不能为空')
    await adminApi.createAdmin(form)
    ElMessage.success('新增成功')
    dialogOpen.value = false
    await load()
  } catch (e: any) {
    ElMessage.error(e?.message || '提交失败')
  }
}

async function removeSelected() {
  if (!selection.value.length) return
  await ElMessageBox.confirm(`确认删除选中的 ${selection.value.length} 个管理员？`, '提示', { type: 'warning' })
  await adminApi.deleteAdmins(selection.value.map((s) => s.id))
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; gap: 12px; align-items: center; justify-content: space-between">
        <div style="font-weight: 700">管理员管理</div>
        <div style="display: flex; gap: 8px">
          <el-button type="primary" @click="openCreate">新增</el-button>
          <el-button type="danger" :disabled="!selection.length" @click="removeSelected">删除</el-button>
        </div>
      </div>
    </template>

    <el-form inline @submit.prevent>
      <el-form-item label="用户名">
        <el-input v-model="query.username" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="query.adminType" clearable style="width: 180px">
          <el-option label="普通" :value="0" />
          <el-option label="超级" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="(query.pageNum = 1), load()">查询</el-button>
        <el-button @click="(query.username = ''), (query.adminType = undefined), (query.pageNum = 1), load()"
          >重置</el-button
        >
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" style="width: 100%" @selection-change="(v:any)=>selection.value=v">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="adminType" label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="row.adminType === 1 ? 'success' : 'info'">{{ row.adminType === 1 ? '超级' : '普通' }}</el-tag>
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

  <el-dialog v-model="dialogOpen" title="新增管理员" width="520px">
    <el-form label-width="80px">
      <el-form-item label="用户名">
        <el-input v-model="form.username" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" show-password placeholder="不填默认 123456" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.adminType" style="width: 100%">
          <el-option label="普通" :value="0" />
          <el-option label="超级" :value="1" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogOpen = false">取消</el-button>
      <el-button type="primary" @click="submit">确定</el-button>
    </template>
  </el-dialog>
</template>

