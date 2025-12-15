<template>
  <!-- 加载 / 错误 -->
  <view v-if="loading" class="center loading-container">
    <uni-load-more type="loading" color="#0d7377" />
    <text class="loading-text">加载中…</text>
  </view>
  <view v-else-if="error" class="center error-container">
    <uni-icons type="clear" size="60" color="#e63946"></uni-icons>
    <text class="error-text">获取药品信息失败</text>
    <button class="retry-btn" @click="getmedicineGetinfo">重试</button>
  </view>
  
  <!-- 主内容 -->
  <scroll-view v-else scroll-y class="page" :scroll-into-view="scrollIntoView">
    <!-- 大图区域 - 增加间距优化 -->
    <view class="hero-container">
      <image 
        class="hero-img" 
        :src="medicineInfo.imgPath" 
        mode="aspectFill" 
        @click="preview"
        lazy-load
      />
      <!-- 图片加载失败兜底 -->
      <view class="img-placeholder" v-if="!medicineInfo.imgPath || imgLoadError">
        <uni-icons type="image" size="80" color="#ccc"></uni-icons>
        <text class="placeholder-text">暂无图片</text>
      </view>
    </view>
    
    <!-- 核心头部信息 - 移除收藏功能 -->
    <view class="header">
      <view class="header-left">
        <text class="medicine-name">{{ medicineInfo.keyword || '未命名药品' }}</text>
        <text class="medicine-brand">{{ medicineInfo.medicineBrand || '未知品牌' }}</text>
        
        <!-- 价格区域优化 -->
        <view class="price-wrapper">
          <text class="price-label">售价：</text>
          <text class="price-value">¥{{ formatPrice(medicineInfo.medicinePrice) }}</text>
        </view>
      </view>
    </view>
    
    <!-- 信息组容器 -->
    <view class="sections-container">
      <!-- 功效 -->
      <view class="section" v-if="medicineInfo.medicineEffect">
        <view class="section-header">
          <uni-icons type="checkmarkempty" size="24" color="#0d7377"></uni-icons>
          <text class="section-tag">功效与适应症</text>
        </view>
        <text class="section-content">{{ medicineInfo.medicineEffect }}</text>
      </view>
      
      <!-- 用法 -->
      <view class="section" v-if="medicineInfo.usAge">
        <view class="section-header">
          <uni-icons type="info" size="24" color="#4361ee"></uni-icons>
          <text class="section-tag">用法用量</text>
        </view>
        <text class="section-content">{{ medicineInfo.usAge }}</text>
      </view>
      
      <!-- 禁忌 -->
      <view class="section" v-if="medicineInfo.taboo">
        <view class="section-header">
          <uni-icons type="warning" size="24" color="#e63946"></uni-icons>
          <text class="section-tag">禁忌事项</text>
        </view>
        <text class="section-content danger">{{ medicineInfo.taboo }}</text>
      </view>
      
      <!-- 相互作用 -->
      <view class="section" v-if="medicineInfo.interaction">
        <view class="section-header">
          <uni-icons type="swap" size="24" color="#f77f00"></uni-icons>
          <text class="section-tag">药物相互作用</text>
        </view>
        <text class="section-content">{{ medicineInfo.interaction }}</text>
      </view>
      
      <!-- 空数据兜底 -->
      <view class="empty-section" v-if="!medicineInfo.medicineEffect && !medicineInfo.usAge && !medicineInfo.taboo && !medicineInfo.interaction">
        <uni-icons type="infoempty" size="40" color="#ccc"></uni-icons>
        <text class="empty-text">暂无药品详细信息</text>
      </view>
    </view>
    
    <!-- 底部信息 -->
    <view class="footer">
      <text class="update-time">更新时间：{{ formatTime(medicineInfo.updateTime) }}</text>
      <text class="copyright">© 猫咪健康问答系统 版权所有</text>
    </view>
    
    <!-- 底部固定操作栏 -->
    <view class="bottom-actions">
      <button class="action-btn consult-btn" @click="gotoConsult">
        <uni-icons type="chat" size="28" color="#fff"></uni-icons>
        <text>在线咨询</text>
      </button>
     <!-- <button class="action-btn buy-btn" @click="addToCart">
        <uni-icons type="shop" size="28" color="#fff"></uni-icons>
        <text>加入购物车</text>
      </button> -->
    </view>
  </scroll-view>
</template>

<script setup>
import { medicineGetinfo } from '@/api/articles.js'
import { onLoad, onReady } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'

// 响应式数据
const medicineId = ref('')
const medicineInfo = ref({})
const loading = ref(true)
const error = ref(false)
const imgLoadError = ref(false)
const scrollIntoView = ref('')

// 格式化价格
const formatPrice = (price) => {
  if (!price && price !== 0) return '0.00'
  return Number(price).toFixed(2)
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '未知'
  // 简单的时间格式化，可根据实际需求扩展
  return new Date(time).toLocaleDateString() || '未知'
}

// 异步获取药品信息
async function getmedicineGetinfo() {
  loading.value = true
  error.value = false
  imgLoadError.value = false
  
  try {
    const res = await medicineGetinfo({ id: medicineId.value })
    medicineInfo.value = res.data || {}
  } catch (err) {
    console.error('获取药品信息失败:', err)
    error.value = true
  } finally {
    loading.value = false
  }
}

// 预览图片
function preview() {
  if (!medicineInfo.value.imgPath || imgLoadError.value) {
    uni.showToast({ title: '暂无图片可预览', icon: 'none' })
    return
  }
  
  uni.previewImage({ 
    urls: [medicineInfo.value.imgPath],
    current: medicineInfo.value.imgPath,
    success: () => {},
    fail: () => {
      uni.showToast({ title: '预览图片失败', icon: 'none' })
    }
  })
}

