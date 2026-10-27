<template>
  <div class="login-form">
    <h2 class="form-title">管理员登录</h2>

    <el-form
      ref="loginFormRef"
      :model="loginForm"
      :rules="loginRules"
      size="large"
      @submit.prevent="handleLogin"
    >
      <el-form-item prop="username">
        <el-input
          v-model="loginForm.username"
          placeholder="请输入用户名"
          prefix-icon="User"
          clearable
        />
      </el-form-item>

      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          placeholder="请输入密码"
          prefix-icon="Lock"
          show-password
        />
      </el-form-item>

      <el-form-item>
        <el-button
          type="primary"
          :loading="loading"
          class="login-button"
          @click="handleLogin"
        >
          {{ loading ? '登录中...' : '登录' }}
        </el-button>
      </el-form-item>
    </el-form>

    <div class="form-tips">
      <p>
        <el-icon><InfoFilled /></el-icon>
        请使用管理员账号登录
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '@/api/auth'
import { setToken, setAdminInfo, setUserRoutes } from '@/utils/auth'
import { InfoFilled, User, Lock } from "@element-plus/icons-vue"

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)

// 表单数据
const loginForm = reactive({
  username: '',
  password: ''
})

// 验证规则
const loginRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度应在3-20个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
})

// 处理登录
const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    // 验证表单
    const valid = await loginFormRef.value.validate()
    if (!valid) return

    loading.value = true

    // 调用登录接口
    const loginData = {
      username: loginForm.username,
      password: loginForm.password
    }

    const response = await adminLogin(loginData)

    if (response.success) {
      // 登录成功
      setToken(response.data.token)
      // The response data itself is the admin info (AdminLoginResDTO)
      setAdminInfo(response.data)

      // 保存用户路由权限
      if (response.data.routes && Array.isArray(response.data.routes)) {
        setUserRoutes(response.data.routes)
      }

      ElMessage.success('登录成功')

      // 跳转到个人信息页面
      router.push('/profile')
    } else {
      // 登录失败
      handleLoginFailure(response.message || '登录失败')
    }
  } catch (error) {
    console.error('登录失败:', error)
    handleLoginFailure('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

// 处理登录失败
const handleLoginFailure = (message) => {
  ElMessage.error(message)
}
</script>

<style scoped>
.login-form {
  width: 100%;
  margin-top: 20px;
}

.form-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  text-align: center;
  margin-bottom: 30px;
}

.login-button {
  width: 100%;
  height: 42px;
  font-size: 14px;
  border-radius: 6px;
  background: #000000;
  border-color: #000000;
  font-weight: 600;
  letter-spacing: 1px;
}

.form-tips {
  margin-top: 20px;
  text-align: center;
}

.form-tips p {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 13px;
  color: #999;
}
</style>
