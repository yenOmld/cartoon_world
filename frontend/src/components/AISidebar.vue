<template>
  <div class="ai-sidebar" :class="{ collapsed: isCollapsed }">
    <!-- 展开/收起按钮 -->
    <div class="sidebar-toggle" @click="toggleCollapse">
      <div class="toggle-content">
        <span class="ai-icon">🤖</span>
        <span class="direction-arrow" :class="{ 'rotated': !isCollapsed }">‹</span>
      </div>
    </div>

    <!-- 侧边栏内容 -->
    <div class="sidebar-content" v-show="!isCollapsed">
      <div class="sidebar-header">
        <h3 class="header-title">🤖 漫漫</h3>
      </div>

      <!-- 消息列表 -->
      <div class="chat-messages" ref="messagesContainer">
        <div v-if="messages.length === 0" class="empty-message">
          <div class="empty-icon">💬</div>
          <p class="empty-text">{{ t('ai.emptyMessage') }}</p>
          <p class="empty-subtext">{{ t('ai.emptySubtext') || '开始对话，获取帮助' }}</p>
        </div>
        <transition-group name="message" tag="div" class="messages-wrapper">
          <div
            v-for="(message, index) in messages"
            :key="index"
            :class="['message', message.type]"
          >
            <div class="message-wrapper">
              <el-avatar size="small" :class="['avatar', message.type]">
                {{ message.type === 'user' ? '👤' : '🤖' }}
              </el-avatar>
              <div class="message-content-wrapper">
                <div class="message-content">
                  <p class="message-text">{{ message.content }}</p>
                </div>
                <span class="message-time">{{ message.time }}</span>
              </div>
            </div>
          </div>
        </transition-group>
        <div v-if="loading" class="loading-indicator">
          <div class="loading-dots">
            <span class="dot"></span>
            <span class="dot"></span>
            <span class="dot"></span>
          </div>
          <span>{{ t('ai.typing') || 'AI正在思考...' }}</span>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input">
        <el-input
          v-model="question"
          type="textarea"
          :placeholder="t('ai.placeholder')"
          :rows="2"
          @keyup.ctrl.enter="sendMessage"
          :disabled="loading"
          class="message-textarea"
        />
        <el-button 
          type="primary" 
          @click="sendMessage" 
          :loading="loading"
          :disabled="!question.trim()"
          class="send-button"
        >
          {{ t('ai.send') }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { ChatDotRound, Close } from '@element-plus/icons-vue'
import api from '@/api'
import { ElMessage, ElAvatar } from 'element-plus'
import { useAISidebarStore } from '@/stores/aiSidebar'

const { t } = useI18n()
const aiSidebarStore = useAISidebarStore()

const question = ref('')
const messages = ref([])
const loading = ref(false)
const messagesContainer = ref(null)
const isCollapsed = ref(aiSidebarStore.isCollapsed)

// 监听 store 中的状态变化
watch(() => aiSidebarStore.isCollapsed, (newVal) => {
  isCollapsed.value = newVal
})

const toggleCollapse = () => {
  aiSidebarStore.toggleCollapse()
  isCollapsed.value = aiSidebarStore.isCollapsed
}

const sendMessage = async () => {
  if (!question.value.trim() || loading.value) return

  const userMessage = {
    type: 'user',
    content: question.value,
    time: new Date().toLocaleTimeString()
  }
  messages.value.push(userMessage)
  const currentQuestion = question.value
  question.value = ''
  loading.value = true

  scrollToBottom()

  try {
    const response = await api.post('/ai/chat', { question: currentQuestion })
    if (response.data.code === 200) {
      messages.value.push({
        type: 'ai',
        content: response.data.data.answer,
        time: new Date().toLocaleTimeString()
      })
    } else {
      ElMessage.error(response.data.message || t('ai.error'))
    }
  } catch (error) {
    ElMessage.error(t('ai.serviceError'))
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}
</script>

<style scoped>
.ai-sidebar {
  position: fixed;
  right: 0;
  top: 60px; /* 导航栏高度 */
  width: 380px;
  height: calc(100vh - 60px);
  background: rgba(10, 36, 99, 0.8);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  box-shadow: -3px 0 15px rgba(0, 0, 0, 0.3);
  border-radius: 12px 0 0 12px;
  display: flex;
  flex-direction: column;
  z-index: 1000;
  transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  border-left: 1px solid rgba(255, 255, 255, 0.1);
}

.ai-sidebar.collapsed {
  transform: translateX(calc(100% - 5px));
}

.ai-sidebar.collapsed .sidebar-content {
  opacity: 0;
  pointer-events: none;
}

.sidebar-toggle {
  position: absolute;
  left: -40px;
  top: 80px;
  width: 40px;
  height: 50px;
  background: rgba(10, 36, 99, 0.8);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: white;
  border-radius: 8px 0 0 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: -3px 0 10px rgba(0, 0, 0, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-left: 1px solid rgba(255, 255, 255, 0.1);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-toggle:hover {
  background: #1e3a8a;
  transform: scale(1.05);
  box-shadow: -3px 0 15px rgba(0, 0, 0, 0.4);
}

.toggle-content {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 2px;
}

.ai-icon {
  font-size: 14px;
  line-height: 1;
}

.direction-arrow {
  font-size: 16px;
  font-weight: bold;
  transition: transform 0.3s ease;
  line-height: 1;
}

.direction-arrow.rotated {
  transform: rotate(180deg);
}

.sidebar-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  transition: opacity 0.3s ease;
}

.sidebar-header {
  padding: 18px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(30, 58, 138, 0.7);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 12px 0 0 0;
}

.header-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: white;
  display: flex;
  align-items: center;
  gap: 8px;
}/* 聊天区域 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  background: rgba(26, 26, 26, 0.8);
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
}

.empty-message {
  text-align: center;
  padding: 50px 20px;
  color: rgba(255, 255, 255, 0.8);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.8;
}

.empty-text {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 8px 0;
  color: rgba(255, 255, 255, 0.9);
}

.empty-subtext {
  font-size: 14px;
  margin: 0;
  color: rgba(255, 255, 255, 0.7);
}

.messages-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  width: 100%;
}

.message.user {
  display: flex;
  justify-content: flex-end;
}

.message.ai {
  display: flex;
  justify-content: flex-start;
}

.message-wrapper {
  display: flex;
  align-items: flex-start;
  max-width: 85%;
  gap: 8px;
}

.message.ai .message-wrapper {
  flex-direction: row;
}

.message.user .message-wrapper {
  flex-direction: row-reverse;
}

.avatar {
  flex-shrink: 0;
  background: rgba(30, 58, 138, 0.7) !important;
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.message-content-wrapper {
  display: flex;
  flex-direction: column;
  max-width: calc(100% - 40px);
}

.message.user .message-content-wrapper {
  align-items: flex-end;
}

.message-content {
  position: relative;
  padding: 12px 16px;
  border-radius: 16px;
  word-wrap: break-word;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.message.ai .message-content {
  background: rgba(30, 58, 138, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-bottom-left-radius: 4px;
  color: white;
}

.message.user .message-content {
  background: rgba(59, 130, 246, 0.6);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-bottom-right-radius: 4px;
}

.message.user:hover .message-content {
  background: rgba(59, 130, 246, 0.7);
  transform: translateY(-2px);
}

.message.ai:hover .message-content {
  background: rgba(30, 58, 138, 0.6);
  transform: translateY(-2px);
}

.message-text {
  margin: 0;
  line-height: 1.5;
  font-size: 15px;
  word-break: break-word;
}

.message-time {
  font-size: 11px;
  margin-top: 6px;
  opacity: 0.7;
  color: rgba(255, 255, 255, 0.7);
}

.loading-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(30, 58, 138, 0.7);
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  border-bottom-left-radius: 4px;
  width: fit-content;
  margin-bottom: 16px;
  color: white;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots .dot {
  width: 8px;
  height: 8px;
  background: rgba(59, 130, 246, 0.9);
  border-radius: 50%;
  animation: loading 1.4s infinite ease-in-out both;
}

.loading-dots .dot:nth-child(1) { animation-delay: -0.32s; }
.loading-dots .dot:nth-child(2) { animation-delay: -0.16s; }

@keyframes loading {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

.chat-input {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(30, 58, 138, 0.7);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.message-textarea {
  flex: 1;
}

.message-textarea :deep(.el-textarea__inner) {
  border-radius: 18px;
  border-color: rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.1);
  color: white;
  resize: none;
  transition: all 0.3s ease;
}

.message-textarea :deep(.el-textarea__inner)::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.message-textarea :deep(.el-textarea__inner):focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.5);
  background: rgba(255, 255, 255, 0.15);
}

.send-button {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(59, 130, 246, 0.8);
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  flex-shrink: 0;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  justify-content: center;
}

.send-button:hover:not(:disabled) {
  background: #2563eb;
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.5);
}

.send-button:active:not(:disabled) {
  transform: scale(0.98);
}

.send-button:disabled {
  opacity: 0.6;
  transform: none;
  box-shadow: none;
}

/* 消息动画 */
.message-enter-active,
.message-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.message-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.message-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: linear-gradient(to bottom, #1e3a8a, #3b82f6);
  border-radius: 3px;
  transition: background 0.3s ease;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(to bottom, #3b82f6, #2563eb);
}

.chat-messages::-webkit-scrollbar-thumb:active {
  background: #2563eb;
}
</style>

