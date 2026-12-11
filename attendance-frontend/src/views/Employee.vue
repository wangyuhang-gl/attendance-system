<template>
  <el-card>
    <template #header>
      <div class="header">
        <el-input v-model="keyword" placeholder="搜索姓名/工号" style="width:220px;" clearable
                  @keyup.enter="load" @clear="load">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <div>
          <el-button type="primary" :icon="Refresh" @click="load">刷新</el-button>
          <el-button type="success" :icon="Plus" @click="openForm()">新增员工</el-button>
        </div>
      </div>
    </template>

    <el-table :data="list" border stripe>
      <el-table-column prop="empNo" label="工号" width="90" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="gender" label="性别" width="70">
        <template #default="{ row }">{{ row.gender === 'M' ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="position" label="职位" />
      <el-table-column prop="department" label="部门" />
      <el-table-column prop="joinDate" label="入职日期" width="120" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openForm(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" background layout="total, prev, pager, next"
                   :total="total" :page-size="size" v-model:current-page="current"
                   @current-change="load" />
  </el-card>

  <!-- 新增/编辑弹窗 -->
  <el-dialog v-model="dialogVisible" :title="form.id ? '编辑员工' : '新增员工'" width="480px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="工号"><el-input v-model="form.empNo" /></el-form-item>
      <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender"><el-option label="男" value="M" /><el-option label="女" value="F" /></el-select>
      </el-form-item>
      <el-form-item label="职位"><el-input v-model="form.position" /></el-form-item>
      <el-form-item label="部门"><el-input v-model="form.department" /></el-form-item>
      <el-form-item label="入职日期"><el-date-picker v-model="form.joinDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { listEmployees, createEmployee, updateEmployee, deleteEmployee } from '@/api/employee'

const list = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const keyword = ref('')
const dialogVisible = ref(false)
const form = ref({})

const load = async () => {
  const page = await listEmployees({ current: current.value, size: size.value, keyword: keyword.value })
  list.value = page.records || []
  total.value = page.total || 0
}

const openForm = (row) => {
  form.value = row ? { ...row } : { gender: 'M', status: 1 }
  dialogVisible.value = true
}

const save = async () => {
  if (form.value.id) {
    await updateEmployee(form.value.id, form.value)
    ElMessage.success('更新成功')
  } else {
    await createEmployee(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  load()
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除员工 ${row.realName}？`, '提示', { type: 'warning' })
  await deleteEmployee(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
