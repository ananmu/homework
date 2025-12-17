<template>
  <view class="page-container">
    <view class="fixed-header">
      <view class="search-box">
        <uni-search-bar
          class="custom-search"
          placeholder="搜索喵星知识..."
          bgColor="#f5f7fa"
          :radius="100"
          v-model="searchKeyword"
          @input="handleSearch"
          clearButton="auto"
          cancelButton="none"
        ></uni-search-bar>
      </view>

      <scroll-view scroll-x class="type-scroll" :show-scrollbar="false">
        <view class="type-wrapper">
          <view
            class="type-tag"
            v-for="t in articleTypeList"
            :key="t.typeId"
            :class="{ active: currentType === t.typeId }"
            @tap="selectType(t.typeId)"
          >
            <text v-if="currentType === t.typeId">🐾</text>
            {{ t.typeName }}
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="header-placeholder"></view>

    <scroll-view
      class="article-scroll"
      scroll-y
      @scrolltolower="loadMoreArticles"
      refresher-enabled
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="list-padding">
        <view
          class="article-card"
          v-for="(article, index) in articles"
          :key="article.id"
          @click="goToDetail(article.id)"
        >
          <view class="card-content">
            <view class="article-header">
              <text class="title">{{ article.title }}</text>
              <view class="author-tag">喵博士</view>
            </view>
            
            <view class="article-desc">
              {{ formatContent(article.content) }}
            </view>
            
            <view class="article-footer">
              <view class="meta-item">
                <text class="icon">🔥</text>
                <text>{{ article.pageviews || 0 }} 热度</text>
              </view>
              <text class="date">{{ formatDate(article.createTime) }}</text>
            </view>
          </view>
        </view>

        <view class="loading-state" v-if="loading">
          <image class="loading-icon" src="/static/images/loading-cat.gif" mode="aspectFit" />
          <text>正在加载喵...</text>
        </view>

        <view class="no-more-state" v-if="!hasMore && articles.length > 0">
          <text>—— 到底啦 Meow ——</text>
        </view>

        <view class="empty-state" v-if="articles.length === 0 && !loading">
          <image class="empty-image" src="/static/images/empty-cat.png" mode="aspectFit"></image>
          <text class="empty-text">暂无相关文章，去别处看看吧~</text>
        </view>
        
        <view class="safe-area-bottom"></view>
      </view>
      
      <TabBar />
      </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { articlesPage, articleTypesPage, pageviewPage } from '../../api/articles.js'
import { checkLogin } from '../../api/user.js'
import TabBar from '@/components/TabBar.vue'

/* 响应式数据 */
const searchKeyword    = ref('')
const articles         = ref([])
const pageNum          = ref(1)
const pageSize         = 10
const hasMore          = ref(true)
const loading          = ref(false)
const isRefreshing     = ref(false)
const articleTypeList  = ref([])
const currentType      = ref(0)

// 1. 一进入页面就先检查登录
onLoad(() => checkLoginStatus())

// 2. 登录检查函数
async function checkLoginStatus() {
  const token = uni.getStorageSync('token')
  if (!token) return redirectToLogin()
  const res = await checkLogin()
  res.data ? initPage() : redirectToLogin()
}

function redirectToLogin() {
  uni.reLaunch({ url: '/pages/login/login' })
}

// 初始化页面数据
async function initPage() {
  await Promise.all([
    getarticleTypesPage(),
    getpageviewPage()
  ])
  getArticles()
}

/* 1. 新增一个 map 缓存浏览量 */
const pvMap = ref(new Map())

/* 2. 把浏览量列表转成 map，方便查询 */
function buildPvMap(list) {
  const m = new Map()
  list.forEach(item => m.set(item.id, item.pageviews))
  pvMap.value = m
}

/* 3. 获取文章后，把浏览量写回文章 */
async function getArticles(isRefresh = false) {
  if (isRefresh) {
    pageNum.value = 1
    articles.value = []
    hasMore.value = true // 重置 hasMore
  }
  if (!hasMore.value && !isRefresh) return

  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize,
      sortField: 'createTime',
      sortOrder: 'desc',
      ...(searchKeyword.value && { title: searchKeyword.value }),
      ...(currentType.value && { typeId: currentType.value })
    }
    const res = await articlesPage(params)
    const list = res.data.data || []

    /* 关键：把浏览量写回每条文章 */
    list.forEach(art => {
      art.pageviews = pvMap.value.get(art.id) || 0
    })

    articles.value = isRefresh ? list : [...articles.value, ...list]
    hasMore.value = list.length === pageSize
    if (hasMore.value) pageNum.value++
  } catch (err) {
    // uni.showToast({ title: '获取文章列表失败', icon: 'none' })
  } finally {
    loading.value = false
    isRefreshing.value = false
  }
}

// 文章类型数据获取
async function getarticleTypesPage(){
  try{
    const params = {
      pageNum:1,
      pageSize:100,
      sortField: 'createTime',
      sortOrder: 'desc',
    }
    const res = await articleTypesPage(params)
    
    articleTypeList.value = [
      {typeId:0,typeName:'全部'},
      ...(res.data.data || [])
    ]
  }catch (err) {
    // 静默处理或简单提示
  }
}

