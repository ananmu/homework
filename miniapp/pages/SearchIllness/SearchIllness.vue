<template>
  <view class="illness-page">
    <view class="bg-decoration"></view>

    <view class="fixed-header">
      <view class="search-box">
        <uni-search-bar
          class="custom-search"
          placeholder="搜索疾病名称、症状..."
          bgColor="#f5f7fa"
          :radius="100"
          v-model="keyword"
          @input="onSearch"
          clearButton="auto"
          cancelButton="none"
        ></uni-search-bar>
      </view>

      <scroll-view scroll-x class="kind-scroll" :show-scrollbar="false">
        <view class="kind-wrapper">
          <view
            v-for="k in kindIllnessList"
            :key="k.id"
            class="kind-tag"
            :class="{ active: activeKind === k.id }"
            @tap="selectKind(k.id)"
          >
            <text v-if="activeKind === k.id">🐾</text>
            {{ k.name }}
          </view>
        </view>
      </scroll-view>
    </view>
    
    <view class="header-placeholder"></view>

    <scroll-view scroll-y class="scroll-content">
      <view class="card-list">
        <view
          v-for="item in showList"
          :key="item.id"
          class="card"
          @click="gotoDetail(item)"
        >
          <view class="img-box">
            <image class="pic" :src="item.imageUrl" mode="aspectFill" />
            <view class="kind-badge">{{ item.kindName }}</view>
          </view>

          <view class="info">
            <view class="top-row">
              <view class="name">{{ item.illnessName }}</view>
              <view class="views">
                <text class="fire-icon">🔥</text>
                {{ item.pageviews || 0 }}
              </view>
            </view>
            
            <view class="tags-row">
              <view class="mini-tag tag-blue" v-if="item.kindInfo">{{ shortText(item.kindInfo, 6) }}</view>
              <view class="mini-tag tag-orange">常见病</view>
            </view>

            <view class="desc-box">
              <view class="desc-row">
                <text class="label">症状</text>
                <text class="value text-ellipsis">
                  {{ item.illnessSymptom && item.illnessSymptom.length > 30 ? shortText(item.illnessSymptom, 18) : (item.illnessSymptom || '暂无详细症状描述') }}
                </text>
              </view>
              <view class="desc-row">
                <text class="label">诱因</text>
                <text class="value text-ellipsis">
                   {{ item.includeReason ? shortText(item.includeReason, 18) : '免疫力低下/环境因素' }}
                </text>
              </view>
            </view>
          </view>
        </view>
        
        <view style="height: 40rpx;"></view>
      </view>
    </scroll-view>

    <TabBar />
    </view>
</template>

<script setup>
import TabBar from '@/components/TabBar.vue'
import { illnessPage, illnessKindPage, illnessMedicinePage, pageviewPage, pageviewAdd } from '@/api/articles.js'
import { ref, computed } from 'vue'

/* ---------- 基础变量 ---------- */
const kindIllnessList = ref([])
const IllnessList = ref([])
const keyword = ref('')
const activeKind = ref(0)
const IllnessMedicineList = ref([])
const pageviewList = ref([])

/* ---------- 图片资源 (建议替换为猫咪相关图片) ---------- */
const catImages = [
  '/static/images/cat1.jpg', // 请确保这些图片存在，或者换回之前的 pig 图片
  '/static/images/cat2.jpg',
  '/static/images/cat3.jpg',
  '/static/images/cat4.jpg'
]

// 假如没有猫咪图片，回退策略
const pigImages = [
  '/static/images/pig1.jpg',
  '/static/images/pig2.jpg',
  '/static/images/pig3.jpg',
  '/static/images/pig4.jpg',
  '/static/images/pig5.jpg'
]

// 稳定随机
function getStableRandomImage(id) {
  const hash = Array.from(String(id)).reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  // 优先使用 catImages，如果没有则使用 pigImages
  // 实际项目中请替换为真实的猫咪图片路径
  const source = catImages.length > 0 ? catImages : pigImages 
  // 这里为了演示不报错，暂时还是用你原来的图片逻辑，你可以把上面的 catImages 换成真实的
  return pigImages[hash % pigImages.length]
}

