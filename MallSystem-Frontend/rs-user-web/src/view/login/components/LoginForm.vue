<template>
  <div class="login-form">
    <h2 class="form-title">用户登录</h2>
    <el-form
      ref="loginFormRef"
      :model="loginForm"
      :rules="loginRules"
      class="login-form-content"
      @submit.prevent="handleLogin"
    >
      <el-form-item prop="username">
        <el-input
          v-model="loginForm.username"
          placeholder="请输入用户名/手机号"
          size="large"
          prefix-icon="User"
          clearable
        />
      </el-form-item>

      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          placeholder="请输入密码"
          size="large"
          prefix-icon="Lock"
          show-password
          clearable
        />
      </el-form-item>

      <el-form-item>
        <el-button
          type="primary"
          size="large"
          class="login-button"
          :loading="loading"
          @click="handleLogin"
        >
          {{ loading ? '登录中...' : '登录' }}
        </el-button>
      </el-form-item>

      <div class="form-footer">
        <el-link type="primary" @click="$emit('switch-to-register')">
          还没有账号？立即注册
        </el-link>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, defineEmits } from 'vue'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth.js'
import { setAccessToken, setUserInfo } from '@/utils/auth.js'
import { ErrorHandler, FormValidator } from '@/utils/errorHandler.js'

const emit = defineEmits(['login-success', 'switch-to-register', 'login-failed'])

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = reactive({
  username: [
    { required: true, message: '请输入用户名或手机号', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        // 支持用户名或手机号登录
        if (!value) {
          callback(new Error('请输入用户名或手机号'))
          return
        }
        
        // 如果是手机号格式，验证手机号
        if (/^1[3-9]\d{9}$/.test(value)) {
          const phoneResult = FormValidator.validatePhone(value)
          if (!phoneResult.valid) {
            callback(new Error(phoneResult.message))
          } else {
            callback()
          }
        } else {
          // 否则验证用户名格式
          const usernameResult = FormValidator.validateUsername(value)
          if (!usernameResult.valid) {
            callback(new Error(usernameResult.message))
          } else {
            callback()
          }
        }
      }, 
      trigger: 'blur' 
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
})

// 处理登录
const handleLogin = async () => {
  try {
    // 表单验证
    const valid = await loginFormRef.value.validate()
    if (!valid) {
      ErrorHandler.handleValidationError({}, '登录表单')
      return
    }
    
    loading.value = true
    
    // 准备登录数据
    const loginData = {
      username: loginForm.username,
      password: loginForm.password
    }
    
    // 调用登录API
    const response = await login(loginData)
    if (response.code === 200) {
      // 登录成功
      ErrorHandler.showSuccess('登录成功')
      
      // 保存token和用户信息
      if (response.data.accessToken || response.data.token) {
        setAccessToken(response.data.accessToken || response.data.token)
      }
      
      // 保存用户信息（直接使用response.data，因为它包含了完整的用户信息）
      setUserInfo(response.data)
      
      // 触发登录成功事件
      emit('login-success', response.data)
    } else {
      // 登录失败
      handleLoginFailure(response.message || '登录失败')
    }
  } catch (error) {
    // 处理登录错误
    handleLoginFailure()
    ErrorHandler.handleApiError(error, '登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 处理登录失败
const handleLoginFailure = (message = '用户名或密码错误') => {
  ElMessage.error(message)
  // 触发登录失败事件
  emit('login-failed', { message })
}

// 清空表单
const resetForm = () => {
  if (loginFormRef.value) {
    loginFormRef.value.resetFields()
  }
}

// 暴露方法给父组件
defineExpose({
  resetForm
})
</script>

<style scoped>
.login-form {
  width: 100%;
  max-width: 400px;
}

.form-title {
  text-align: center;
  margin-bottom: 32px;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.login-form-content {
  width: 100%;
}

.login-form-content .el-form-item {
  margin-bottom: 20px;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
}

.form-footer {
  text-align: center;
  margin-top: 16px;
}

.form-footer .el-link {
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-form {
    max-width: 100%;
    padding: 0 16px;
  }
  
  .form-title {
    font-size: 20px;
    margin-bottom: 24px;
  }
  
  .login-form-content .el-form-item {
    margin-bottom: 16px;
  }
}
</style>
