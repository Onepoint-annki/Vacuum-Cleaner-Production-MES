<template>
  <div class="login-page"><el-card class="login-card"><div class="login-title">????? MES ??</div><div class="login-subtitle">??????????</div>
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
      <el-form-item label="??" prop="empNo"><el-input v-model.trim="form.empNo" placeholder="?????" size="large" /></el-form-item>
      <el-form-item label="??" prop="password"><el-input v-model="form.password" placeholder="?????" show-password size="large" /></el-form-item>
      <el-button class="login-btn" type="primary" size="large" :loading="loading" @click="submit">??</el-button>
    </el-form>
  </el-card></div>
</template>
<script setup>
import { reactive, ref } from 'vue'; import { useRoute, useRouter } from 'vue-router'; import { ElMessage } from 'element-plus'; import { login } from '../../api/auth'; import { setAuth, getDefaultPath } from '../../store/auth'
const router=useRouter(), route=useRoute(), formRef=ref(), loading=ref(false); const form=reactive({empNo:'',password:''})
const rules={ empNo:[{required:true,message:'?????',trigger:'blur'}], password:[{required:true,message:'?????',trigger:'blur'}] }
async function submit(){ await formRef.value.validate(); loading.value=true; try{ const data=await login({...form}); setAuth(data); ElMessage.success('????'); router.replace(route.query.redirect || getDefaultPath(data.role)) } finally{ loading.value=false } }
</script>
<style scoped>.login-page{min-height:100vh;display:flex;align-items:center;justify-content:center;background:linear-gradient(135deg,#eef5ff,#f7f9fc)}.login-card{width:430px;border-radius:14px}.login-title{text-align:center;font-size:25px;font-weight:700;color:#1f2d3d}.login-subtitle{text-align:center;color:#7a8797;margin:8px 0 28px}.login-btn{width:100%;margin-top:6px}</style>
