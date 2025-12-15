<template>
	<view class="layout">
		<uni-search-bar placeholder="搜索药品名称或适应症..." v-model="keyword" @input="onSearch"></uni-search-bar>
		
		<scroll-view scroll-x class="tag-scroll">
			<view class="tag-item" :class="{active :currentTag === ''}" @click="switchTag('')">全部</view>
			<view v-for="t in allTags" :key="t" class="tag-item" :class="{active:currentTag === t}" @click="switchTag(t)">
				{{t}}
			</view>
		</scroll-view>
		
		<!-- 核心：固定高度+加载/空数据兜底 -->
		<scroll-view class="drug-list" scroll-y="true">
			<!-- 加载中状态 -->
			<view v-if="loading" class="loading-wrap">
				<view class="loading-icon">🔄</view>
				<text class="loading-text">正在加载药品列表...</text>
			</view>
			
			<!-- 空数据/加载失败状态 -->
			<view v-else-if="filteredList.length === 0" class="empty-wrap">
				<text class="empty-text">{{ keyword || currentTag ? '暂无匹配的药品' : '暂无药品数据' }}</text>
				<button v-if="loadFailed" class="retry-btn" @click="getmedicine">重新加载</button>
			</view>
			
			<!-- 药品列表 -->
			<view v-else v-for="item in filteredList" :key="item.id" class="drug-card" @click="gotoDetail(item)">
				<image :src="item.imgPath" mode="aspectFill" class="drug-img" lazy-load />
				<view class="drug-info">
					<view class="box1">
						<view class="left">
							<view class="name">{{item.medicineName}}</view>
							<view class="factory">{{item.medicineBrand}}</view>
						</view>
						<view class="price right">￥{{item.medicinePrice.toFixed(2)}}</view>
					</view>
					<view class="effect">✔️适应症:{{item.medicineEffect}}</view>
					<view class="usage">ℹ️用法:{{item.usAge}}</view>
					<view class="taboo">⚠️禁忌{{item.taboo}}</view>
				</view>
			</view>
		</scroll-view>
	</view>
	
	<!-- #ifdef H5 -->
	<TabBar />
	<!-- #endif -->
</template>

<script setup>
import TabBar from '@/components/TabBar.vue'
import { ref, computed } from 'vue'
import { medicinePage } from "@/api/articles.js"

const gotoDetail = (e) => {
	console.log('e',e);
	uni.navigateTo({
		url:`/pages/medicine/medicineDetail?id=${e.id}`
	})
}

// 1. 加载状态管理（核心）
const loading = ref(true)       // 加载中标识
const loadFailed = ref(false)   // 加载失败标识

// 2. 原有响应式数据
const MedicineList = ref([])
const keyword = ref('')
const currentTag = ref('')

// 3. 计算属性（保持原有逻辑）
const filteredList = computed(() => MedicineList.value.filter(item => {
  const hitTag = !currentTag.value || item.keyword.split(',').some(k => k.trim() === currentTag.value)
  const hitKeyword = !keyword.value || item.medicineName.includes(keyword.value) || item.medicineEffect.includes(keyword.value)
  return hitTag && hitKeyword
}))

const allTags = computed(() => {
  const set = new Set()
  MedicineList.value.forEach(item =>
    item.keyword.split(',').forEach(k => set.add(k.trim()))
  )
  return Array.from(set)
})

// 4. 优化：异步获取数据（添加状态管理+错误重试）
async function getmedicine() {
  loading.value = true
  loadFailed.value = false
  
  try {
    // 模拟100ms延迟（可选，避免接口返回太快导致的闪烁）
    await new Promise(resolve => setTimeout(resolve, 100));
    
    const CSparams = {
      pageNum: 1,
      pageSize: 100,
      sortField: 'createTime',
      sortOrder: 'desc',
    }
    const res = await medicinePage(CSparams)
    MedicineList.value = res.data?.data || []  // 容错：防止res.data.data不存在
  } catch (err) {
    loadFailed.value = true
    uni.showToast({ title: '获取药品列表失败', icon: 'none' })
    console.error('药品列表加载失败：', err)
  } finally {
    loading.value = false  // 无论成功/失败，结束加载状态
  }
}

