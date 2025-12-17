<template>
  <scroll-view scroll-y class="page-scroll" :enhanced="true" :bounce="true">
    
    <view class="nav-placeholder"></view>
    <view class="article-detail">
      <view class="deco-header">
        <view class="deco-line"></view>
      </view>

      <view class="article-content" v-if="article">
        <view class="article-header">
          <text class="article-title">{{ article.title }}</text>
          
          <view class="article-meta">
            <view class="meta-left">
              <view class="author-tag">
                <text class="avatar">🐱</text>
                <text class="name">{{ article.author || '喵博士' }}</text>
              </view>
              <text class="date">{{ formatDate(article.createTime) }}</text>
            </view>
            <view class="meta-right">
              <text class="views">🔥 {{ article.pageviews || 0 }}</text>
            </view>
          </view>
        </view>

        <view class="article-body">
          <rich-text :nodes="formatRichText(article.content)"></rich-text>
        </view>

        <view class="article-footer">
          <view class="footer-divider">
            <text>END</text>
          </view>
          <text class="footer-text">本文内容仅供参考，主子生病请及时就医 Meow~</text>
        </view>
      </view>

      <view class="loading-state" v-if="loading">
        <image class="loading-icon" src="/static/images/loading-cat.gif" mode="aspectFit" />
        <text class="loading-text">正在加载文章...</text>
      </view>

      <view class="error-state" v-if="error">
        <image class="error-icon" src="/static/images/error-cat.png" mode="aspectFit" />
        <text class="error-text">{{ error }}</text>
        <button class="retry-btn" @click="getArticleDetail">重新加载</button>
      </view>
      
      <view class="safe-area-bottom"></view>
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
    error.value    = '文章ID丢失了 Meow~'
    loading.value = false
  }
})

/* 方法 */
async function getArticleDetail() {
  loading.value = true
  error.value    = ''

  try {
    const res = await getArticleById(articleId.value)
    if (res?.data) {
      article.value = Array.isArray(res.data) ? res.data[0] : res.data
    } else {
      error.value = '文章找不到了'
    }
  } catch (err) {
    error.value = '网络开小差了'
  } finally {
    // 稍微延时，让加载动画不闪烁
    setTimeout(() => {
      loading.value = false
    }, 300)
  }
}

// 格式化富文本（优化排版 + 注入样式）
function formatRichText(html) {
  if (!html) return ''
  
  // 1. 全局替换图片样式，防止撑破屏幕
  let newHtml = html.replace(/<img/g, '<img style="max-width:100%;height:auto;border-radius:12px;margin:20px 0;box-shadow:0 4px 12px rgba(0,0,0,0.1);"')
  
  // 2. 优化段落排版
  newHtml = newHtml.replace(/<p>/g, '<p style="margin-bottom: 24px; line-height: 1.8; color: #444; text-align: justify;">')
  
  // 3. 优化标题样式（增加左侧竖线装饰）
  newHtml = newHtml.replace(/<h([1-6])>/g, (match, level) => {
    return `<h${level} style="margin: 40px 0 20px; font-weight: bold; color: #333; padding-left: 12px; border-left: 4px solid #ff9a9e; line-height: 1.2;">`
  })

  // 4. 优化列表
  newHtml = newHtml.replace(/<li>/g, '<li style="margin: 10px 0; color: #555;">')
  
  return newHtml
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  if (isNaN(d.getTime())) return dateStr
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style scoped lang="scss">
/* 变量定义 */
$primary-gradient: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
$bg-color: #f7f8fc;
$text-main: #333;

.page-scroll {
  height: 100vh;
  background-color: $bg-color;
}

.nav-placeholder {
  height: 20rpx;
}

.article-detail {
  background-color: #fff;
  min-height: 100vh;
  border-top-left-radius: 40rpx;
  border-top-right-radius: 40rpx;
  position: relative;
  /* 增加阴影，产生层叠感 */
  box-shadow: 0 -10rpx 40rpx rgba(0,0,0,0.03);
  margin-top: 20rpx;
  overflow: hidden;
}

/* 顶部装饰 */
.deco-header {
  display: flex;
  justify-content: center;
  padding-top: 24rpx;
  .deco-line {
    width: 80rpx;
    height: 8rpx;
    background: #f0f0f0;
    border-radius: 4rpx;
  }
}

.article-content {
  padding: 0 40rpx 80rpx;
}

/* 文章头部 */
.article-header {
  padding: 40rpx 0;
  border-bottom: 2rpx dashed #f0f0f0;
  margin-bottom: 40rpx;

  .article-title {
    font-size: 44rpx;
    font-weight: 800;
    color: $text-main;
    line-height: 1.4;
    margin-bottom: 30rpx;
    display: block;
  }

  .article-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .meta-left {
      display: flex;
      flex-direction: column;
      gap: 10rpx;
      
      .author-tag {
        display: flex;
        align-items: center;
        background: #fff0f0;
        padding: 4rpx 16rpx 4rpx 10rpx;
        border-radius: 30rpx;
        align-self: flex-start;
        
        .avatar { font-size: 24rpx; margin-right: 8rpx; }
        .name { font-size: 24rpx; color: #ff9a9e; font-weight: 600; }
      }
      
      .date {
        font-size: 24rpx;
        color: #bbb;
        padding-left: 10rpx;
      }
    }
    
    .meta-right {
      .views {
        font-size: 24rpx;
        color: #bbb;
        background: #f9f9f9;
        padding: 6rpx 16rpx;
        border-radius: 12rpx;
      }
    }
  }
}

/* 文章正文 */
.article-body {
  font-size: 32rpx;
  color: #444;
  line-height: 1.8;
  letter-spacing: 1rpx;
  /* 增加底部留白 */
  padding-bottom: 40rpx;
}

/* 文章底部 */
.article-footer {
  margin-top: 60rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .footer-divider {
    display: flex;
    align-items: center;
    width: 100%;
    margin-bottom: 30rpx;
    
    &::before, &::after {
      content: '';
      flex: 1;
      height: 2rpx;
      background: #f0f0f0;
    }
    
    text {
      padding: 0 20rpx;
      font-size: 24rpx;
      color: #ccc;
      letter-spacing: 2rpx;
    }
  }

  .footer-text {
    font-size: 22rpx;
    color: #bbb;
    background: #f9f9f9;
    padding: 10rpx 30rpx;
    border-radius: 30rpx;
  }
}

/* 状态页 */
.loading-state, .error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 200rpx;

  .loading-icon, .error-icon {
    width: 160rpx;
    height: 160rpx;
    margin-bottom: 30rpx;
  }

  text {
    font-size: 28rpx;
    color: #999;
  }
}

.error-state {
  .retry-btn {
    margin-top: 40rpx;
    width: 240rpx;
    height: 80rpx;
    line-height: 80rpx;
    background: $primary-gradient;
    color: white;
    border-radius: 40rpx;
    font-size: 30rpx;
    box-shadow: 0 6rpx 16rpx rgba(255, 154, 158, 0.3);
    
    &::after { border: none; }
    &:active { transform: scale(0.98); }
  }
}

.safe-area-bottom {
  height: constant(safe-area-inset-bottom);
  height: env(safe-area-inset-bottom);
  height: 40rpx;
}
</style>