/* ---------- 导航 ---------- */
const gotoDetail = async (item) => {
  try{
    await pageviewAdd({
      illnessId: item.id,
      pageviews: (item.pageviews || 0) + 1
    })
    item.pageviews = (item.pageviews || 0) + 1
  } catch(e){
    console.error('浏览量+1失败',e)
  }
  
  uni.navigateTo({
    url: `/pages/SearchIllness/IllnessDetail/IllnessDetail?id=${item.id}`
  })
}

/* ---------- API 请求逻辑 (保持不变) ---------- */
async function getpageviewPage() {
  try {
    const res = await pageviewPage({ pageNum: 1, pageSize: 200 })
    pageviewList.value = res.data.data || []
  } catch {}
}

async function getillnessMedicinePage() {
  try {
    const res = await illnessMedicinePage({ pageNum: 1, pageSize: 100 })
    IllnessMedicineList.value = res.data.data
  } catch {}
}

async function getKind() {
  try {
    const res = await illnessKindPage({ pageNum: 1, pageSize: 100 })
    kindIllnessList.value = [{ id: 0, name: '全部' }, ...res.data.data]
  } catch {}
}

async function getList() {
  try {
    const res = await illnessPage({ pageNum: 1, pageSize: 200 })
    IllnessList.value = res.data.data
  } catch {}
}

function mergeAll(list1, kinds, views) {
  const kindMap = new Map(kinds.map(k => [k.id, { name: k.name, info: k.info }]))
  const viewMap = new Map()
  views.forEach(v => {
    viewMap.set(v.illnessId, (viewMap.get(v.illnessId) || 0) + v.pageviews)
  })

  return list1.map(it => {
    const { name = '', info = '' } = kindMap.get(it.kindId) || {}
    return {
      ...it,
      kindName: name,
      kindInfo: info,
      pageviews: viewMap.get(it.id) || 0,
      imageUrl: getStableRandomImage(it.id)
    }
  })
}

/* ---------- 搜索 & 筛选 ---------- */
const onSearch = () => {}
function selectKind(id) {
  activeKind.value = id
}

/* ---------- 最终展示 ---------- */
const showList = computed(() => {
  let list = IllnessList.value
  if (activeKind.value) list = list.filter(i => i.kindId === activeKind.value)
  if (keyword.value.trim()) {
    const key = keyword.value.trim().toLowerCase()
    list = list.filter(
      i =>
        i.kindName?.toLowerCase().includes(key) ||
        i.illnessName?.toLowerCase().includes(key) ||
        i.illnessSymptom?.toLowerCase().includes(key)
    )
  }
  return list
})