/* 4. 获取浏览量后一次性转成 map，并重新渲染当前页 */
async function getpageviewPage() {
  try {
    const res = await pageviewPage({
      pageNum: 1,
      pageSize: 100,
      sortField: 'createTime',
      sortOrder: 'desc'
    })
    buildPvMap(res.data.data || [])
    if (articles.value.length) {
      articles.value.forEach(art => {
        art.pageviews = pvMap.value.get(art.id) || 0
      })
    }
  } catch (err) {}
}  
  
// 4. 分类切换
function selectType(typeId) {
  if(currentType.value === typeId) return;
  currentType.value = typeId
  getArticles(true) 
}

// 5. 触底加载更多
function loadMoreArticles() {
  if (!loading.value && hasMore.value) getArticles()
}

// 6. 下拉刷新
function onRefresh() {
  isRefreshing.value = true
  getArticles(true)
}

// 7. 实时搜索（防抖优化）
let searchTimer = null
function handleSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    getArticles(true)
  }, 500)
}

function goToDetail(id) {
  uni.navigateTo({ url: `/pages/article/article-detail?id=${id}` })
}

function formatContent(html) {
  if (!html) return '暂无内容简介...'
  const txt = html.replace(/<[^>]+>/g, '')
  // 移除多余空白符
  const cleanTxt = txt.replace(/\s+/g, ' ')
  return cleanTxt.length > 80 ? cleanTxt.slice(0, 80) + '...' : cleanTxt
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const safeStr = dateStr.replace(/-/g, '/')
  const d = new Date(safeStr)
  if (isNaN(d.getTime())) return dateStr 
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style lang="scss" scoped>
/* 变量定义：暖色调 */
$primary-gradient: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
$bg-color: #f7f8fc;
$text-main: #333;
$text-sub: #999;
$card-radius: 24rpx;

.page-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: $bg-color;
  overflow: hidden;
}

/* 顶部固定栏 */
.fixed-header {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.03);
}

.header-placeholder {
  height: 190rpx; /* 根据 header 高度调整 */
}

/* 搜索框 */
.search-box {
  padding: 20rpx 24rpx 10rpx;
}
:deep(.uni-searchbar) {
  padding: 0 !important;
}
:deep(.uni-searchbar__box) {
  border: 2rpx solid transparent !important;
  transition: all 0.3s;
}
:deep(.uni-searchbar__box:active) {
  border-color: #ff9a9e !important;
  background-color: #fff !important;
}

/* 分类滚动条 */
.type-scroll {
  white-space: nowrap;
  padding: 10rpx 0 20rpx;
}
.type-wrapper {
  display: flex;
  padding: 0 24rpx;
}
.type-tag {
  display: inline-flex;
  align-items: center;
  padding: 10rpx 30rpx;
  margin-right: 20rpx;
  font-size: 28rpx;
  color: #666;
  border-radius: 40rpx;
  background: #f0f2f5;
  transition: all 0.3s;
  border: 2rpx solid transparent;

  &.active {
    background: $primary-gradient;
    color: #fff;
    font-weight: 600;
    box-shadow: 0 6rpx 16rpx rgba(255, 154, 158, 0.3);
    transform: scale(1.05);
  }
}

/* 文章列表区 */
.article-scroll {
  flex: 1;
  height: 0;
}
.list-padding {
  padding: 24rpx;
}

/* 文章卡片 */
.article-card {
  background: #fff;
  border-radius: $card-radius;
  margin-bottom: 24rpx;
  padding: 30rpx;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.04);
  transition: all 0.2s;
  border: 2rpx solid transparent;

  &:active {
    transform: scale(0.98);
    background: #fcfcfc;
  }
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;

  .title {
    font-size: 32rpx;
    font-weight: 700;
    color: $text-main;
    line-height: 1.4;
    flex: 1;
    margin-right: 20rpx;
    /* 限制两行 */
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
  }

  .author-tag {
    font-size: 22rpx;
    color: #ff9a9e;
    background: #fff0f0;
    padding: 4rpx 12rpx;
    border-radius: 12rpx;
    white-space: nowrap;
    flex-shrink: 0;
  }
}

.article-desc {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
  margin-bottom: 24rpx;
  /* 限制三行 */
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
  overflow: hidden;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 2rpx solid #f5f5f5;
  padding-top: 16rpx;
  
  .meta-item {
    display: flex;
    align-items: center;
    font-size: 24rpx;
    color: #999;
    .icon { margin-right: 6rpx; font-size: 22rpx;}
  }

  .date {
    font-size: 22rpx;
    color: #bbb;
  }
}

/* 状态提示 */
.loading-state, .no-more-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30rpx 0;
  gap: 10rpx;
  
  text {
    font-size: 24rpx;
    color: #999;
  }
  
  .loading-icon {
    width: 32rpx;
    height: 32rpx;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
  
  .empty-image {
    width: 240rpx;
    height: 240rpx;
    margin-bottom: 30rpx;
    opacity: 0.8;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #999;
  }
}

.safe-area-bottom {
  height: constant(safe-area-inset-bottom);
  height: env(safe-area-inset-bottom);
  height: 40rpx; /* 额外底部留白 */
}
</style>