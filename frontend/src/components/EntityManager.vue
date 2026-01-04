<template>
  <div class="entity-manager">
    <!-- 工具栏 -->
    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        :placeholder="t('admin.searchPlaceholder')"
        style="width: 300px; margin-right: 10px;"
        clearable
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="loadData">
        <el-icon><Refresh /></el-icon>
        {{ t('admin.refresh') }}
      </el-button>
      <el-button 
        v-if="!disableCreate"
        type="success" 
        @click="handleCreate"
      >
        <el-icon><Plus /></el-icon>
        {{ t('admin.add') }}
      </el-button>
      <el-button 
        type="danger" 
        :disabled="selectedRows.length === 0"
        @click="handleBatchDelete"
      >
        <el-icon><Delete /></el-icon>
        {{ t('admin.batchDelete') }} ({{ selectedRows.length }})
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-table
      :data="tableData"
      v-loading="loading"
      @selection-change="handleSelectionChange"
      border
      style="width: 100%; margin-top: 20px;"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column
        v-for="col in columns"
        :key="col.prop"
        :prop="col.prop"
        :label="col.label"
        :width="col.width"
        :min-width="col.minWidth"
      >
        <template #default="{ row }">
          <span v-if="col.prop === 'createTime' || col.prop === 'updateTime'">
            {{ formatDateTime(row[col.prop]) }}
          </span>
          <span v-else-if="col.prop === 'imageUrl' || col.prop === 'coverUrl'">
            <el-image
              v-if="row[col.prop]"
              :src="row[col.prop]"
              style="width: 50px; height: 50px;"
              fit="cover"
              :preview-src-list="[row[col.prop]]"
            />
            <span v-else>-</span>
          </span>
          <span v-else>{{ row[col.prop] || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="t('admin.actions')" width="200" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="!disableEdit"
            type="primary"
            size="small"
            @click="handleEdit(row)"
          >
            {{ t('admin.edit') }}
          </el-button>
          <el-button
            type="danger"
            size="small"
            @click="handleDelete(row)"
          >
            {{ t('admin.delete') }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :page-sizes="[10, 20, 50, 100]"
      :total="pagination.total"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px; justify-content: flex-end;"
      @size-change="loadData"
      @current-change="loadData"
    />

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="resetForm"
      :lock-scroll="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        style="max-height: 60vh; overflow-y: auto;"
      >
        <el-form-item
          v-for="field in formFields"
          :key="field.prop"
          :label="field.label"
          :prop="field.prop"
        >
          <!-- 输入框 -->
          <el-input
            v-if="field.type === 'input'"
            v-model="formData[field.prop]"
            :disabled="field.disabled"
            :placeholder="field.placeholder"
          />
          <!-- 数字输入框 -->
          <el-input-number
            v-else-if="field.type === 'number'"
            v-model="formData[field.prop]"
            :disabled="field.disabled"
            :min="field.min || 0"
            :max="field.max"
            :step="field.step || 1"
            style="width: 100%;"
          />
          <!-- 文本域 -->
          <el-input
            v-else-if="field.type === 'textarea'"
            v-model="formData[field.prop]"
            type="textarea"
            :rows="field.rows || 3"
            :disabled="field.disabled"
            :placeholder="field.placeholder"
          />
          <!-- 日期选择器 -->
          <el-date-picker
            v-else-if="field.type === 'date'"
            v-model="formData[field.prop]"
            type="date"
            :disabled="field.disabled"
            style="width: 100%;"
            value-format="YYYY-MM-DD"
          />
          <!-- 选择器 -->
          <el-select
            v-else-if="field.type === 'select'"
            v-model="formData[field.prop]"
            :disabled="field.disabled"
            style="width: 100%;"
          >
            <el-option
              v-for="option in field.options"
              :key="option"
              :label="option"
              :value="option"
            />
          </el-select>
          <!-- 图片上传 -->
          <div v-else-if="field.type === 'image'" style="width: 100%;">
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :on-success="(response) => handleImageUploadSuccess(field.prop, response)"
              :on-error="handleImageUploadError"
              :before-upload="beforeImageUpload"
              :show-file-list="false"
              accept="image/*"
            >
              <el-button type="primary">选择图片</el-button>
              <template #tip>
                <div class="el-upload__tip">
                  支持 jpg/png/gif/webp 格式，文件大小不超过 5MB
                </div>
              </template>
            </el-upload>
            <div v-if="formData[field.prop]" style="margin-top: 10px;">
              <el-image
                :src="formData[field.prop]"
                style="width: 200px; height: 200px; object-fit: cover; border-radius: 4px;"
                fit="cover"
                :preview-src-list="[formData[field.prop]]"
              />
              <div style="margin-top: 10px;">
                <el-input
                  v-model="formData[field.prop]"
                  placeholder="或直接输入图片URL"
                  style="width: 100%;"
                />
                <el-button
                  type="danger"
                  size="small"
                  style="margin-top: 5px;"
                  @click="formData[field.prop] = ''"
                >
                  清除图片
                </el-button>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('admin.cancel') }}</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ t('admin.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete } from '@element-plus/icons-vue'
import api from '@/api'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  entityType: {
    type: String,
    required: true
  },
  columns: {
    type: Array,
    required: true
  },
  formFields: {
    type: Array,
    required: true
  },
  title: {
    type: String,
    default: ''
  },
  disableCreate: {
    type: Boolean,
    default: false
  },
  disableEdit: {
    type: Boolean,
    default: false
  }
})

