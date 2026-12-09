<template>
  <div class="login-container">
    <div class="login-card">
      <h1>秒杀系统</h1>
      <p class="subtitle">Seckill System</p>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            size="large"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          class="login-button"
          :loading="loading"
          @click="handleLogin"
        >
          登录
        </el-button>
      </el-form>

      <div class="register-link">
        还没有账号？
        <el-link type="primary" @click="router.push('/register')">
          立即注册
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'

const router = useRouter()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (loading.value) return

  // 第一步：表单验证
  try {
    await loginFormRef.value.validate()
  } catch {
    // 表单验证失败，不显示登录失败提示
    return
  }

  loading.value = true

  try {
    // 第二步：调用登录接口
    const res = await login({
      username: loginForm.username,
      password: loginForm.password
    })

    console.log('登录接口返回：', res)

    if (res.code !== 200) {
      ElMessage.error(res.message || '登录失败')
      return
    }

    if (!res.data?.token) {
      ElMessage.error('登录成功，但没有获取到 Token')
      return
    }

    // 第三步：保存登录信息
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userId', res.data.userId)
    localStorage.setItem('username', res.data.username)
    localStorage.setItem('nickname', res.data.nickname || '')

    // 第四步：跳转客户端商品列表
    try {
      await router.replace('/products')
      ElMessage.success('登录成功')
    } catch (navigationError) {
      console.error('客户端页面加载失败：', navigationError)
      ElMessage.error('登录成功，但客户端页面加载失败')
    }

  } catch (error) {
    console.error('登录接口请求失败：', error)

    ElMessage.error(
      error?.response?.data?.message || '登录请求失败，请检查网络'
    )

  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #e8f0ff, #f5f7fa);
}

.login-card {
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

.login-button {
  width: 100%;
}

.register-link {
  text-align: center;
  margin-top: 25px;
  color: #606266;
}
</style>