// 5. 切换标签和搜索的方法（保持原有）
function switchTag(tag) {
  currentTag.value = tag
}

function onSearch() {
  // keyword 已双向绑定，自动触发 filteredList 计算属性
}

// 6. 兼容写法：直接调用（替代onReady），并添加微任务延迟确保DOM渲染
// 核心：用setTimeout 0 替代onReady，确保DOM渲染完成后再请求数据
setTimeout(() => {
  getmedicine()
}, 0)
</script>

<style lang="scss" scoped>
// 根布局样式
.layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f5f5;
  overflow: hidden; // 防止布局溢出
}

// 标签滚动区域
.tag-scroll {
  white-space: nowrap;
  padding: 20rpx 24rpx 0;
  height: 100rpx;
  box-sizing: border-box;
  
  .tag-item {
    display: inline-block;
    padding: 12rpx 28rpx;
    margin-right: 20rpx;
    background: #e6f7ff;
    color: #1890ff;
    border-radius: 30rpx;
    font-size: 26rpx;
    box-sizing: border-box;
    
    &.active {
      background: rgb(0, 85, 255);
      color: #fff;
    }
  }
}

// 药品列表区域（核心优化：固定高度+兼容滚动）
.drug-list {
  flex: 1;
  padding: 0 24rpx 30rpx;
  box-sizing: border-box;
  /* 关键：固定高度，兼容所有小程序端 */
  height: calc(100vh - 180rpx); 
  /* 强制滚动，即使无内容也可滑动 */
  overflow-y: auto;
  -webkit-overflow-scrolling: touch; // 优化iOS滑动体验
  
  // 加载中样式（替代uni-load-more，避免组件依赖）
  .loading-wrap {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 300rpx;
    .loading-icon {
      font-size: 40rpx;
      animation: rotate 1.5s linear infinite;
    }
    .loading-text {
      margin-top: 20rpx;
      font-size: 28rpx;
      color: #999;
    }
  }
  
  // 空数据样式
  .empty-wrap {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 300rpx;
    .empty-text {
      font-size: 28rpx;
      color: #999;
      margin-bottom: 30rpx;
    }
    .retry-btn {
      padding: 12rpx 40rpx;
      background: #16a34a;
      color: #fff;
      border-radius: 30rpx;
      font-size: 26rpx;
      border: none;
    }
  }
  
  // 药品卡片（保持原有）
  .drug-card {
    display: flex;
    background: #fff;
    border-radius: 16rpx;
    padding: 24rpx;
    margin-top: 24rpx;
    box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.05);
    box-sizing: border-box;
    align-items: flex-start;
    
    .drug-img {
      width: 160rpx;
      height: 160rpx;
      border-radius: 12rpx;
      margin-right: 24rpx;
      flex-shrink: 0;
    }
    
    .drug-info {
      flex: 1;
      line-height: 1.6;
      display: flex;
      flex-direction: column;
      
      .box1 {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 8rpx;
        
        .left {
          flex: 1;
        }
        
        .right {
          font-size: 36rpx;
        }
      }
      
      .name {
        font-size: 32rpx;
        font-weight: 600;
        color: #333;
        line-height: 1.4;
      }
      
      .factory {
        font-size: 26rpx;
        color: #666;
        margin: 4rpx 0;
        line-height: 1.4;
      }
      
      .price {
        font-size: 30rpx;
        color: #ff4d4f;
        font-weight: 600;
        white-space: nowrap;
      }
      
      .effect,
      .usage,
      .taboo {
        font-size: 24rpx;
        color: #555;
        margin-top: 6rpx;
        line-height: 1.5;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }
    }
  }
}

// 适配uni-search-bar的样式
:deep(.uni-search-bar) {
  padding: 16rpx 24rpx;
  background-color: #f5f5f5;
}

// 加载动画（兼容所有端）
@keyframes rotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>