const { t } = useI18n()
const userStore = useUserStore()

const loading = ref(false)
const submitting = ref(false)
const searchKeyword = ref('')
const tableData = ref([])
const selectedRows = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const isEdit = ref(false)
const currentId = ref(null)

const pagination = reactive({
  page: 1, // Element Plus 分页从1开始
  size: 20,
  total: 0
})

const formData = ref({})
const formRules = computed(() => {
  const rules = {}
  props.formFields.forEach(field => {
    if (field.required) {
      rules[field.prop] = [
        { required: true, message: `${field.label}不能为空`, trigger: 'blur' }
      ]
    }
  })
  return rules
})

const loadData = async (param = false) => {
  loading.value = true
  try {
    // 处理分页组件传递的参数
    // 如果是布尔值，表示是否重置页码
    if (typeof param === 'boolean') {
      if (param) {
        pagination.page = 1
      }
    }
    // 注意：不需要手动处理页码和页面大小的更新，因为
    // v-model:current-page 和 v-model:page-size 已经自动更新了pagination对象
    
    // 确保页码至少为1，然后转换为后端从0开始的页码
    const pageIndex = Math.max(1, pagination.page) - 1
    const params = {
      page: pageIndex, // 后端从0开始
      size: pagination.size
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    const response = await api.get(`/admin/${props.entityType}`, { params })
    if (response.data.code === 200) {
      const data = response.data.data
      tableData.value = data.content || []
      pagination.total = data.totalElements || 0
      
      // 如果当前页没有数据且不是第一页，且有总数据，跳转到第一页
      if (tableData.value.length === 0 && pagination.page > 1 && pagination.total > 0) {
        pagination.page = 1
        // 使用 setTimeout 避免递归调用导致的潜在问题
        setTimeout(() => {
          loadData(false)
        }, 100)
        return
      }
    } else {
      ElMessage.error(response.data.message || '加载失败')
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    const errorMessage = error.response?.data?.message || error.message || '加载失败'
    ElMessage.error(errorMessage)
    // 如果是因为页码错误，重置到第一页
    if (errorMessage.includes('page index') || errorMessage.includes('Page index')) {
      pagination.page = 1
      setTimeout(() => {
        loadData(false)
      }, 100)
    }
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  isEdit.value = false
  currentId.value = null
  dialogTitle.value = t('admin.add') + props.title
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  currentId.value = row.id
  dialogTitle.value = t('admin.edit') + props.title
  
  try {
    const response = await api.get(`/admin/${props.entityType}/${row.id}`)
    if (response.data.code === 200) {
      formData.value = { ...response.data.data }
      // 处理日期格式
      props.formFields.forEach(field => {
        if (field.type === 'date' && formData.value[field.prop]) {
          // 如果已经是字符串格式，直接使用；否则转换为字符串
          if (typeof formData.value[field.prop] === 'string') {
            formData.value[field.prop] = formData.value[field.prop].split('T')[0]
          }
        }
      })
      dialogVisible.value = true
    } else {
      ElMessage.error(response.data.message || '加载失败')
    }
  } catch (error) {
    console.error('加载详情失败:', error)
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      t('admin.deleteConfirm', { name: row.name || row.title || row.username || '该项' }),
      t('admin.warning'),
      {
        confirmButtonText: t('admin.confirm'),
        cancelButtonText: t('admin.cancel'),
        type: 'warning'
      }
    )
    
    const response = await api.delete(`/admin/${props.entityType}/${row.id}`)
    if (response.data.code === 200) {
      ElMessage.success(t('admin.deleteSuccess'))
      loadData()
    } else {
      ElMessage.error(response.data.message || t('admin.deleteFailed'))
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.response?.data?.message || t('admin.deleteFailed'))
    }
  }
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning(t('admin.selectFirst'))
    return
  }
  
  try {
    await ElMessageBox.confirm(
      t('admin.batchDeleteConfirm', { count: selectedRows.value.length }),
      t('admin.warning'),
      {
        confirmButtonText: t('admin.confirm'),
        cancelButtonText: t('admin.cancel'),
        type: 'warning'
      }
    )
    
    const ids = selectedRows.value.map(row => row.id)
    const response = await api.delete(`/admin/${props.entityType}/batch`, { data: ids })
    if (response.data.code === 200) {
      ElMessage.success(t('admin.batchDeleteSuccess'))
      selectedRows.value = []
      loadData()
    } else {
      ElMessage.error(response.data.message || t('admin.batchDeleteFailed'))
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error(error.response?.data?.message || t('admin.batchDeleteFailed'))
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitting.value = true
    
    let response
    if (isEdit.value) {
      response = await api.put(`/admin/${props.entityType}/${currentId.value}`, formData.value)
    } else {
      response = await api.post(`/admin/${props.entityType}`, formData.value)
    }
    
    if (response.data.code === 200) {
      ElMessage.success(isEdit.value ? t('admin.updateSuccess') : t('admin.createSuccess'))
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(response.data.message || (isEdit.value ? t('admin.updateFailed') : t('admin.createFailed')))
    }
  } catch (error) {
    if (error !== false) { // 表单验证失败会返回false
      console.error('提交失败:', error)
      ElMessage.error(error.response?.data?.message || (isEdit.value ? t('admin.updateFailed') : t('admin.createFailed')))
    }
  } finally {
    submitting.value = false
  }
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const resetForm = () => {
  formData.value = {}
  props.formFields.forEach(field => {
    if (field.type === 'number') {
      formData.value[field.prop] = 0
    } else {
      formData.value[field.prop] = ''
    }
  })
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleSearch = () => {
  // 搜索时重置到第一页
  pagination.page = 1
  loadData(false)
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 图片上传相关
const uploadUrl = computed(() => {
  return '/api/upload/image'
})

const uploadHeaders = computed(() => {
  const headers = {}
  if (userStore.token) {
    headers['Authorization'] = `Bearer ${userStore.token}`
  }
  return headers
})

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleImageUploadSuccess = (prop, response) => {
  if (response.code === 200) {
    formData.value[prop] = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

const handleImageUploadError = () => {
  ElMessage.error('图片上传失败')
}

onMounted(() => {
  loadData(false)
})

defineExpose({
  loadData
})
</script>

<style scoped>
.entity-manager {
  background: rgba(30, 30, 30, 0.8);
  padding: 20px;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  gap: 10px;
}

/* 深色主题输入框样式 */
:deep(.el-input__wrapper) {
  background-color: #1a1a1a;
  border-color: rgba(255, 255, 255, 0.1);
  color: #fff;
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover) {
  border-color: rgba(255, 0, 140, 0.5);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(255, 0, 140, 0.2);
  border-color: #ff008c;
}

:deep(.el-input__inner) {
  color: #e0e0e0;
}

/* 深色主题按钮样式 */
:deep(.el-button) {
  border-color: rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
  background-color: transparent;
  transition: all 0.3s;
}

:deep(.el-button:hover) {
  border-color: #ff008c;
  color: #ff008c;
}

:deep(.el-button--primary) {
  background-color: #ff008c;
  border-color: #ff008c;
  color: #fff;
}

:deep(.el-button--primary:hover) {
  background-color: #ff3399;
  border-color: #ff3399;
  color: #fff;
}

:deep(.el-button--success) {
  background-color: #4CAF50;
  border-color: #4CAF50;
  color: #fff;
}

:deep(.el-button--danger) {
  background-color: #f56c6c;
  border-color: #f56c6c;
  color: #fff;
}

/* 深色主题表格样式 */
:deep(.el-table) {
  background-color: transparent;
  color: #e0e0e0;
}

:deep(.el-table__header-wrapper) {
  background-color: #2a2a2a;
}

:deep(.el-table th) {
  background-color: #2a2a2a !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
}

/* 确保固定列的表头也显示深灰色背景 */
:deep(.el-table__fixed-right .el-table__header-wrapper) {
  background-color: #2a2a2a !important;
}

:deep(.el-table__fixed-right .el-table th) {
  background-color: #2a2a2a !important;
}

:deep(.el-table__body-wrapper) {
  background-color: rgba(30, 30, 30, 0.5);
}

:deep(.el-table__body td) {
  background-color: rgba(80, 80, 80, 0.3);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
}

/* 确保所有行颜色统一 */
:deep(.el-table__row) {
  background-color: transparent;
}

:deep(.el-table__row > td) {
  background-color: rgba(80, 80, 80, 0.3);
}

/* 修复表格行悬停效果 */
:deep(.el-table__row:hover) td {
  background-color:  rgba(40, 40, 40, 0.3)!important;
  color: #fff !important;
}

/* 深色主题分页样式 */
:deep(.el-pagination) {
  color: #e0e0e0;
}

/* 标准Element Plus分页类名 */
:deep(.el-pagination__prev),
:deep(.el-pagination__next),
:deep(.el-pagination__item) {
  background-color: rgba(40, 40, 40, 0.7);
  border-color: rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
}

:deep(.el-pagination__prev:hover),
:deep(.el-pagination__next:hover),
:deep(.el-pagination__item:hover) {
  border-color: #ff008c;
  color: #ff008c;
}

:deep(.el-pagination__item.is-active) {
  background-color: #ff008c;
  border-color: #ff008c;
  color: #fff;
}

/* 特定分页类名 - 确保用户提到的元素正常工作 */
:deep(.btn-prev),
:deep(.btn-next),
:deep(.btn-pager) {
  background-color: rgba(40, 40, 40, 0.7) !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #e0e0e0 !important;
  min-width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

:deep(.btn-prev:hover:not(:disabled)),
:deep(.btn-next:hover:not(:disabled)),
:deep(.btn-pager:hover:not(:disabled)) {
  background-color: rgba(40, 40, 40, 0.9) !important;
  border-color: #ff008c !important;
  color: #ff008c !important;
}

:deep(.btn-pager.is-active) {
  background-color: #ff008c !important;
  border-color: #ff008c !important;
  color: #fff !important;
}

:deep(.btn-prev:disabled),
:deep(.btn-next:disabled) {
  opacity: 0.5 !important;
  cursor: not-allowed !important;
}

/* 跳转输入框和文本样式 */
:deep(.el-pagination__jump),
:deep(.el-pagination_jump.is-last) {
  color: #e0e0e0 !important;
}

:deep(.el-pagination__jump .el-input__wrapper) {
  background-color: rgba(40, 40, 40, 0.7) !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
}

:deep(.el-pagination__jump .el-input__inner) {
  color: #e0e0e0 !important;
}

/* 深色主题对话框样式 */
:deep(.el-dialog) {
  background-color: rgba(30, 30, 30, 0.95);
  border-color: rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

:deep(.el-dialog__title) {
  color: #fff;
}

:deep(.el-dialog__footer) {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

/* 深色主题表单样式 */
:deep(.el-form-item__label) {
  color: #e0e0e0;
}

:deep(.el-input-number) {
  background-color: #1a1a1a;
  border-color: rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
}

:deep(.el-input-number__decrease),
:deep(.el-input-number__increase) {
  background-color: rgba(40, 40, 40, 0.7);
  border-color: rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
}

:deep(.el-date-editor) {
  background-color: #1a1a1a;
  border-color: rgba(255, 255, 255, 0.1);
}

:deep(.el-select) {
  background-color: #1a1a1a;
}

:deep(.el-select__wrapper) {
  background-color: #1a1a1a;
  border-color: rgba(255, 255, 255, 0.1);
}

:deep(.el-select__option) {
  background-color: #1a1a1a;
  color: #e0e0e0;
}

:deep(.el-select__option:hover) {
  background-color: rgba(255, 0, 140, 0.2);
}

:deep(.el-select__option.is-selected) {
  background-color: #ff008c;
  color: #fff;
}

/* 深色主题上传组件样式 */
:deep(.el-upload__tip) {
  color: #888;
}
</style>

