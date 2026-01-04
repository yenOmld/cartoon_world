<template>
  <div class="character-detail">
    <NavBar />
    <el-container>
      <el-main v-loading="loading">
        <div v-if="character" class="detail-content">
          <!-- 基本信息 -->
          <el-card class="info-card">
            <el-row :gutter="20">
              <el-col :span="6">
                <img 
                  :src="character.imageUrl || '/placeholder.png'" 
                  class="character-avatar"
                  @error="handleImageError"
                  :alt="character.name"
                />
              </el-col>
              <el-col :span="18">
                <h1>{{ character.name }}</h1>
                <p v-if="character.nameEn" class="name-en">{{ character.nameEn }}</p>
                <el-descriptions :column="2" border>
                  <el-descriptions-item :label="t('character.category')">
                    {{ character.category }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="t('character.originWork')">
                    {{ character.originWork }}
                  </el-descriptions-item>
                  <el-descriptions-item label="生日">
                    {{ character.birthDate }}
                  </el-descriptions-item>
                  <el-descriptions-item label="热度">
                    {{ character.popularity }}
                  </el-descriptions-item>
                </el-descriptions>
                <div class="description">
                  <h3>{{ t('character.description') }}</h3>
                  <p style="white-space: pre-wrap; line-height: 1.8;">{{ character.description }}</p>
                </div>
              </el-col>
            </el-row>
          </el-card>

        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import NavBar from '@/components/NavBar.vue'
import api from '@/api'

const { t } = useI18n()

const route = useRoute()
const character = ref(null)
const loading = ref(true)

const loadCharacterDetail = async () => {
  try {
    const id = route.params.id
    const response = await api.get(`/characters/${id}`)
    if (response.data.code === 200) {
      character.value = response.data.data
    }
  } catch (error) {
    console.error('加载人物详情失败:', error)
  } finally {
    loading.value = false
  }
}

const handleImageError = (event) => {
  // 图片加载失败时使用占位符
  event.target.src = 'https://via.placeholder.com/300x400/CCCCCC/666666?text=No+Image'
}

onMounted(() => {
  loadCharacterDetail()
})
</script>

<style scoped>
.character-detail {
  min-height: 100vh;
  background-color: #0a0a0a;
  color: #fff;
  padding-bottom: 50px;
}

.detail-content {
  max-width: 1200px;
  margin: 0 auto;
}

.info-card {
  margin-bottom: 30px;
  background-color: #1a1a1a;
  border: none;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.5);
  position: relative;
}

.info-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
}

.character-avatar {
  width: 100%;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  transition: transform 0.5s ease;
}

.character-avatar:hover {
  transform: scale(1.03);
}

h1 {
  font-size: 32px;
  margin-bottom: 10px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  font-weight: bold;
}

.name-en {
  color: #ccc;
  font-size: 18px;
  margin-bottom: 20px;
  font-style: italic;
}

.el-descriptions {
  background-color: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

/* 美化描述表格主体 */
:deep(.el-descriptions__body) {
  display: contents;
}

/* 美化行和单元格 */
:deep(.el-descriptions__row) {
  display: contents;
}

:deep(.el-descriptions__cell) {
  padding: 12px 16px !important;
  transition: background-color 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

:deep(.el-descriptions__cell:hover) {
  background-color: rgba(255, 255, 255, 0.08);
}

/* 美化标签单元格 */
:deep(.el-descriptions__label) {
  color: #00f2fe !important;
  font-weight: bold;
  background-color: rgba(0, 242, 254, 0.05) !important;
  border-right: 1px solid rgba(255, 255, 255, 0.1) !important;
  font-size: 14px;
}

/* 美化内容单元格 */
:deep(.el-descriptions__content) {
  color: #fff !important;
  background-color: rgba(255, 255, 255, 0.03) !important;
  font-size: 14px;
  line-height: 1.6;
}

/* 美化边框 */
:deep(.el-descriptions.is-bordered) {
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

:deep(.el-descriptions.is-bordered .el-descriptions__row:last-child .el-descriptions__cell) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.description {
  margin-top: 25px;
  padding: 20px;
  background-color: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  border-left: 4px solid #ff008c;
}

.description h3 {
  color: #fff;
  margin-bottom: 15px;
  font-size: 20px;
}

.description p {
  color: #ddd;
  line-height: 1.8;
}

.related-card {
  margin-bottom: 30px;
  background-color: #1a1a1a;
  border: none;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.5);
}

.related-card .el-card__header {
  background-color: rgba(255, 255, 255, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  color: #fff;
}

.movie-card,
.game-card {
  cursor: pointer;
  background-color: #222;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
  position: relative;
}

.movie-card:hover,
.game-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 10px 25px rgba(255, 0, 140, 0.3);
}

.movie-card::before,
.game-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
}

.movie-image,
.game-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.movie-card:hover .movie-image,
.game-card:hover .game-image {
  transform: scale(1.05);
}
</style>

