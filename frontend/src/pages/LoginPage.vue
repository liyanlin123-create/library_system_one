<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import type { Role } from '../api/modules/auth'

const router = useRouter()
const auth = useAuthStore()

const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  role: 'admin' as Role,
})

async function onSubmit() {
  loading.value = true
  try {
    await auth.login(form)
    await router.push(auth.role === 'admin' ? '/admin' : '/reader')
  } catch (e: any) {
    ElMessage.error(e?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-card__header">图书管理系统登录</div>

      <div class="login-card__body">
        <el-form label-width="80px" @submit.prevent>
          <el-form-item label="角色">
            <el-select v-model="form.role" style="width: 100%">
              <el-option label="管理员" value="admin" />
              <el-option label="读者" value="reader" />
            </el-select>
          </el-form-item>
          <el-form-item label="用户名">
            <el-input v-model="form.username" autocomplete="username" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" autocomplete="current-password" show-password />
          </el-form-item>
          <el-form-item style="margin-bottom: 0">
            <el-button type="primary" style="width: 100%" :loading="loading" @click="onSubmit">登录</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  position: relative;
  overflow: hidden;
  background: radial-gradient(circle at 20% 15%, #2c3138 0%, #1c1f24 45%, #101215 100%);
}

.login-page::before {
  content: '';
  position: absolute;
  width: 620px;
  height: 620px;
  left: -180px;
  top: -200px;
  border-radius: 50%;
  background: #3a3f47;
  filter: blur(120px);
  opacity: 0.55;
  pointer-events: none;
}

.login-card {
  width: 420px;
  position: relative;
  z-index: 1;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  background-color: rgba(24, 26, 30, 0.92) !important;
  backdrop-filter: blur(12px);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.55);
  overflow: hidden;
}

.login-card__header {
  padding: 18px 20px;
  font-size: 18px;
  font-weight: 700;
  color: #f2f3f5;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.login-card__body {
  padding: 20px;
  background: transparent;
}

.login-card :deep(.el-form-item__label) {
  color: #b9bec7;
}
</style>
