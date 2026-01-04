<template>
  <div class="login-page">
    <div class="login-container">
      <el-card class="login-card">
        <div class="login-header">
          <h1 class="login-title">{{ t('common.login') }}</h1>
          <p class="login-subtitle">欢迎回到动漫世界</p>
        </div>
        <el-form :model="form" :rules="rules" ref="formRef">
          <el-form-item prop="usernameOrEmail">
            <el-input
              v-model="form.usernameOrEmail"
              placeholder="用户名或邮箱"
              :style="{ '--el-input-bg-color': 'rgba(26, 26, 26, 0.8)', '--el-input-text-color': '#fff' }"
              class="login-input"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              @keyup.enter="handleLogin"
              :style="{ '--el-input-bg-color': 'rgba(26, 26, 26, 0.8)', '--el-input-text-color': '#fff' }"
              class="login-input"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button 
              type="primary" 
              @click="handleLogin" 
              :loading="loading" 
              style="width: 100%"
              class="login-button"
            >
              {{ t('common.login') }}
            </el-button>
          </el-form-item>
          <div class="links-container">
            <el-form-item class="register-link">
              <el-link @click="$router.push('/register')">还没有账号？立即注册</el-link>
            </el-form-item>
            <el-form-item class="admin-link">
              <el-link @click="$router.push('/admin-login')" class="gray-link">管理员登录</el-link>
            </el-form-item>
          </div>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const { t } = useI18n()

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  usernameOrEmail: '',
  password: ''
})

const rules = {
  usernameOrEmail: [
    { required: true, message: '请输入用户名或邮箱', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      const result = await userStore.login(form.value.usernameOrEmail, form.value.password)
      loading.value = false

      if (result.success) {
        ElMessage.success('登录成功')
        const redirect = route.query.redirect || '/'
        router.push(redirect)
      } else {
        ElMessage.error(result.message || '登录失败')
      }
    }
  })
}
</script>

<style scoped>
.login-page {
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

.login-page::before {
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

.login-card {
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
.login-card :deep(.el-card__body) {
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

.login-card:hover {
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
  margin-top: 50px;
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



.links-container {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.register-link {
  text-align: left;
  margin: 0;
}

.register-link .el-link {
  color: #00f2fe;
  font-size: 14px;
  transition: all 0.3s ease;
}

.register-link .el-link:hover {
  text-shadow: 0 0 15px rgba(0, 242, 254, 0.7);
  transition: text-shadow 0.3s ease;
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
  .login-card {
    width: 90%;
    max-width: 400px;
  }
  
  .login-title {
    font-size: 28px;
  }
}
</style>

