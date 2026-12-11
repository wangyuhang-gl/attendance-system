<template>
  <el-card>
    <template #header>
      <div class="header">
        <div>请假申请 / 审批</div>
        <el-button type="primary" :icon="Plus" @click="openApply">发起请假</el-button>
      </div>
    </template>

    <el-table :data="list" border>
      <el-table-column prop="employeeId" label="员工ID" width="90" />
      <el-table-column prop="leaveType" label="类型" width="100">
        <template #default="{ row }">{{ leaveLabel(row.leaveType) }}</template>
      </el-table-column>
      <el-table-column label="时间" width="220">
        <template #default="{ row }">{{ row.startDate }} ~ {{ row.endDate }}</template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="store.isManager" label="操作" width="160">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING'" link type="success" @click="approve(row, true)">通过</el-button>
          <el-button v-if="row.status === 'PENDING'" link type="danger" @click="approve(row, false)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="applyVisible" title="发起请假" width="440px">
    <el-form :model="applyForm" label-width="90px">
      <el-form-item label="请假类型">
        <el-select v-model="applyForm.leaveType" style="width:100%">
          <el-option label="事假" value="PERSONAL" />
          <el-option label="病假" value="SICK" />
          <el-option label="年假" value="ANNUAL" />
        </el-select>
      </el-form-item>
      <el-form-item label="请假时间">
        <el-date-picker v-model="applyRange" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始" end-placeholder="结束" />
      </el-form-item>
      <el-form-item label="请假原因">
        <el-input v-model="applyForm.reason" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="applyVisible = false">取消</el-button>
      <el-button type="primary" @click="submitApply">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { applyLeave, approveLeave, listLeaves } from '@/api/leave'

const store = useUserStore()
const list = ref([])
const applyVisible = ref(false)
const applyForm = ref({ employeeId: 3, leaveType: 'PERSONAL', reason: '' })
const applyRange = ref([])

const load = async () => {
  try { list.value = await listLeaves() } catch {}
}

const openApply = () => {
  applyForm.value = { employeeId: store.user?.id || 3, leaveType: 'PERSONAL', reason: '' }
  applyRange.value = []
  applyVisible.value = true
}

const submitApply = async () => {
  if (!applyRange.value || applyRange.value.length < 2) {
    ElMessage.warning('请选择请假日期')
    return
  }
  await applyLeave({ ...applyForm.value, startDate: applyRange.value[0], endDate: applyRange.value[1] })
  ElMessage.success('申请已提交')
  applyVisible.value = false
  load()
}

const approve = async (row, approved) => {
  await approveLeave(row.id, approved)
  ElMessage.success(approved ? '已通过' : '已驳回')
  load()
}

const leaveLabel = (t) => ({ PERSONAL: '事假', SICK: '病假', ANNUAL: '年假' }[t] || t)
const statusLabel = (s) => ({ PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }[s] || s)
const statusTag = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }[s] || '')

onMounted(load)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
