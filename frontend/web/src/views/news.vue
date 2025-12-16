<template>
  <div class="page-wrapper">
    <nav1 />
    <nav2 />

    <div class="news-container">
      <div class="news-grid">
        <div v-for="news in processedNewsList" :key="news.id" class="news-card" @click="openNewsDetail(news.id)">
          <div class="card-image-box">
            <img :src="news.coverImg" alt="news cover" loading="lazy" />
          </div>

          <div class="news-meta-row">
            <div class="author-box">
              <img :src="news.avatar" class="author-avatar" />
              <span class="news-author">{{ news.author || 'MeowAdmin' }}</span>
            </div>
            <span class="news-time">{{ formatDate(news.publishTime) }}</span>
          </div>

          <div class="news-content">
            <h3 class="news-title" v-html="news.title"></h3>
            <p class="news-summary" v-html="truncateSummary(news.summary)"></p>
          </div>

          <div class="card-footer">
            <button class="read-btn">阅读全文</button>
          </div>
        </div>
      </div>

      <div class="pagination">
        <el-pagination
          v-if="pagination.total > 0"
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[9, 18, 45]"
          layout="prev, pager, next"
          background
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>

    <transition name="fade">
      <div v-if="showDetail" class="modal-overlay" @click.self="closeDetail">
        <div class="modal-content">
          <button class="close-btn" @click="closeDetail">&times;</button>
          <div class="detail-header">
             <h2 v-html="detailNews.title"></h2>
             <div class="detail-meta">
               <span>{{ detailNews.author }}</span>
               <span>{{ detailNews.publishTime }}</span>
             </div>
          </div>
          <div class="detail-body" v-html="detailNews.content"></div>
        </div>
      </div>
    </transition>

    <buttom2 />
  </div>
</template>

<script setup>
import nav1 from '@/components/nav1.vue';
import nav2 from '@/components/nav2.vue';
import buttom2 from '@/components/buttom2.vue';
import { ref, onMounted, computed } from 'vue';
import { newsArticlesPage, newsArticlesGetInfo } from '@/api/admin/newsArticles.js';

// 状态定义
const newsList = ref([]);
const showDetail = ref(false);
const detailNews = ref({});
const pagination = ref({
  pageNum: 1,
  pageSize: 9,
  total: 0
});

// 图片占位符
const catImages = [
  'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=500&q=80',
  'https://images.unsplash.com/photo-1573865526739-10659fec78a5?w=500&q=80',
  'https://images.unsplash.com/photo-1495360019602-e05980bf5490?w=500&q=80',
  'https://images.unsplash.com/photo-1533738363-b7f9aef128ce?w=500&q=80',
  'https://images.unsplash.com/photo-1592194996308-7b43878e84a6?w=500&q=80'
];

const processedNewsList = computed(() => {
  return newsList.value.map((item, index) => ({
    ...item,
    coverImg: item.img || catImages[index % catImages.length],
    avatar: `https://api.dicebear.com/7.x/avataaars/svg?seed=${item.author || index}`,
  }));
});

onMounted(async () => {
  fetchNewsList();
});

const fetchNewsList = async () => {
  try {
    const params = {
      pageNum: pagination.value.pageNum,
      pageSize: pagination.value.pageSize,
    };
    const response = await newsArticlesPage(params);
    if (response.code === 200) {
      newsList.value = response.data.data;
      pagination.value.total = response.data.total;
    }
  } catch (error) {
    console.error('获取新闻列表失败:', error);
  }
};

const openNewsDetail = async (id) => {
  try {
    const response = await newsArticlesGetInfo(id);
    if (response.code === 200) {
      detailNews.value = response.data;
      showDetail.value = true;
      document.body.style.overflow = 'hidden';
    }
  } catch (error) {
    console.error('获取新闻详情失败:', error);
  }
};

const closeDetail = () => {
  showDetail.value = false;
  document.body.style.overflow = '';
};

const handlePageChange = (currentPage) => {
  pagination.value.pageNum = currentPage;
  fetchNewsList();
};

