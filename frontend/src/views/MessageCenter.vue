<template>
  <div class="message-center">
    <NavBar v-if="!embedded" />
    <el-container v-if="!embedded">
      <el-main>
        <div class="page-header">
          <h1>{{ t('message.title') }}</h1>
          <el-tag type="info">
            {{ userStore.isAdmin ? t('common.admin') : t('common.user') }}
          </el-tag>
        </div>

    <el-row :gutter="20" class="message-content">
      <el-col :xs="24" :md="8">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">{{ t('message.sendMessage') }}</span>
          </template>
          <el-form :model="sendForm" label-width="100px">
            <el-form-item :label="t('message.selectReceiver')">
              <el-select
                v-model="sendForm.receiverId"
                :placeholder="t('message.selectReceiver')"
                filterable
                style="width: 100%;"
              >
                <el-option
                  v-for="user in receiverOptions"
                  :key="user.id"
                  :label="user.nickname || user.username"
                  :value="user.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('message.subject')">
                <el-input
                  v-model="sendForm.subject"
                  :placeholder="t('message.subjectPlaceholder')"
                  :style="{ '--el-input-bg-color': '#1a1a1a', '--el-input-text-color': '#fff', 'background-color': '#1a1a1a' }"
                  class="dark-input"
                />
            </el-form-item>
            <el-form-item :label="t('message.content')">
              <el-input
                v-model="sendForm.content"
                type="textarea"
                :rows="6"
                :placeholder="t('message.messagePlaceholder')"
                style="--el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSend" :loading="sendLoading">
                {{ t('message.send') }}
              </el-button>
            </el-form-item>
          </el-form>
          <el-alert
            type="info"
            :closable="false"
            :title="t('message.onlyAdminToUser')"
          />
        </el-card>
      </el-col>
      <el-col :xs="24" :md="16">
        <el-card shadow="hover">
          <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="message-tabs">
            <el-tab-pane :label="t('message.inbox')" name="inbox">
              <el-table
                :data="inboxData.records"
                @row-click="handleRowClick"
                height="400"
                v-loading="inboxData.loading"
                :empty-text="t('message.noData')"
              >
                <el-table-column prop="senderName" :label="t('message.sender')" min-width="120" />
                <el-table-column prop="subject" :label="t('message.subject')" min-width="150" />
                <el-table-column
                  prop="createTime"
                  :label="t('message.sendTime')"
                  min-width="160"
                  :formatter="(_, __, value) => formatTime(value)"
                />
                <el-table-column
                  prop="read"
                  :label="t('message.status')"
                  width="100"
                >
                  <template #default="{ row }">
                    <el-tag :type="row.read ? 'success' : 'info'">
                      {{ row.read ? t('message.read') : t('message.unread') }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                class="pager"
                background
                layout="prev, pager, next"
                :page-size="inboxData.size"
                :current-page="inboxData.page"
                :total="inboxData.total"
                @current-change="page => changePage('inbox', page)"
              />
            </el-tab-pane>
            <el-tab-pane :label="t('message.outbox')" name="outbox">
              <el-table
                :data="outboxData.records"
                @row-click="handleRowClick"
                height="400"
                v-loading="outboxData.loading"
                :empty-text="t('message.noData')"
              >
                <el-table-column prop="receiverName" :label="t('message.receiver')" min-width="120" />
                <el-table-column prop="subject" :label="t('message.subject')" min-width="150" />
                <el-table-column
                  prop="createTime"
                  :label="t('message.sendTime')"
                  min-width="160"
                  :formatter="(_, __, value) => formatTime(value)"
                />
                <el-table-column
                  prop="read"
                  :label="t('message.status')"
                  width="100"
                >
                  <template #default="{ row }">
                    <el-tag :type="row.read ? 'success' : 'info'">
                      {{ row.read ? t('message.read') : t('message.unread') }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                class="pager"
                background
                layout="prev, pager, next"
                :page-size="outboxData.size"
                :current-page="outboxData.page"
                :total="outboxData.total"
                @current-change="page => changePage('outbox', page)"
              />
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="detailVisible"
      :title="selectedMessage?.subject || t('message.subject')"
      width="600px"
    >
      <div v-if="selectedMessage" class="message-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item :label="t('message.sender')">
            {{ selectedMessage.senderName }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('message.receiver')">
            {{ selectedMessage.receiverName }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('message.sendTime')">
            {{ formatTime(selectedMessage.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('message.status')">
            {{ selectedMessage.read ? t('message.read') : t('message.unread') }}
          </el-descriptions-item>
        </el-descriptions>
        <div class="message-body">
          <h4>{{ t('message.content') }}</h4>
          <p>{{ selectedMessage.content }}</p>
        </div>
      </div>
    </el-dialog>
      </el-main>
    </el-container>
    <!-- 嵌入模式（在AdminPanel中使用） -->
    <div v-if="embedded" class="embedded-message-center">
      <el-row :gutter="20" class="message-content">
        <el-col :xs="24" :md="8">
          <el-card shadow="hover">
            <template #header>
              <span class="card-title">{{ t('message.sendMessage') }}</span>
            </template>
            <el-form :model="sendForm" label-width="100px">
              <el-form-item :label="t('message.selectReceiver')">
                <el-select
                  v-model="sendForm.receiverId"
                  :placeholder="t('message.selectReceiver')"
                  filterable
                  style="width: 100%;"
                >
                  <el-option
                    v-for="user in receiverOptions"
                    :key="user.id"
                    :label="user.nickname || user.username"
                    :value="user.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item :label="t('message.subject')">
                <el-input
                  v-model="sendForm.subject"
                  :placeholder="t('message.subjectPlaceholder')"
                  :style="{ '--el-input-bg-color': '#1a1a1a', '--el-input-text-color': '#fff', 'background-color': '#1a1a1a' }"
                  class="dark-input"
                />
              </el-form-item>
              <el-form-item :label="t('message.content')">
                <el-input
                  v-model="sendForm.content"
                  type="textarea"
                  :rows="6"
                  :placeholder="t('message.messagePlaceholder')"
                  style="--el-input-bg-color: #1a1a1a; --el-input-text-color: #fff;"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSend" :loading="sendLoading">
                  {{ t('message.send') }}
                </el-button>
              </el-form-item>
            </el-form>
            <el-alert
              type="info"
              :closable="false"
              :title="t('message.onlyAdminToUser')"
            />
          </el-card>
        </el-col>
        <el-col :xs="24" :md="16">
          <el-card shadow="hover">
            <el-tabs v-model="activeTab" @tab-change="handleTabChange">
              <el-tab-pane :label="t('message.inbox')" name="inbox">
                <el-table
                  :data="inboxData.records"
                  @row-click="handleRowClick"
                  height="400"
                  v-loading="inboxData.loading"
                  :empty-text="t('message.noData')"
                >
                  <el-table-column prop="senderName" :label="t('message.sender')" min-width="120" />
                  <el-table-column prop="subject" :label="t('message.subject')" min-width="150" />
                  <el-table-column
                    prop="createTime"
                    :label="t('message.sendTime')"
                    min-width="160"
                    :formatter="(_, __, value) => formatTime(value)"
                  />
                  <el-table-column
                    prop="read"
                    :label="t('message.status')"
                    width="100"
                  >
                    <template #default="{ row }">
                      <el-tag :type="row.read ? 'success' : 'info'">
                        {{ row.read ? t('message.read') : t('message.unread') }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
                <el-pagination
                  class="pager"
                  background
                  layout="prev, pager, next"
                  :page-size="inboxData.size"
                  :current-page="inboxData.page"
                  :total="inboxData.total"
                  @current-change="page => changePage('inbox', page)"
                />
              </el-tab-pane>
              <el-tab-pane :label="t('message.outbox')" name="outbox">
                <el-table
                  :data="outboxData.records"
                  @row-click="handleRowClick"
                  height="400"
                  v-loading="outboxData.loading"
                  :empty-text="t('message.noData')"
                >
                  <el-table-column prop="receiverName" :label="t('message.receiver')" min-width="120" />
                  <el-table-column prop="subject" :label="t('message.subject')" min-width="150" />
                  <el-table-column
                    prop="createTime"
                    :label="t('message.sendTime')"
                    min-width="160"
                    :formatter="(_, __, value) => formatTime(value)"
                  />
                  <el-table-column
                    prop="read"
                    :label="t('message.status')"
                    width="100"
                  >
                    <template #default="{ row }">
                      <el-tag :type="row.read ? 'success' : 'info'">
                        {{ row.read ? t('message.read') : t('message.unread') }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
                <el-pagination
                  class="pager"
                  background
                  layout="prev, pager, next"
                  :page-size="outboxData.size"
                  :current-page="outboxData.page"
                  :total="outboxData.total"
                  @current-change="page => changePage('outbox', page)"
                />
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-col>
      </el-row>

      <el-dialog
        v-model="detailVisible"
        :title="selectedMessage?.subject || t('message.subject')"
        width="600px"
      >
        <div v-if="selectedMessage" class="message-detail">
          <el-descriptions :column="1" border>
            <el-descriptions-item :label="t('message.sender')">
              {{ selectedMessage.senderName }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('message.receiver')">
              {{ selectedMessage.receiverName }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('message.sendTime')">
              {{ formatTime(selectedMessage.createTime) }}
            </el-descriptions-item>
            <el-descriptions-item :label="t('message.status')">
              {{ selectedMessage.read ? t('message.read') : t('message.unread') }}
            </el-descriptions-item>
          </el-descriptions>
          <div class="message-body">
            <h4>{{ t('message.content') }}</h4>
            <p>{{ selectedMessage.content }}</p>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import api from '@/api'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  embedded: {
    type: Boolean,
    default: false
  }
})

const { t } = useI18n()
const userStore = useUserStore()

const sendForm = reactive({
  receiverId: null,
  subject: '',
  content: ''
})

const receiverOptions = ref([])
const sendLoading = ref(false)
const activeTab = ref('inbox')
const detailVisible = ref(false)
const selectedMessage = ref(null)

const inboxData = reactive({
  records: [],
  page: 1,
  size: 10,
  total: 0,
  loading: false
})

const outboxData = reactive({
  records: [],
  page: 1,
  size: 10,
  total: 0,
  loading: false
})

const loadReceivers = async () => {
  try {
    const endpoint = userStore.isAdmin ? '/users/regulars' : '/users/admins'
    const response = await api.get(endpoint)
    if (response.data.code === 200) {
      receiverOptions.value = response.data.data
    }
  } catch (error) {
    console.error('加载接收者失败', error)
  }
}

const loadMessages = async (type) => {
  const target = type === 'inbox' ? inboxData : outboxData
  target.loading = true
  try {
    const response = await api.get(`/messages/${type}`, {
      params: {
        userId: userStore.userInfo?.userId,
        page: target.page - 1,
        size: target.size
      }
    })
    if (response.data.code === 200) {
      const pageData = response.data.data
      target.records = pageData.content || []
      target.total = pageData.totalElements || 0
    }
  } catch (error) {
    console.error('加载消息失败', error)
  } finally {
    target.loading = false
  }
}

const handleTabChange = (tab) => {
  const name = typeof tab === 'string' ? tab : tab?.paneName || tab?.name || activeTab.value
  if (name === 'inbox') {
    loadMessages('inbox')
  } else {
    loadMessages('outbox')
  }
}

const changePage = (type, page) => {
  const target = type === 'inbox' ? inboxData : outboxData
  target.page = page
  loadMessages(type)
}

const handleSend = async () => {
  if (!sendForm.receiverId) {
    ElMessage.warning(t('message.receiverRequired'))
    return
  }
  if (!sendForm.content.trim()) {
    ElMessage.warning(t('message.contentRequired'))
    return
  }
  sendLoading.value = true
  try {
    const response = await api.post('/messages/send', {
      senderId: userStore.userInfo?.userId,
      receiverId: sendForm.receiverId,
      subject: sendForm.subject,
      content: sendForm.content
    })
    if (response.data.code === 200) {
      ElMessage.success(t('message.sendSuccess'))
      sendForm.subject = ''
      sendForm.content = ''
      loadMessages('outbox')
    } else {
      ElMessage.error(response.data.message || t('message.sendFailed'))
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || t('message.sendFailed'))
  } finally {
    sendLoading.value = false
  }
}

const handleRowClick = async (row) => {
  if (!row.read) {
    try {
      await api.put(`/messages/${row.id}/read`)
      row.read = true
    } catch (error) {
      console.error('标记已读失败', error)
    }
  }
  selectedMessage.value = { ...row }
  detailVisible.value = true
}

const formatTime = (value) => {
  if (!value) return ''
  return new Date(value).toLocaleString()
}

onMounted(() => {
  loadReceivers()
  loadMessages('inbox')
  loadMessages('outbox')
})
</script>

<style scoped>
.message-center {
  min-height: 100vh;
  background-color: #1a1a1a; /* 更亮的深色背景 */
  min-height: 100vh;
  background-color: #0a0a0a;
  color: #e0e0e0; /* 更亮的文字颜色 */
  position: relative;
  overflow: hidden;
}

/* 添加渐变背景效果 - 与CharacterList一致 */
.message-center::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at top right, rgba(255, 0, 140, 0.1) 0%, rgba(0, 242, 254, 0.1) 50%, transparent 100%);
  pointer-events: none;
  z-index: 0;
}

/* 内容容器 */
.el-container {
  position: relative;
  z-index: 1;
}

.embedded-message-center {
  padding: 0;
  position: relative;
  z-index: 1;
}

.page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
    margin-top: 20px;
    position: relative;
    padding-left: 10px;
  }

  .page-header::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 4px;
    height: 40px;
    background: linear-gradient(180deg, #ff008c, #00f2fe);
    border-radius: 2px;
  }

  .page-header h1 {
    margin: 0;
    font-size: 2.2rem;
    background: linear-gradient(90deg, #ff008c, #00f2fe);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    font-weight: bold;
  }

@keyframes glow {
  from {
    text-shadow: 0 0 5px rgba(255, 51, 160, 0.6), 0 0 10px rgba(255, 51, 160, 0.4);
  }
  to {
    text-shadow: 0 0 10px rgba(0, 204, 255, 0.6), 0 0 20px rgba(0, 204, 255, 0.4);
  }
}

.message-content {
  margin-top: 10px;
  position: relative;
  z-index: 1;
}

/* 卡片样式 - 更明亮 */
.el-card {
  background-color: rgba(40, 40, 40, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  transition: all 0.3s ease;
}

.el-card:hover {
  box-shadow: 0 8px 30px rgba(0, 204, 255, 0.2), 0 0 15px rgba(255, 51, 160, 0.15);
  border-color: rgba(255, 51, 160, 0.4);
}

.el-card__header {
  background-color: rgba(30, 30, 30, 0.7);
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
  color: #fff;
  font-weight: bold;
}

/* 表单样式 - 统一深色 */
.el-form-item__label {
    color: #e0e0e0;
    font-weight: bold;
  }

/* 统一输入框和选择框背景为深色 */
:deep(.el-input__wrapper),
:deep(.el-select) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  border-radius: 4px !important;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus),
:deep(.el-select:hover .el-input__wrapper),
:deep(.el-select:focus-within .el-input__wrapper) {
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

:deep(.el-input__placeholder),
:deep(.el-textarea__placeholder) {
  color: rgba(255, 255, 255, 0.6) !important;
}

:deep(.el-input__inner),
:deep(.el-textarea__inner) {
  color: #e0e0e0 !important;
  background-color: #1a1a1a !important;
  border: none !important;
}

/* 表格样式 - 与EntityManager统一 */
.el-table {
  background-color: transparent !important;
  color: #e0e0e0 !important;
}

/* 表头样式 */
:deep(.el-table__header-wrapper) {
  background-color: #2a2a2a !important;
}

:deep(.el-table th) {
  background-color: #2a2a2a !important;
  color: #e0e0e0 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1) !important;
}

/* 文本颜色样式 - 使标题和标签文本变为白色 */
.card-title {
  color: #fff !important;
  font-weight: bold;
}

/* 深色输入框专用样式 */
:deep(.dark-input .el-input__wrapper) {
  background-color: #1a1a1a !important;
}

:deep(.dark-input .el-input__inner) {
  background-color: #1a1a1a !important;
}

/* Tab标签样式 - 使收件箱和发件箱文本变为白色 */
.message-tabs :deep(.el-tabs__item) {
  color: #fff !important;
}

.message-tabs :deep(.el-tabs__item.is-active) {
  color: #fff !important;
  font-weight: bold;
}

/* 表格内容容器样式 */
.el-table__body-wrapper {
  background-color: rgba(30, 30, 30, 0.5);
}

/* 表格内容单元格样式 */
:deep(.el-table__body td) {
  background-color: rgba(80, 80, 80, 0.3) !important;
  color: #e0e0e0 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1) !important;
}

/* 确保所有行颜色统一 */
.el-table__body tr {
  background-color: transparent !important;
  transition: all 0.3s ease !important;
}

:deep(.el-table__row) {
  background-color: transparent;
}

:deep(.el-table__row > td) {
  background-color: rgba(80, 80, 80, 0.3);
}

/* 表格行悬停效果 */
:deep(.el-table__row:hover) td {
  background-color: rgba(40, 40, 40, 0.3) !important;
  color: #fff !important;
}

/* 输入框样式 - 与NavBar搜索框保持一致 */
.el-input {
  --el-input-bg-color: #1a1a1a;
  --el-input-text-color: #fff;
}

:deep(.el-input__wrapper) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
}

:deep(.el-input__inner) {
  background-color: #1a1a1a !important;
  color: #fff !important;
  border: none !important;
}

/* 聚焦状态样式 */
:deep(.el-input__wrapper.is-focus) {
  background-color: #2a2a2a !important;
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

:deep(.el-input__wrapper.is-focus .el-input__inner) {
  background-color: #2a2a2a !important;
}

/* 选择框样式 - 与NavBar保持一致 */
.el-select {
  --el-input-bg-color: #1a1a1a;
  --el-input-text-color: #fff;
}

:deep(.el-select__wrapper) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
}

:deep(.el-select__wrapper.is-focus) {
  background-color: #2a2a2a !important;
  border-color: #ff008c !important;
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2) !important;
}

:deep(.el-select__caret) {
  color: #ccc !important;
}

:deep(.el-select__placeholder),
:deep(.el-select__input) {
  color: #fff !important;
}

.el-table__empty-text {
  color: rgba(255, 255, 255, 0.6) !important;
}

/* 标签样式 - 更明亮 */
.el-tag {
  background: rgba(255, 255, 255, 0.15) !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  color: #fff !important;
}

.el-tag--success {
  background: rgba(0, 204, 255, 0.3) !important;
  border-color: rgba(0, 204, 255, 0.5) !important;
}

.el-tag--info {
  background: rgba(255, 51, 160, 0.3) !important;
  border-color: rgba(255, 51, 160, 0.5) !important;
}

/* 消息详情样式 - 更明亮 */
.message-detail {
  margin-top: 10px;
}

.message-body {
  margin-top: 15px;
  padding: 20px;
  background: rgba(50, 50, 50, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  backdrop-filter: blur(5px);
}

.message-body h4 {
  color: #fff;
  margin-bottom: 15px;
  font-size: 18px;
}

.message-body p {
    white-space: pre-wrap;
    line-height: 1.8;
    margin: 0;
    color: #e0e0e0;
  }

/* 分页样式 - 更明亮 */
.pager {
  margin-top: 15px;
  text-align: right;
}

.el-pagination button,
  .el-pagination span:not([class*='suffix']),
  .el-pagination__sizes .el-input__inner {
    color: #e0e0e0 !important;
  }

.el-pagination button:hover {
  color: #ff33a0 !important;
}

/* 修改为白底蓝字，使用更精确的选择器确保样式覆盖 */
:deep(.el-pagination.is-background .el-pager li) {
  color: #1890ff !important;
  background-color: #ffffff !important;
  border: 1px solid #d9d9d9 !important;
}

:deep(.el-pagination.is-background .el-pager li:hover:not(.disabled)) {
  background-color: #e6f7ff !important;
  color: #1890ff !important;
}

:deep(.el-pagination.is-background .el-pager li.active) {
  background-color: #1890ff !important;
  border-color: #1890ff !important;
  color: #ffffff !important;
}

/* 对话框样式 - 更明亮 */
.el-dialog {
  background-color: rgba(40, 40, 40, 0.95) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  border-radius: 12px !important;
  backdrop-filter: blur(20px) !important;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5) !important;
}

.el-dialog__header {
  background-color: rgba(30, 30, 30, 0.8) !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2) !important;
  color: #fff !important;
}

.el-dialog__title {
  color: #fff !important;
  background: linear-gradient(90deg, #ff33a0, #00ccff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 按钮样式 - 更明亮 */
.el-button--primary {
    background: rgba(255, 0, 140, 0.8);
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
    border: 1px solid rgba(255, 255, 255, 0.3);
    color: #fff;
    position: relative;
    overflow: hidden;
    transition: all 0.3s ease;
    font-weight: bold;
  }

  .el-button--primary::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
    transition: all 0.6s ease;
  }

  .el-button--primary:hover::before {
    left: 100%;
  }

  .el-button--primary:hover {
    background: rgba(255, 0, 140, 0.9);
    border-color: rgba(255, 0, 140, 0.6);
    box-shadow: 0 5px 15px rgba(255, 0, 140, 0.4);
    transform: translateY(-2px);
  }

.el-button--primary::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: all 0.6s ease;
}

.el-button--primary:hover::before {
  left: 100%;
}

.el-button {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  backdrop-filter: blur(5px);
  transition: all 0.3s ease;
}

.el-button:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
}

/* 警告框样式 - 更明亮 */
.el-alert {
  background-color: rgba(0, 204, 255, 0.2) !important;
  border: 1px solid rgba(0, 204, 255, 0.4) !important;
  color: #fff !important;
}

/* 描述列表样式 - 更明亮 */
.el-descriptions {
  color: #fff !important;
}

.el-descriptions__label {
  color: rgba(255, 255, 255, 0.9) !important;
  font-weight: 500 !important;
}

.el-descriptions__content {
  color: #fff !important;
}

.el-descriptions.is-bordered .el-descriptions__row,
.el-descriptions.is-bordered .el-descriptions__cell {
  border-color: rgba(255, 255, 255, 0.2) !important;
}
</style>


