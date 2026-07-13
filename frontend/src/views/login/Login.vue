<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>吸尘器生产 MES 系统</h2>
      <p>请使用工号和密码登录系统</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="70px" @keyup.enter="submit">
        <el-form-item label="工号" prop="empNo">
          <el-input v-model.trim="form.empNo" placeholder="请输入工号" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" />
        </el-form-item>
        <div class="login-options">
          <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          <span class="remember-tip">仅保存工号和登录状态，不保存密码</span>
        </div>
        <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="submit">登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api/auth'
import { setAuth, getDefaultPath, getRememberedEmpNo, saveRememberedEmpNo, clearRememberedEmpNo } from '../../store/auth'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const rememberedEmpNo = getRememberedEmpNo()
const rememberMe = ref(Boolean(rememberedEmpNo))
const form = reactive({ empNo: rememberedEmpNo, password: '' })
const passwordPattern = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/
const rules = {
  empNo: [{ required: true, message: '工号不能为空', trigger: 'blur' }],
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
    { validator: (_, v, cb) => passwordPattern.test(String(v || '')) ? cb() : cb(new Error('密码必须 6~20 位，且必须同时包含字母和数字')), trigger: 'blur' }
  ]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await login(form)
    setAuth(data, rememberMe.value)
    if (rememberMe.value) {
      saveRememberedEmpNo(form.empNo)
    } else {
      clearRememberedEmpNo()
    }
    ElMessage.success('登录成功')
    router.replace(route.query.redirect || getDefaultPath(data.role))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: grid; place-items: center; background: linear-gradient(135deg, #17233d, #2f80ed); }
.login-card { width: 420px; border-radius: 16px; }
h2 { margin: 0 0 8px; text-align: center; }
p { margin: 0 0 24px; color: #7a8797; text-align: center; }
.login-options { display: flex; align-items: center; justify-content: space-between; margin: -6px 0 16px 70px; }
.remember-tip { color: #909399; font-size: 12px; }
.login-btn { width: 100%; }
</style>
