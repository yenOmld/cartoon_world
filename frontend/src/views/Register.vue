<template>
  <div class="register-page">
    <div class="login-container">
      <el-card class="register-card">
        <div class="login-header">
          <h1 class="login-title">{{ t('common.register') }}</h1>
          <p class="login-subtitle">创建新账号加入动漫世界</p>
        </div>
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :style="{ '--el-input-bg-color': 'rgba(26, 26, 26, 0.8)', '--el-input-text-color': '#fff' }" class="login-input">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="email">
          <el-input v-model="form.email" placeholder="邮箱" :style="{ '--el-input-bg-color': 'rgba(26, 26, 26, 0.8)', '--el-input-text-color': '#fff' }" class="login-input">
            <template #prefix>
              <el-icon><Message /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :style="{ '--el-input-bg-color': 'rgba(26, 26, 26, 0.8)', '--el-input-text-color': '#fff' }" class="login-input">
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="昵称" :style="{ '--el-input-bg-color': 'rgba(26, 26, 26, 0.8)', '--el-input-text-color': '#fff' }" class="login-input">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleRegister" 
            :loading="loading" 
            style="width: 100%"
            class="login-button"
          >
            {{ t('common.register') }}
          </el-button>
        </el-form-item>
        <el-form-item class="admin-link">
            <el-link @click="$router.push('/login')" class="gray-link">已有账号？立即登录</el-link>
          </el-form-item>
      </el-form>
    </el-card>
  </div>
</div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Message, Lock } from '@element-plus/icons-vue'

const { t } = useI18n()

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  username: '',
  email: '',
  password: '',
  nickname: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度在3-50个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度在6-100个字符', trigger: 'blur' }
  ],
  nickname: [
    { required: false }
  ]
}

const handleRegister = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      const result = await userStore.register(form.value)
      loading.value = false

      if (result.success) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } else {
        ElMessage.error(result.message || '注册失败')
      }
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #0a0a0a;
  background-image: 
    radial-gradient(circle at 25% 25%, rgba(255, 0, 140, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 75% 75%, rgba(0, 242, 254, 0.1) 0%, transparent 50%);
  position: relative;
}

.register-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, rgba(255, 0, 140, 0.05), rgba(0, 242, 254, 0.05));
  z-index: 0;
}

.login-container {
  position: relative;
  z-index: 1;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  padding: 20px;
  border-radius: 20px;
}

.register-card {
  width: 400px;
  background: rgba(10, 36, 99, 0.8);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.3), 0 0 20px rgba(255, 0, 140, 0.1);
  border-radius: 15px;
  overflow: hidden;
  transition: all 0.3s ease;
}

/* 修改卡片内容区域的背景色并增强毛玻璃效果 */
.register-card :deep(.el-card__body) {
  background-color: #0a0a0a;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  background-image: 
    radial-gradient(circle at 25% 25%, rgba(255, 0, 140, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 75% 75%, rgba(0, 242, 254, 0.1) 0%, transparent 50%);
  border-radius: 12px;
  position: relative;
  z-index: 1;
}

.register-card:hover {
  box-shadow: 0 0 40px rgba(0, 0, 0, 0.4), 0 0 30px rgba(0, 242, 254, 0.2);
  transform: translateY(-5px);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px 0;
}

.login-title {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 10px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation: glow 2s ease-in-out infinite alternate;
}

.login-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.7);
}

@keyframes glow {
  from {
    text-shadow: 0 0 10px rgba(255, 0, 140, 0.7), 0 0 20px rgba(0, 242, 254, 0.5);
  }
  to {
    text-shadow: 0 0 20px rgba(255, 0, 140, 0.9), 0 0 30px rgba(0, 242, 254, 0.7);
  }
}

.login-input {
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.login-input:focus {
  border-color: #ff008c;
  box-shadow: 0 0 10px rgba(255, 0, 140, 0.3);
}

.login-button {
  background: linear-gradient(90deg, #ff008c, #764ba2);
  border: none;
  font-size: 16px;
  font-weight: bold;
  padding: 12px 0;
  border-radius: 8px;
  transition: all 0.3s ease;
  margin-top: 20px;
  margin-bottom: 20px;
}

.login-button:hover {
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  box-shadow: 0 0 15px rgba(255, 0, 140, 0.5);
  transform: translateY(-2px);
}

.login-button:disabled {
  background: linear-gradient(90deg, #666, #999);
  cursor: not-allowed;
  transform: none;
}

.admin-link {
  text-align: right;
  margin: 0;
}

.gray-link {
  color: #888;
  text-decoration: none;
  transition: all 0.3s ease;
}

.gray-link:hover {
  color: #bbb;
  text-decoration: none;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-card {
    width: 90%;
    max-width: 400px;
  }
  
  .login-title {
    font-size: 28px;
  }
}
</style>

