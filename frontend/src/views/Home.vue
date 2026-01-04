<template>
  <div class="home">
    <NavBar />
    <el-container>
      <el-main>
        <!-- 轮播图 -->
        <el-carousel height="400px" class="banner">
          <el-carousel-item v-for="item in banners" :key="item.id">
            <div class="banner-item" :style="{ backgroundImage: `url(${item.image})` }">
              <div class="banner-content">
                <h2>{{ item.title }}</h2>
                <p>{{ item.subtitle }}</p>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>

        <!-- 热门人物 -->
        <section class="section">
          <h2 class="section-title">{{ t('home.popularCharacters') }}</h2>
          <el-row :gutter="20">
            <el-col :span="6" v-for="character in popularCharacters" :key="character.id">
              <el-card class="character-card" @click="goToDetail(character.id)">
                <img 
                  :src="character.imageUrl || '/placeholder.png'" 
                  class="character-image"
                  @error="handleImageError"
                  alt="character.name"
                />
                <div class="character-info">
                  <h3>{{ character.name }}</h3>
                  <p>{{ character.originWork }}</p>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </section>

        <!-- 最新电影 -->
        <section class="section">
          <h2 class="section-title">{{ t('home.latestMovies') }}</h2>
          <el-row :gutter="20">
            <el-col :span="6" v-for="movie in latestMovies" :key="movie.id">
              <el-card class="media-card">
                <img :src="movie.coverUrl || '/placeholder.png'" class="media-image" />
                <div class="media-info">
                  <h3>{{ movie.title }}</h3>
                  <p>{{ movie.releaseDate }}</p>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </section>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import NavBar from '@/components/NavBar.vue'
import api from '@/api'

const { t } = useI18n()

const router = useRouter()
const popularCharacters = ref([])
const latestMovies = ref([])
const banners = ref([
  { id: 1, title: '欢迎来到动漫世界', subtitle: '探索精彩的动漫人物世界', image: '/banners/banner1.jpg' },
  { id: 2, title: '发现热门动漫作品', subtitle: '浏览最新最热的动漫内容', image: '/banners/banner2.jpg' },
  { id: 3, title: '体验精彩游戏', subtitle: '畅玩各类动漫主题游戏', image: '/banners/banner3.jpg' }
])

const goToDetail = (id) => {
  router.push(`/characters/${id}`)
}

const handleImageError = (event) => {
  // 图片加载失败时使用占位符
  event.target.src = 'https://via.placeholder.com/300x400/CCCCCC/666666?text=No+Image'
}

const loadPopularCharacters = async () => {
  try {
    const response = await api.get('/characters/popular?page=0&size=8')
    if (response.data.code === 200) {
      popularCharacters.value = response.data.data.content
    }
  } catch (error) {
    console.error('加载热门人物失败:', error)
  }
}

const loadLatestMovies = async () => {
  try {
    const response = await api.get('/movies/latest?page=0&size=8')
    if (response.data.code === 200) {
      latestMovies.value = response.data.data.content
    }
  } catch (error) {
    console.error('加载最新电影失败:', error)
  }
}

onMounted(() => {
  loadPopularCharacters()
  loadLatestMovies()
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  background-color: #0a0a0a;
  color: #fff;
  padding-bottom: 50px;
}

.banner {
  margin-bottom: 40px;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 0 30px rgba(255, 0, 140, 0.3);
}

.banner-item {
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.banner-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, rgba(0, 0, 0, 0.8), rgba(0, 0, 0, 0.4));
}

.banner-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
  text-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

.banner-content h2 {
  font-size: 48px;
  margin-bottom: 10px;
  font-weight: bold;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  text-shadow: 0 0 10px rgba(255, 0, 140, 0.3), 0 0 20px rgba(0, 242, 254, 0.2);
}

@keyframes glow {
  from {
    text-shadow: 0 0 10px rgba(255, 0, 140, 0.7), 0 0 20px rgba(0, 242, 254, 0.5);
  }
  to {
    text-shadow: 0 0 20px rgba(255, 0, 140, 0.9), 0 0 30px rgba(0, 242, 254, 0.7);
  }
}

.section {
  margin-bottom: 50px;
  padding: 0 20px;
}

.section-title {
  font-size: 28px;
  margin-bottom: 20px;
  color: #fff;
  font-weight: bold;
  position: relative;
  display: inline-block;
  padding-bottom: 10px;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
  border-radius: 3px;
}

.character-card,
.media-card {
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #1a1a1a;
  border: none;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.5);
  position: relative;
}

.character-card:hover,
.media-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 10px 25px rgba(255, 0, 140, 0.3);
}

.character-card::before,
.media-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #ff008c, #00f2fe);
}

.character-image,
.media-image {
  width: 100%;
  height: 250px;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.character-card:hover .character-image,
.media-card:hover .media-image {
  transform: scale(1.05);
}

.character-info,
.media-info {
  padding: 15px;
  background-color: #1a1a1a;
}

.character-info h3,
.media-info h3 {
  font-size: 18px;
  margin-bottom: 8px;
  color: #fff;
  font-weight: bold;
}

.character-info p,
.media-info p {
  color: #ccc;
  font-size: 14px;
}
</style>

