<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <template #header>
        <h2 class="title">员工考勤排班系统</h2>
        <p class="subtitle">Attendance Management System</p>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-button type="primary" style="width: 100%" :loading="loading" @click="submit">
          登 录
        </el-button>
      </el-form>
      <div class="tips">默认账号 <b>admin</b> / <b>password</b>（经理 manager、员工 employee1 同密码）</div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const formRef = ref()
const loading = ref(false)
const form = ref({ username: 'admin', password: 'password' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const router = useRouter()
const route = useRoute()
const store = useUserStore()

const submit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await store.login(form.value.username, form.value.password)
    ElMessage.success('登录成功，欢迎回来 ' + store.user.realName)
    router.push(route.query.redirect || '/')
  } catch {} finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card { width: 380px; }
.title { margin: 0 0 4px; font-size: 22px; text-align: center; }
.subtitle { margin: 0 0 20px; font-size: 12px; color: #909399; text-align: center; }
.tips { margin-top: 18px; text-align: center; font-size: 12px; color: #909399; }
</style>
