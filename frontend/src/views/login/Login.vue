<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-title">吸尘器生产 MES 系统</div>
      <div class="login-subtitle"></div>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model.trim="form.username" placeholder="请输入用户名" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" placeholder="请输入密码" show-password size="large" />
        </el-form-item>
        <el-button class="login-btn" type="primary" size="large" :loading="loading" @click="submit">登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api/auth'
import { setAuth, getDefaultPath } from '../../store/auth'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await login(form)
    setAuth(data)
    ElMessage.success('登录成功')
    router.replace(route.query.redirect || getDefaultPath(data.role))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #eef5ff, #f7f9fc); }
.login-card { width: 430px; border-radius: 14px; }
.login-title { text-align: center; font-size: 25px; font-weight: 700; color: #1f2d3d; }
.login-subtitle { text-align: center; color: #7a8797; margin: 8px 0 28px; }
.login-btn { width: 100%; margin-top: 6px; }
</style>
