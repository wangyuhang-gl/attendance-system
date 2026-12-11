<template>
  <el-card>
    <template #header>
      <div class="header">
        <span>排班日历</span>
        <el-radio-group v-model="mode">
          <el-radio-button value="week">周视图</el-radio-button>
          <el-radio-button value="month">月视图</el-radio-button>
        </el-radio-group>
      </div>
    </template>

    <!-- 周视图（占位：展示 7 天白班/夜班/休息） -->
    <div v-if="mode === 'week'" class="schedule-week">
      <el-table :data="weekData" border>
        <el-table-column prop="empNo" label="工号" width="90" fixed="left" />
        <el-table-column prop="realName" label="姓名" width="100" fixed="left" />
        <el-table-column v-for="d in weekDays" :key="d.date" :label="d.label" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="shiftTag(row[d.date])">{{ shiftLabel(row[d.date]) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <p class="tip">💡 排班日历为骨架占位，后续可拖拽设置起止时间、批量保存。</p>
    </div>

    <!-- 月视图占位 -->
    <div v-else class="month-placeholder">
      <el-empty description="月视图开发中，敬请期待" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, computed } from 'vue'
import dayjs from 'dayjs'

const mode = ref('week')
const startOfWeek = dayjs().startOf('week')

const weekDays = computed(() => Array.from({ length: 7 }, (_, i) => {
  const d = startOfWeek.add(i, 'day')
  return { date: d.format('YYYY-MM-DD'), label: d.format('dd\nMM-DD') }
}))

// 示例数据（占位），后续对接 /schedules 接口
const shifts = ['DAY', 'DAY', 'DAY', 'NIGHT', 'REST', 'REST', 'DAY']
const weekData = [
  { empNo: 'E001', realName: '系统管理员', ...Object.fromEntries(weekDays.value.map((d, i) => [d.date, shifts[i]])) },
  { empNo: 'E002', realName: '张经理',     ...Object.fromEntries(weekDays.value.map((d, i) => [d.date, shifts[(i+1)%7]])) },
  { empNo: 'E003', realName: '李小明',     ...Object.fromEntries(weekDays.value.map((d, i) => [d.date, shifts[(i+3)%7]])) }
]

const shiftLabel = (s) => ({ DAY: '白班', NIGHT: '夜班', REST: '休息' }[s] || '—')
const shiftTag = (s) => ({ DAY: 'primary', NIGHT: 'warning', REST: 'info' }[s] || '')
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.tip { margin-top: 12px; color: #909399; font-size: 12px; }
.month-placeholder { padding: 40px; }
</style>
