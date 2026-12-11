<template>
  <el-row :gutter="16">
    <el-col :span="8">
      <el-card class="clock-card">
        <el-icon :size="64" color="#409EFF"><Clock /></el-icon>
        <h2>{{ nowTime }}</h2>
        <p class="date">{{ today }}</p>
        <p class="emp">当前登录：<b>{{ store.user?.realName }}</b></p>
        <el-button type="primary" size="large" style="width:100%;margin-top:16px;" :loading="loading" @click="doCheckIn">
          {{ loading ? '打卡中…' : (todayChecked ? '今日已完成打卡' : '立即打卡') }}
        </el-button>
      </el-card>
    </el-col>

    <el-col :span="16">
      <el-card>
        <template #header>
          <div class="header">
            <span>近期考勤记录</span>
            <el-button :icon="Refresh" size="small" @click="load">刷新</el-button>
          </div>
        </template>
        <el-table :data="list" border>
          <el-table-column prop="checkDate" label="日期" width="120" />
          <el-table-column prop="checkIn" label="上班" width="100">
            <template #default="{ row }">{{ row.checkIn || '—' }}</template>
          </el-table-column>
          <el-table-column prop="checkOut" label="下班" width="100">
            <template #default="{ row }">{{ row.checkOut || '—' }}</template>
          </el-table-column>
          <el-table-column prop="workStatus" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.workStatus)">{{ statusLabel(row.workStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { onMounted, onUnmounted, ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Clock, Refresh } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { checkIn, listAttendance } from '@/api/attendance'

const store = useUserStore()
const list = ref([])
const loading = ref(false)
const nowTime = ref(dayjs().format('HH:mm:ss'))
let timer = null

const today = computed(() => dayjs().format('YYYY-MM-DD'))
const todayChecked = computed(() => {
  const todayRec = list.value.find(r => r.checkDate === today.value)
  return !!(todayRec?.checkIn && todayRec?.checkOut)
})

const doCheckIn = async () => {
  loading.value = true
  try {
    const rec = await checkIn()
    if (rec.checkIn && !rec.checkOut) {
      ElMessage.success('上班打卡成功 ' + rec.checkIn)
    } else {
      ElMessage.success('下班打卡成功 ' + rec.checkOut)
    }
    load()
  } finally { loading.value = false }
}

const load = async () => {
  try {
    const recs = await listAttendance({ startDate: dayjs().subtract(30, 'day').format('YYYY-MM-DD') })
    list.value = recs || []
  } catch {}
}

const statusLabel = (s) => ({ NORMAL: '正常', LATE: '迟到', EARLY_LEAVE: '早退', ABSENT: '缺勤', LEAVE: '请假' }[s] || s)
const statusTag = (s) => ({ NORMAL: 'success', LATE: 'warning', EARLY_LEAVE: 'danger', ABSENT: 'danger', LEAVE: 'info' }[s] || '')

onMounted(() => { timer = setInterval(() => nowTime.value = dayjs().format('HH:mm:ss'), 1000); load() })
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.clock-card { text-align: center; padding: 16px 0; }
.clock-card h2 { font-size: 42px; margin: 12px 0 4px; font-family: monospace; }
.date { color: #606266; margin: 0 0 4px; }
.emp { color: #909399; margin: 0; font-size: 13px; }
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
