<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const active = computed(() => route.path)

async function onLogout() {
  await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
  await auth.logout()
  await router.push('/login')
}
</script>

<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="border-right: 1px solid var(--el-border-color)">
      <div style="padding: 14px 16px; font-weight: 700">图书管理系统</div>
      <el-menu :default-active="active" router>
        <el-menu-item index="/reader/welcome">欢迎页</el-menu-item>
        <el-menu-item index="/reader/notices">公告</el-menu-item>
        <el-menu-item index="/reader/lends/timeline">我的借阅</el-menu-item>
        <el-menu-item index="/account/password">修改密码</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between">
        <div />
        <div style="display: flex; gap: 12px; align-items: center">
          <span style="color: var(--el-text-color-regular)">{{ (auth.me as any)?.realName || (auth.me as any)?.username }}</span>
          <el-button type="primary" plain @click="onLogout">退出</el-button>
        </div>
      </el-header>

      <el-main style="background: #f6f7fb">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

