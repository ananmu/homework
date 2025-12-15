<template>
	<scroll-view scroll-y="true" class="scroll">
		<view class="container">
			<!-- 顶部搜索栏 -->
			<view class="search-box">
				<view class="search-input-box">
					<uni-search-bar bgColor="#f5f5f5" class="search-input" placeholder="搜索文章..." v-model="searchKeyword" @input="handleSearch"></uni-search-bar>
				</view>
			</view>
			
			<scroll-view scroll-x class="type-scroll">
				<view 
				class="type-tag" 
				:key="t.typeId" 
				v-for="t in articleTypeList"
				:class="{active:currentType === t.typeId}" 
				@tap="selectType(t.typeId)">{{t.typeName}}</view>
			</scroll-view>
		
			<!-- 文章列表 -->
			<scroll-view class="article-list" scroll-y @scrolltolower="loadMoreArticles" refresher-enabled
				:refresher-triggered="isRefreshing" @refresherrefresh="onRefresh">
				<!-- 文章列表项 -->
				<view class="article-item" v-for="(article, index) in articles" :key="article.id"
					@click="goToDetail(article.id)">
					<view class="article-info">
						<view class="article-title">
							<view class="left">{{ article.title }}</view>
							<view class="right">卡德加</view>
						</view>
						<view class="article-desc">{{ formatContent(article.content) }}</view>
						<view class="article-meta">
							<view class="article-author image-father">
							  <image class="image" src="/static/images/pageviews.png" mode="aspectFill" />
							  {{ article.pageviews || 0 }}
							</view>
							<text class="article-date">{{ formatDate(article.createTime) }}</text>
						</view>
					</view>
				</view>
		
				<!-- 加载状态 -->
				<view class="loading-state" v-if="loading">
					<text class="loading-text">加载中...</text>
				</view>
		
				<!-- 加载完成 -->
				<view class="loading-state" v-if="!hasMore && articles.length > 0">
					<text class="loading-text">没有更多了</text>
				</view>
				
				<!-- 空状态 -->
				<view class="empty-state" v-if="articles.length === 0 && !loading">
					<image class="empty-image" src="/static/empty.png"></image>
					<text class="empty-text">暂无文章</text>
				</view>
				
				<!-- #ifdef H5 -->
					<TabBar />
				<!-- #endif -->
			</scroll-view>
		</view>
	</scroll-view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { articlesPage, articleTypesPage, pageviewPage } from '../../api/articles.js'
import { checkLogin } from '../../api/user.js'
import TabBar from '@/components/TabBar.vue'

/* 响应式数据 */
const searchKeyword   = ref('')
const articles        = ref([])
const pageNum         = ref(1)
const pageSize        = 10
const total           = ref(0)
const hasMore         = ref(true)
const loading         = ref(false)
const isRefreshing    = ref(false)
const articleTypeList = ref([])
const currentType     = ref(0)
const pageviewList    = ref([])

// 1. 一进入页面就先检查登录
onLoad(() => checkLoginStatus())

// 2. 登录检查函数
async function checkLoginStatus() {
  const token = uni.getStorageSync('token')
  if (!token) return redirectToLogin()   // 无 token 直接踢走
  const res = await checkLogin()         // 有 token 再校验一次后端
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
    pageNum.value++
  } catch (err) {
    uni.showToast({ title: '获取文章列表失败', icon: 'none' })
    console.error('获取文章失败：', err)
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
    uni.showToast({ title: '获取文章类型失败', icon: 'none' })
    console.error('获取文章类型失败：', err)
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
    /* 已有文章时，把浏览量刷一遍 */
    if (articles.value.length) {
      articles.value.forEach(art => {
        art.pageviews = pvMap.value.get(art.id) || 0
      })
    }
  } catch (err) {
    uni.showToast({ title: '获取浏览量失败', icon: 'none' })
    console.error('获取浏览量失败：', err)
  }
}	
	
// 4. 分类切换
function selectType(typeId) {
  currentType.value = typeId
  getArticles(true)   //  true = 重新从第一页拿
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
  }, 300)
}

function goToDetail(id) {
  uni.navigateTo({ url: `/pages/article/article-detail?id=${id}` })
}

