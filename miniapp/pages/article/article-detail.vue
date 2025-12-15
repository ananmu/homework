<template>
  <scroll-view scroll-y class="page-scroll" :enhanced="true" :bounce="true">
    <view class="article-detail">
      <!-- 顶部装饰条 -->
      <view class="top-decoration"></view>

      <!-- 文章内容 -->
      <view class="article-content" v-if="article">
        <!-- 文章头部 -->
        <view class="article-header">
          <text class="article-title">{{ article.title }}</text>
          <view class="article-meta">
            <view class="meta-item">
              <uni-icons type="person" size="22" color="#999"></uni-icons>
              <text class="article-author">{{ article.author || '未知作者' }}</text>
            </view>
            <view class="meta-item">
              <uni-icons type="calendar" size="22" color="#999"></uni-icons>
              <text class="article-date">{{ formatDate(article.createTime) }}</text>
            </view>
          </view>
        </view>

        <!-- 文章正文（增加阅读优化） -->
        <view class="article-body">
          <!-- 富文本内容 -->
          <rich-text :nodes="formatRichText(article.content)"></rich-text>
        </view>

        <!-- 底部信息 -->
        <view class="article-footer">
          <text class="footer-text">本文内容仅供参考，具体养殖问题请咨询专业人士</text>
        </view>
      </view>

      <!-- 加载状态 -->
      <view class="loading-state" v-if="loading">
        <uni-load-more type="loading" color="#07c160" />
        <text class="loading-text">正在加载文章...</text>
      </view>

      <!-- 错误状态 -->
      <view class="error-state" v-if="error">
        <uni-icons type="warn" size="60" color="#ff976a"></uni-icons>
        <text class="error-text">{{ error }}</text>
        <button class="retry-btn" @click="getArticleDetail">重新加载</button>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getArticleById } from '../../api/articles.js'

/* 响应式数据 */
const articleId = ref('')
const article   = ref(null)
const loading   = ref(true)
const error     = ref('')

/* 生命周期 */
onLoad((options) => {
  if (options?.id) {
    articleId.value = options.id
    getArticleDetail()
  } else {
    error.value   = '文章ID不存在'
    loading.value = false
  }
})

/* 方法 */
async function getArticleDetail() {
  loading.value = true
  error.value   = ''

  try {
    const res = await getArticleById(articleId.value)
    if (res?.data) {
      article.value = Array.isArray(res.data) ? res.data[0] : res.data
    } else {
      error.value = '获取文章详情失败'
    }
  } catch (err) {
    console.error('文章详情加载失败：', err)
    error.value = '获取文章详情失败'
  } finally {
    loading.value = false
  }
}

// 格式化富文本（优化排版）
function formatRichText(html) {
  if (!html) return ''
  // 给段落增加间距、优化列表样式
  return html
    .replace(/<p>/g, '<p style="margin-bottom: 24rpx; line-height: 1.8;">')
    .replace(/<li>/g, '<li style="margin: 12rpx 0; list-style-type: disc; list-style-position: inside;">')
    .replace(/<ol>/g, '<ol style="padding-left: 20rpx;">')
    .replace(/<ul>/g, '<ul style="padding-left: 20rpx;">')
    .replace(/<h[1-6]>/g, (match) => `${match}style="margin: 40rpx 0 20rpx; font-weight: bold;"`)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(
    d.getDate()
  ).padStart(2, '0')}`
}
</script>

<style scoped lang="scss">
/* 页面滚动容器 */
.page-scroll {
  height: 100vh;
  background-color: #f8f8f8;
}

/* 文章详情容器 */
.article-detail {
  padding: 0 30rpx 60rpx;
  background-color: #fff;
  min-height: 100vh;
  box-sizing: border-box;
  position: relative;
  border-top-left-radius: 30rpx;
  border-top-right-radius: 30rpx;
  margin-top: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

/* 顶部装饰条 */
.top-decoration {
  width: 120rpx;
  height: 6rpx;
  background: linear-gradient(90deg, #07c160, #52c41a);
  border-radius: 3rpx;
  margin: 30rpx auto 0;
}

/* 文章头部 */
.article-header {
  padding: 30rpx 0;
  border-bottom: 1px solid #f5f5f5;
  margin-bottom: 30rpx;

  .article-title {
    font-size: 42rpx;
    font-weight: 700;
    color: #222;
    line-height: 1.5;
    margin-bottom: 20rpx;
    display: block;
    padding-right: 20rpx;
  }

  .article-meta {
    display: flex;
    gap: 30rpx;
    font-size: 24rpx;
    color: #999;

    .meta-item {
      display: flex;
      align-items: center;
      gap: 8rpx;
    }
  }
}

/* 文章正文 */
.article-body {
  font-size: 30rpx;
  color: #333;
  line-height: 1.8;

  // 富文本样式穿透
  ::v-deep p {
    margin-bottom: 24rpx;
    text-align: justify; // 两端对齐更美观
  }

  ::v-deep img {
    max-width: 100%;
    height: auto;
    margin: 30rpx auto;
    border-radius: 12rpx;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
  }

  ::v-deep h1, ::v-deep h2, ::v-deep h3 {
    color: #222;
    font-weight: 700;
    margin: 40rpx 0 20rpx;
  }

  ::v-deep li {
    margin: 12rpx 0;
    list-style-type: disc;
    list-style-position: inside;
  }
}

/* 文章底部 */
.article-footer {
  margin-top: 50rpx;
  padding-top: 20rpx;
  border-top: 1px dashed #eee;
  font-size: 24rpx;
  color: #999;
  text-align: center;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;

  .loading-text {
    font-size: 28rpx;
    color: #999;
    margin-top: 20rpx;
  }
}

/* 错误状态 */
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;

  .error-text {
    font-size: 28rpx;
    color: #ff976a;
    margin: 20rpx 0 30rpx;
  }

  .retry-btn {
    width: 220rpx;
    height: 70rpx;
    background-color: #07c160;
    color: white;
    border-radius: 35rpx;
    font-size: 28rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
  }
}
</style>