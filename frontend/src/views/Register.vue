<template>
  <div class="register-container">
    <div class="register-card">
      <h1>创建账号</h1>
      <p class="subtitle">加入秒杀系统</p>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        @keyup.enter="handleRegister"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            size="large"
            clearable
          />
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            placeholder="请输入昵称"
            size="large"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            size="large"
            show-password
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          class="register-button"
          :loading="loading"
          @click="handleRegister"
        >
          注册
        </el-button>
      </el-form>

      <div class="login-link">
        已有账号？
        <el-link type="primary" @click="$router.push('/login')">
          返回登录
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { register } from '../api/auth'

const router = useRouter()

const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

// 自定义密码确认校验
const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 表单校验规则
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码至少需要8位', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 注册
const handleRegister = async () => {
  if (!registerFormRef.value || loading.value) return

  try {
    // 1. 前端表单校验
    await registerFormRef.value.validate()

    loading.value = true

    // 2. 调用后端注册接口
    const response = await register({
      username: registerForm.username,
      nickname: registerForm.nickname,
      password: registerForm.password
    })

    // 3. 注册成功
    ElMessage.success('注册成功，请登录')

    // 4. 跳转登录页面
    router.push('/login')

  } catch (error) {
    console.error('注册失败：', error)

    const message =
      error.response?.data?.message ||
      error.response?.data?.msg ||
      error.message ||
      '注册失败，请稍后重试'

    ElMessage.error(message)

  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #e8f0ff, #f5f7fa);
}

.register-card {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
}

h1 {
  text-align: center;
  font-size: 28px;
  color: #303133;
}

.subtitle {
  text-align: center;
  color: #909399;
  margin: 10px 0 30px;
}

.register-button {
  width: 100%;
}

.login-link {
  text-align: center;
  margin-top: 25px;
  color: #606266;
}
</style>