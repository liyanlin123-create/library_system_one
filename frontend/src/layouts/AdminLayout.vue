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
        <el-menu-item index="/admin/welcome">欢迎页</el-menu-item>
        <el-menu-item index="/admin/lends">借阅管理</el-menu-item>
        <el-menu-item index="/admin/books">图书管理</el-menu-item>
        <el-menu-item index="/admin/readers">读者管理</el-menu-item>
        <el-menu-item index="/admin/types">类型管理</el-menu-item>
        <el-menu-item index="/admin/notices">公告管理</el-menu-item>
        <el-menu-item index="/admin/admins">管理员管理</el-menu-item>
        <el-menu-item index="/admin/stats">统计分析</el-menu-item>
        <el-menu-item index="/account/password">修改密码</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between">
        <div />
        <div style="display: flex; gap: 12px; align-items: center">
          <span style="color: var(--el-text-color-regular)">{{ (auth.me as any)?.username }}</span>
          <el-button type="primary" plain @click="onLogout">退出</el-button>
        </div>
      </el-header>

      <el-main style="background: #f6f7fb">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