function formatContent(html) {
  if (!html) return '暂无内容'
  const txt = html.replace(/<[^>]+>/g, '')
  return txt.length > 100 ? txt.slice(0, 100) + '...' : txt
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  // ⚙️ iOS 日期兼容：统一格式为 yyyy/MM/dd HH:mm:ss
  const safeStr = dateStr.replace(/-/g, '/')
  const d = new Date(safeStr)
  if (isNaN(d.getTime())) return dateStr  // 防止解析失败显示原文
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(
    d.getDate()
  ).padStart(2, '0')}`
}
</script>

<style scoped lang="scss">
// 修复滚动容器高度计算
.scroll {
	height: 100vh;
	box-sizing: border-box;
}

.container {
	display: flex;
	flex-direction: column;
	height: 100%;
	background-color: #f8f8f8;
	box-sizing: border-box;
}

// 搜索栏优化
.search-box {
	padding: 20rpx 24rpx; // 统一左右内边距
	background-color: #fff;
	position: sticky;
	top: 0;
	z-index: 100;
	box-sizing: border-box;
}

.search-input-box {
	display: flex;
	align-items: center;
	border-radius: 60rpx;
	padding: 0;
	height: 70rpx;
	box-sizing: border-box;
}

.search-input {
	border-radius: 60rpx;
	flex: 1;
	height: 70rpx;
	font-size: 28rpx;
}

// 分类横向滚动优化
.type-scroll {
  white-space: nowrap;
  padding: 20rpx 24rpx 10rpx; // 统一左右内边距
  background: #fff;
  box-sizing: border-box;
}

.type-tag {
  display: inline-block;
  padding: 12rpx 28rpx;
  margin: 0 10rpx 0 0; // 只保留右侧间距，左侧无
  font-size: 28rpx;
  color: #333;
  border-radius: 30rpx;
  background: #f2f2f2;
  box-sizing: border-box;
  // 第一个标签特殊处理
  &:first-child {
    margin-left: 0;
  }
}

.type-tag.active {
  background: linear-gradient(135deg, #43a047, #81c784);
  color: #fff;
}

// 文章列表容器优化
.article-list {
	flex: 1;
	padding: 20rpx 24rpx; // 统一左右内边距，保证卡片左右对称
	box-sizing: border-box;
}

// 核心优化：文章卡片左右对称
.article-item {
	background-color: #fff;
	border-radius: 16rpx;
	margin-bottom: 20rpx;
	padding: 30rpx; // 统一内边距，保证左右对称
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
	box-sizing: border-box;
	width: 100%;
}

.article-info {
	width: 100%;
	box-sizing: border-box;
}

// 文章标题优化
.article-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
	margin-bottom: 16rpx;
	line-height: 1.4;
	display: flex;
	justify-content: space-between;
	align-items: flex-start; // 顶部对齐
	
	.left {
	  flex: 1;
	  margin-right: 16rpx; // 标题和右侧文字间距
	  overflow: hidden;
	  text-overflow: ellipsis;
	  display: -webkit-box;
	  -webkit-line-clamp: 2;
	  -webkit-box-orient: vertical;
	}
	
	.right {
		color: #999;
		font-size: 25rpx;
		font-weight: normal;
		white-space: nowrap; // 防止换行
		flex-shrink: 0; // 不被挤压
	}
}

// 文章描述优化
.article-desc {
	font-size: 28rpx;
	color: #666;
	margin-bottom: 20rpx;
	line-height: 1.6;
	display: -webkit-box;
	-webkit-box-orient: vertical;
	-webkit-line-clamp: 3;
	overflow: hidden;
}

// 文章元信息优化
.article-meta {
	display: flex;
	justify-content: space-between;
	align-items: center;
	font-size: 24rpx;
	color: #999;
	padding-top: 10rpx;
	border-top: 1px solid #f5f5f5;
	
	// 浏览量样式优化
	.image-father {
	  display: inline-flex;
	  align-items: center;
	  gap: 6rpx;
	  font-size: 24rpx;
	  color: #999;
	  
	  .image {
	  	width: 40rpx;
	  	height: 40rpx;
	  	vertical-align: middle;
	  	flex-shrink: 0;
	  }
	}
	
	.article-date {
	  white-space: nowrap;
	}
}

// 空状态优化
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 0;
	margin-top: 40rpx;
	
	.empty-image {
		width: 200rpx;
		height: 200rpx;
		margin-bottom: 20rpx;
	}
	
	.empty-text {
		font-size: 28rpx;
		color: #999;
	}
}

// 加载状态优化
.loading-state {
	text-align: center;
	padding: 30rpx 0;
	margin-top: 20rpx;
	
	.loading-text {
		font-size: 24rpx;
		color: #999;
	}
}


// 适配H5底部导航
:deep(.tab-bar) {
  margin-top: 20rpx;
}
</style>