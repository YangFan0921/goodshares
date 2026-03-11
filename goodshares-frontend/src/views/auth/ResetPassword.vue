<template>
  <div class="reset-container">
    <div class="reset-card">
      <div class="reset-header">
        <h2>重置密码</h2>
        <p>通过手机号重置密码</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入手机号" prefix-icon="Phone" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入新密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请确认新密码" prefix-icon="Lock"
            show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" class="reset-btn" @click="handleReset">
            重置密码
          </el-button>
        </el-form-item>
      </el-form>
      <div class="reset-footer">
        <router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { resetPasswordByPhone } from '../../api/user'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { pattern: /^\w{6,20}$/, message: '密码是6~20位数字字母下划线', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function handleReset() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await resetPasswordByPhone(form)
    if (res.data === '修改成功') {
      ElMessage.success('密码重置成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.data || '重置失败')
    }
  } catch (e) {
    ElMessage.error('重置失败，请检查网络')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.reset-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8c9a0 0%, #a8632e 50%, #6b3a14 100%);
}

.reset-card {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: var(--radius-xl);
  box-shadow: 0 20px 60px rgba(107, 58, 20, 0.25);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.reset-header {
  text-align: center;
  margin-bottom: 30px;
}

.reset-header h2 {
  font-size: 28px;
  color: #333;
  margin-bottom: 8px;
}

.reset-header p {
  color: #999;
  font-size: 14px;
}

.reset-btn {
  width: 100%;
}

.reset-footer {
  text-align: center;
  margin-top: 16px;
}

.reset-footer a {
  color: var(--color-primary);
  font-size: 14px;
  transition: color var(--transition-fast);
}

.reset-footer a:hover {
  color: var(--color-primary-dark);
}
</style>