// 跳转咨询
function gotoConsult() {
  uni.switchTab({
  	url:"/pages/AIDoctor/AIDoctor"
  })
}

// 加入购物车
function addToCart() {
  uni.showToast({ title: '已加入购物车', icon: 'success' })
  // 实际项目中调用加入购物车接口
}

// 页面加载
onLoad((option) => {
  if (option.id) {
    medicineId.value = option.id
    getmedicineGetinfo()
  } else {
    loading.value = false
    error.value = true
  }
})

// 图片加载失败处理
const handleImgError = () => {
  imgLoadError.value = true
}
</script>

<style lang="scss" scoped>
/* 全局变量 */
$primary: #0d7377;
$warning: #f9c74f;
$danger: #e63946;
$secondary: #4361ee;
$orange: #f77f00;
$light-gray: #f5f5f5;
$border-gray: #e5e5e5;
$text-gray: #666;
$light-text: #999;
$radius: 16rpx;
$shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);

/* 加载/错误容器 */
.center {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
  
  &.loading-container {
    background: #fff;
    .loading-text {
      margin-top: 20rpx;
      font-size: 28rpx;
      color: $text-gray;
    }
  }
  
  &.error-container {
    background: #fff;
    .error-text {
      margin: 20rpx 0 40rpx;
      font-size: 30rpx;
      color: $danger;
    }
    
    .retry-btn {
      padding: 16rpx 60rpx;
      font-size: 28rpx;
      color: #fff;
      background: $primary;
      border-radius: 50rpx;
      border: none;
      &:hover {
        background: darken($primary, 10%);
      }
    }
  }
}

/* 主页面 */
.page {
  height: 100vh;
  background: #fff;
  /* 确保顶部内容不被遮挡 */
  padding-top: 1px;
}

/* 大图区域 - 关键优化：增加上下间距，修复被吞的问题 */
.hero-container {
  position: relative;
  width: 100%;
  height: 400rpx;
  background: $light-gray;
  /* 增加上下间距，解决顶部被吞的问题 */
  margin: 20rpx 0;
  /* 左右也增加一点间距，视觉更美观 */
  margin-left: 20rpx;
  margin-right: 20rpx;
  /* 圆角处理，提升美观度 */
  border-radius: $radius;
  /* 防止内容溢出 */
  overflow: hidden;
  
  .hero-img {
    width: 100%;
    height: 100%;
    /* 确保图片完全显示，不被裁剪 */
    display: block;
  }
  
  .img-placeholder {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    z-index: 1;
    
    .placeholder-text {
      margin-top: 16rpx;
      font-size: 24rpx;
      color: $light-text;
    }
  }
}

/* 头部信息 - 移除收藏相关样式 */
.header {
  padding: 0 24rpx 32rpx; /* 调整padding，移除顶部padding */
  
  .header-left {
    width: 100%;
    
    .medicine-name {
      font-size: 40rpx;
      font-weight: 700;
      color: #222;
      line-height: 1.4;
      display: block;
      margin-bottom: 8rpx;
    }
    
    .medicine-brand {
      font-size: 28rpx;
      color: $text-gray;
      display: block;
      margin-bottom: 20rpx;
    }
    
    .price-wrapper {
      display: flex;
      align-items: baseline;
      
      .price-label {
        font-size: 28rpx;
        color: $text-gray;
        margin-right: 8rpx;
      }
      
      .price-value {
        font-size: 48rpx;
        color: $warning;
        font-weight: 800;
      }
    }
  }
}

/* 信息组容器 */
.sections-container {
  margin-top: 16rpx;
  background: $light-gray;
  border-top-left-radius: $radius;
  border-top-right-radius: $radius;
}

/* 分段信息 */
.section {
  background: #fff;
  margin-bottom: 8rpx;
  padding: 24rpx;
  
  .section-header {
    display: flex;
    align-items: center;
    margin-bottom: 16rpx;
    
    .section-tag {
      font-size: 30rpx;
      font-weight: 600;
      color: #333;
      margin-left: 12rpx;
    }
  }
  
  .section-content {
    font-size: 30rpx;
    line-height: 1.8;
    color: #333;
    text-align: justify;
    
    &.danger {
      color: $danger;
    }
  }
}

/* 空数据样式 */
.empty-section {
  padding: 80rpx 40rpx;
  text-align: center;
  background: #fff;
  
  .empty-text {
    margin-top: 16rpx;
    font-size: 28rpx;
    color: $light-text;
  }
}

/* 底部信息 */
.footer {
  padding: 40rpx 24rpx 120rpx; /* 给底部操作栏留空间 */
  text-align: center;
  
  .update-time {
    font-size: 24rpx;
    color: $light-text;
    display: block;
  }
  
  .copyright {
    font-size: 22rpx;
    color: $light-text;
    margin-top: 8rpx;
    display: block;
  }
}

/* 底部固定操作栏 */
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  padding: 16rpx 24rpx;
  background: #fff;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.05);
  gap: 16rpx;
  
  .action-btn {
    flex: 1;
    height: 88rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 44rpx;
    border: none;
    font-size: 28rpx;
    color: #fff;
    
    uni-icons {
      margin-right: 8rpx;
    }
    
    &.consult-btn {
      background: $secondary;
      &:hover {
        background: darken($secondary, 10%);
      }
    }
    
    &.buy-btn {
      background: $warning;
      &:hover {
        background: darken($warning, 10%);
      }
    }
  }
}

/* 适配不同屏幕 */
@media (max-height: 667px) {
  .hero-container {
    height: 300rpx;
    margin: 16rpx;
  }
  
  .bottom-actions {
    padding: 12rpx 24rpx;
    
    .action-btn {
      height: 72rpx;
      font-size: 26rpx;
    }
  }
}
</style>