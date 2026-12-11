<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="logo">
        <el-icon :size="24"><Calendar /></el-icon>
        <span v-if="!collapsed">考勤系统</span>
      </div>
      <el-menu :default-active="route.name" :collapse="collapsed" background-color="#001529"
               text-color="#c9d1d9" active-text-color="#409EFF" router>
        <el-menu-item v-for="item in menus" :key="item.name" :index="item.name">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧 -->
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <component :is="collapsed ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="28" style="background:#409EFF">{{ store.user?.realName?.[0] || 'U' }}</el-avatar>
            <span class="name">{{ store.user?.realName }}</span>
            <el-tag size="small" type="info">{{ roleLabel }}</el-tag>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const collapsed = ref(false)

const menus = computed(() => router.options.routes.find(r => r.path === '/').children)
const currentTitle = computed(() => route.meta?.title || '')

const roleLabel = computed(() => ({
  ADMIN: '管理员', MANAGER: '经理', EMPLOYEE: '员工'
}[store.user?.role] || store.user?.role))

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    store.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #001529; transition: width .2s; }
.logo {
  height: 56px; display: flex; align-items: center; justify-content: center; gap: 8px;
  color: #fff; font-size: 16px; font-weight: bold; border-bottom: 1px solid #1f2d3d;
}
:deep(.el-menu) { border-right: none; }
.header {
  background: #fff; border-bottom: 1px solid #ebeef5;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 16px; height: 56px;
}
.header-left { display: flex; align-items: center; gap: 16px; }
.collapse-btn { font-size: 20px; cursor: pointer; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.name { font-size: 14px; }
.main { background: #f5f7fa; padding: 16px; overflow-y: auto; }
</style>