const handleSizeChange = (pageSize) => {
  pagination.value.pageSize = pageSize;
  fetchNewsList();
};

const formatDate = (timeStr) => {
  if (!timeStr) return '';
  return timeStr.split(' ')[0];
};

const truncateSummary = (summary) => {
  if (!summary) return '暂无摘要...';
  const text = summary.replace(/<[^>]+>/g, "");
  return text.length > 40 ? text.substring(0, 40) + '...' : text;
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800&display=swap');

.page-wrapper {
  background-color: #FFF8F0;
  /* 调整背景圆点大小，使其更细腻 */
  background-image: radial-gradient(#F3E5D8 15%, transparent 16%), radial-gradient(#F3E5D8 15%, transparent 16%);
  background-size: 40px 40px;
  background-position: 0 0, 20px 20px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.news-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  flex: 1;
  width: 100%; /* 确保容器宽度 */
  box-sizing: border-box;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h2 {
  font-family: 'Nunito', sans-serif;
  color: #5D4037;
  font-size: 30px;
  font-weight: 800;
  margin-bottom: 8px;
}

.page-header p {
  color: #8D6E63;
  font-size: 15px;
}

/* --- 网格布局修改 --- */
.news-grid {
  display: grid;
  /* 核心修改：强制每行3列，每列平分空间 */
  grid-template-columns: repeat(3, 1fr);
  gap: 25px; /* 间距 */
}

/* 如果屏幕太小，自动变为2列或1列（响应式适配） */
@media (max-width: 900px) {
  .news-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .news-grid {
    grid-template-columns: 1fr;
  }
}

/* --- 卡片样式 --- */
.news-card {
  background-color: #ffffff;
  border-radius: 16px; /* 稍微减小圆角 */
  padding: 15px;
  box-shadow: 0 5px 15px rgba(141, 110, 99, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  border: 1px solid #FFF3E0;
  height: 100%; /* 确保卡片高度一致 */
  box-sizing: border-box;
}

.news-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 25px rgba(141, 110, 99, 0.12);
}

/* 1. 图片区域 - 减小高度 */
.card-image-box {
  width: 100%;
  height: 180px; /* 原来是 220px，改小一点让卡片更紧凑 */
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 12px;
}

.card-image-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.news-card:hover .card-image-box img {
  transform: scale(1.05);
}

/* 2. Meta 信息 */
.news-meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 12px;
  color: #9E9E9E;
}

.author-box {
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-avatar {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #eee;
}

.news-author {
  color: #795548;
  font-weight: 600;
}

/* 3. 文字内容 */
.news-content {
  flex: 1;
  margin-bottom: 15px;
}

.news-title {
  font-size: 16px; /* 字体改小一点点 */
  color: #3E2723;
  font-weight: 800;
  margin-bottom: 6px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-summary {
  font-size: 13px;
  color: #8D6E63;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 4. 底部按钮行 (去掉价格后) */
.card-footer {
  display: flex;
  /* 内容靠右对齐 */
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px dashed #F3E5D8;
}

.read-btn {
  background-color: #A1887F;
  color: white;
  border: none;
  padding: 6px 16px; /* 按钮改小一点 */
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.3s;
}

.read-btn:hover {
  background-color: #8D6E63;
}

/* 分页 */
.pagination {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

:deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
  background-color: #8D6E63 !important;
}

/* 模态框样式保持不变 (省略部分以节省篇幅，功能不受影响) */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(62, 39, 35, 0.6);
  backdrop-filter: blur(4px);
  z-index: 1000;
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background: #fff;
  width: 800px;
  max-width: 90%;
  max-height: 85vh;
  border-radius: 24px;
  padding: 40px;
  overflow-y: auto;
  position: relative;
}

.close-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  background: #F5F5F5;
  border: none;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  color: #888;
}

.detail-header {
  border-bottom: 1px solid #eee;
  padding-bottom: 20px;
  margin-bottom: 20px;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>