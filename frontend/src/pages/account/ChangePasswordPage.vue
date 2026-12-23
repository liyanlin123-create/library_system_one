<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as accountApi from '../../api/modules/account'

const loading = ref(false)
const form = reactive({ oldPwd: '', newPwd: '' })

async function submit() {
  loading.value = true
  try {
    if (!form.oldPwd.trim() || !form.newPwd.trim()) throw new Error('请输入旧密码与新密码')
    await accountApi.changePassword(form)
    ElMessage.success('修改成功')
    form.oldPwd = ''
    form.newPwd = ''
  } catch (e: any) {
    ElMessage.error(e?.message || '修改失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <el-card style="max-width: 520px">
    <template #header>
      <div style="font-weight: 700">修改密码</div>
    </template>
    <el-form label-width="90px">
      <el-form-item label="旧密码">
        <el-input v-model="form.oldPwd" type="password" show-password />
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="form.newPwd" type="password" show-password />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="submit">提交</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