function shortText(text, maxLen = 50) {
  if (!text) return ''
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

/* ---------- 初始化 ---------- */
Promise.all([getKind(), getpageviewPage(), getList()]).then(() => {
  IllnessList.value = mergeAll(IllnessList.value, kindIllnessList.value, pageviewList.value)
})
getillnessMedicinePage()
</script>

<style lang="scss" scoped>
/* 变量定义：暖心猫咪配色 */
$primary-color: #ff9a9e;
$primary-gradient: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
$bg-color: #f7f8fc;
$text-main: #333;
$text-sub: #999;

.illness-page {
  background-color: $bg-color;
  min-height: 100vh;
  position: relative;
  /* 防止 H5 端 Tabbar 遮挡 */
  /* #ifdef H5 */
  padding-bottom: 100rpx;
  /* #endif */
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 400rpx;
  background: linear-gradient(180deg, #fff1eb 0%, rgba(247, 248, 252, 0) 100%);
  z-index: 0;
  pointer-events: none;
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
  padding-bottom: 10rpx;
}

.header-placeholder {
  height: 200rpx; /* 根据 header 高度调整 */
}

/* 搜索框样式优化 */
.search-box {
  padding: 10rpx 20rpx;
}
:deep(.uni-searchbar) {
  padding: 10rpx !important;
}
:deep(.uni-searchbar__box) {
  border: 2rpx solid transparent !important;
  transition: all 0.3s;
}
/* 搜索框聚焦效果（如果支持） */
:deep(.uni-searchbar__box:active) {
  border-color: #ff9a9e !important;
  background-color: #fff !important;
}

/* 分类滚动条 */
.kind-scroll {
  white-space: nowrap;
  padding: 10rpx 0 20rpx;
}
.kind-wrapper {
  display: flex;
  padding: 0 24rpx;
}
.kind-tag {
  display: inline-flex;
  align-items: center;
  padding: 12rpx 34rpx;
  margin-right: 20rpx;
  font-size: 28rpx;
  color: #666;
  border-radius: 50rpx;
  background: #f0f2f5;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 2rpx solid transparent;

  &.active {
    background: $primary-gradient;
    color: #fff;
    font-weight: 600;
    box-shadow: 0 8rpx 20rpx rgba(255, 154, 158, 0.3);
    transform: scale(1.05);
    border-color: transparent;
  }
}

/* 列表区域 */
.scroll-content {
  height: calc(100vh - 200rpx); /* 减去顶部高度 */
}
.card-list {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 30rpx;
}

/* 卡片样式升级 */
.card {
  display: flex;
  background: #fff;
  border-radius: 32rpx; /* 更圆润 */
  box-shadow: 0 10rpx 40rpx rgba(0, 0, 0, 0.04);
  overflow: hidden;
  transition: all 0.2s ease;
  padding: 24rpx;
  position: relative;
  
  &:active {
    transform: scale(0.98);
  }

  /* 左侧图片区 */
  .img-box {
    position: relative;
    width: 200rpx;
    height: 200rpx;
    border-radius: 24rpx;
    overflow: hidden;
    flex-shrink: 0;
    margin-right: 24rpx;
    box-shadow: 0 4rpx 10rpx rgba(0,0,0,0.1);

    .pic {
      width: 100%;
      height: 100%;
    }

    /* 图片上的分类标签 */
    .kind-badge {
      position: absolute;
      top: 0;
      left: 0;
      background: rgba(0,0,0,0.6);
      backdrop-filter: blur(4px);
      color: #fff;
      font-size: 20rpx;
      padding: 4rpx 12rpx;
      border-bottom-right-radius: 16rpx;
    }
  }

  /* 右侧信息区 */
  .info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    overflow: hidden; /* 防止文字溢出 */

    .top-row {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 8rpx;

      .name {
        font-size: 32rpx;
        font-weight: 700;
        color: $text-main;
        line-height: 1.4;
        /* 最多显示一行，超出省略 */
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 260rpx;
      }
      .views {
        font-size: 22rpx;
        color: #bbb;
        display: flex;
        align-items: center;
        .fire-icon { margin-right: 4rpx; font-size: 20rpx; }
      }
    }
    
    .tags-row {
      display: flex;
      gap: 10rpx;
      margin-bottom: 16rpx;
      
      .mini-tag {
        font-size: 20rpx;
        padding: 2rpx 12rpx;
        border-radius: 8rpx;
        
        &.tag-blue { background: #e8f4ff; color: #4a90e2; }
        &.tag-orange { background: #fff7e6; color: #ff9a9e; }
      }
    }

    .desc-box {
      background: #f9fafc;
      border-radius: 16rpx;
      padding: 12rpx;
      
      .desc-row {
        display: flex;
        align-items: center;
        font-size: 22rpx;
        margin-bottom: 4rpx;
        
        &:last-child { margin-bottom: 0; }

        .label {
          color: #999;
          margin-right: 12rpx;
          flex-shrink: 0;
          font-weight: 600;
        }
        .value {
          color: #555;
          flex: 1;
        }
        .text-ellipsis {
           overflow: hidden;
           text-overflow: ellipsis;
           white-space: nowrap;
        }
      }
    }
  }
}
</style>