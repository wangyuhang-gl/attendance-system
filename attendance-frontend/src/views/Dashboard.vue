<template>
  <div>
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="s in stats" :key="s.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">
            <el-icon :size="22" :color="s.color"><component :is="s.icon" /></el-icon>
            <span>{{ s.label }}</span>
          </div>
          <div class="stat-value">{{ s.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome" shadow="never">
      <h3>👋 欢迎回来，{{ store.user?.realName }}</h3>
      <p>当前角色：<el-tag size="small">{{ roleLabel }}</el-tag>  ·  部门：{{ store.user?.department || '—' }}</p>
      <p class="tip">提示：这是骨架项目，Dashboard 统计数据后续接入考勤/排班/请假接口补充。</p>
    </el-card>

    <el-card shadow="never" class="quick">
      <template #header>快捷入口</template>
      <el-space wrap>
        <el-button type="primary" @click="$router.push('/attendance')">我要打卡</el-button>
        <el-button @click="$router.push('/leave')">发起请假</el-button>
        <el-button @click="$router.push('/employees')">查看员工</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { listEmployees } from '@/api/employee'
import dayjs from 'dayjs'

const store = useUserStore()
const empCount = ref(3)

onMounted(async () => {
  try {
    const page = await listEmployees({ current: 1, size: 1 })
    empCount.value = page.total || 0
  } catch {}
})

const stats = computed(() => [
  { label: '员工总数', value: empCount.value, icon: 'User', color: '#409EFF' },
  { label: '今日打卡', value: '—', icon: 'Clock', color: '#67C23A' },
  { label: '待审批请假', value: '—', icon: 'Document', color: '#E6A23C' },
  { label: '本月出勤率', value: '—', icon: 'TrendCharts', color: '#F56C6C' }
])

const roleLabel = computed(() => ({ ADMIN: '管理员', MANAGER: '经理', EMPLOYEE: '员工' }[store.user?.role] || ''))
</script>

<style scoped>
.stat-row { margin-bottom: 16px; }
.stat-card { text-align: center; }
.stat-label { display: flex; align-items: center; justify-content: center; gap: 6px; color: #606266; font-size: 14px; }
.stat-value { font-size: 30px; font-weight: bold; margin-top: 8px; color: #303133; }
.welcome { margin-bottom: 16px; }
.welcome h3 { margin: 0 0 4px; }
.tip { font-size: 12px; color: #909399; }
</style>
