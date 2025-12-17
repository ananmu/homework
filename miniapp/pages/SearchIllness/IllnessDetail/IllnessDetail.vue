<template>
  <view v-if="loading" class="center">
    <image class="loading-icon" src="/static/images/loading-cat.gif" mode="aspectFit" />
    <text class="loading-text">喵医生正在努力调取病历…</text>
  </view>

  <view v-else-if="error" class="center">
    <image class="error-icon" src="/static/images/error-cat.png" mode="aspectFit" />
    <text class="error-text">病历调取失败 Meow~</text>
    <button class="retry" @click="loadAll">重新调取</button>
  </view>

  <scroll-view v-else scroll-y class="page">
    
    <view class="record-header-no-img">
      <view class="header-top">
        <text class="name">{{ illnessData.illnessName }}</text>
        <view class="update-info">
          <text class="fire-icon">🔥</text>
          <text>{{ illnessData.pageviews || 0 }} 热度</text>
        </view>
      </view>

      <view class="header-bottom">
        <text class="id-badge">编号：{{ illnessData.id }}</text>
        <text class="time">更新于 {{ illnessData.updateTime ? illnessData.updateTime.split(' ')[0] : '' }}</text>
      </view>
    </view>

    <view class="block first-block">
      <view class="block-hd">
        <image class="hd-icon" src="/static/images/icon-reason.png" />
        <text class="hd-txt">诱因分析</text>
      </view>
      <view class="block-bd rich-text-wrap">
        <mp-html :content="illnessData.includeReason" />
      </view>
    </view>

    <view class="block">
      <view class="block-hd">
        <image class="hd-icon" src="/static/images/icon-symptom.png" />
        <text class="hd-txt">主要症状</text>
      </view>
      <view class="block-bd rich-text-wrap">
        <mp-html :content="illnessData.illnessSymptom" />
      </view>
    </view>

    <view class="block special-block">
      <view class="block-hd">
        <image class="hd-icon" src="/static/images/icon-special.png" />
        <text class="hd-txt special-txt">特殊症状 / 并发症</text>
      </view>
      <view class="block-bd rich-text-wrap">
        <mp-html :content="illnessData.specialSymptom" />
      </view>
    </view>

    <view class="block drug-block">
      <view class="block-hd">
        <image class="hd-icon" src="/static/images/icon-medicine.png" />
        <text class="hd-txt">推荐用药方案</text>
        <view class="hd-sub-badge">共 {{ medicineList.length }} 种</view>
      </view>

      <view class="drug-list">
        <view
          class="drug-card"
          v-for="m in medicineList"
          :key="m.id"
          @click="toDrugDetail(m.id)"
        >
          <image 
            class="drug-img" 
            :src="m.imgPath || '/static/images/default-drug.png'" 
            mode="aspectFill" 
          />
          
          <view class="drug-info">
            <view class="info-hd">
              <text class="name">{{ m.medicineName }}</text>
              <text class="price">¥{{ m.medicinePrice }}</text>
            </view>

            <text class="brand">{{ m.medicineBrand }}</text>
            <text class="effect text-ellipsis-2">{{ m.medicineEffect }}</text>

            <view class="tags">
              <text class="tag-small tag-usage">用法：{{ m.usAge }}</text>
              <text class="tag-small tag-taboo" v-if="m.taboo">禁忌：{{ m.taboo }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="footer">
      <text>创建于 {{ illnessData.createTime }}</text>
      <text>🐱 AI喵医生提供专业支持</text>
    </view>
    
    <view class="safe-area-bottom"></view>
  </scroll-view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  illnessGetinfo,
  illnessMedicinePage,
  medicineGetinfo
} from '@/api/articles.js'

// ======================================================
// 响应式数据定义
// ======================================================
const loading = ref(true)
const error = ref(false)
const illnessData = ref({})
const medicineList = ref([])
const illnessId = ref('')

// ======================================================
// 页面加载
// ======================================================
onLoad((opt) => {
  illnessId.value = opt.id
  loadAll()
})

// ======================================================
// 核心函数区
// ======================================================

async function loadAll() {
  loading.value = true
  error.value = false
  try {
    await getIllnessInfo()
    await getMedicineList()
  } catch {
    error.value = true
  } finally {
    // 增加一个短暂的延时，让加载动画更平滑
    setTimeout(() => {
      loading.value = false
    }, 300)
  }
}

async function getIllnessInfo() {
  const res = await illnessGetinfo({ id: illnessId.value })
  illnessData.value = res.data
}

async function getMedicineList() {
  const rel = await illnessMedicinePage({
    pageNum: 1,
    pageSize: 100
  })

  const ids = rel.data.data
    .filter(i => i.illnessId === illnessData.value.id)
    .map(i => i.medicineId)

  if (!ids.length) {
    medicineList.value = [] // 确保清空
    return
  }

  const tasks = ids.map(id => medicineGetinfo({ id }))
  const resArr = await Promise.all(tasks)
  medicineList.value = resArr.map(r => r.data)
}

function toDrugDetail(id) {
  uni.navigateTo({ url: `/pages/medicine/medicineDetail?id=${id}` })
}
</script>

<style lang="scss" scoped>
/* ======================== 全局样式变量 (暖色调) ======================== */
$primary-gradient: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
$primary-light: #fff0f0;
$danger: #ff6b6b;
$text-main: #333;
$text-sub: #999;
$radius: 32rpx;
$shadow: 0 10rpx 30rpx rgba(255, 154, 158, 0.15);

/* ======================== 页面布局 ======================== */
.page {
  background: linear-gradient(180deg, #fff1eb 0%, #f7f8fc 100%);
  min-height: 100vh;
}

/* ======================== 加载 / 错误页 ======================== */
.center {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff1eb;

  .loading-icon, .error-icon {
    width: 200rpx;
    height: 200rpx;
    margin-bottom: 30rpx;
  }

  .loading-text,
  .error-text {
    font-size: 32rpx;
    color: $text-sub;
  }

  .retry {
    margin-top: 40rpx;
    padding: 16rpx 60rpx;
    font-size: 30rpx;
    color: #fff;
    background: $primary-gradient;
    border-radius: 50rpx;
    box-shadow: 0 6rpx 16rpx rgba(255, 154, 158, 0.3);
    border: none;
    &:active { transform: scale(0.98); }
  }
}

/* ======================== 病历头部 (无图版) ======================== */
.record-header-no-img {
  background: $primary-gradient;
  color: #fff;
  /* 增加顶部内边距，让内容不要太靠上 */
  padding: 60rpx 40rpx 80rpx; 
  border-bottom-left-radius: 40rpx;
  border-bottom-right-radius: 40rpx;
  box-shadow: 0 10rpx 20rpx rgba(255, 154, 158, 0.2);
  display: flex;
  flex-direction: column;
  gap: 24rpx;

  .header-top {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    
    .name {
      font-size: 48rpx; /* 加大字体 */
      font-weight: 800;
      line-height: 1.3;
      text-shadow: 0 2rpx 4rpx rgba(0,0,0,0.1);
      flex: 1; /* 占据左侧空间 */
      margin-right: 20rpx;
    }

    .update-info {
      font-size: 24rpx;
      opacity: 0.95;
      display: flex;
      align-items: center;
      background: rgba(255,255,255,0.25);
      padding: 6rpx 16rpx;
      border-radius: 30rpx;
      white-space: nowrap;
      flex-shrink: 0; /* 不被挤压 */
      .fire-icon { margin-right: 6rpx; font-size: 22rpx;}
    }
  }

  .header-bottom {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 24rpx;
    opacity: 0.9;
    
    .id-badge {
      background: rgba(255,255,255,0.2);
      padding: 4rpx 12rpx;
      border-radius: 8rpx;
      letter-spacing: 1rpx;
    }
    
    .time {
      font-style: italic;
    }
  }
}

/* ======================== 通用内容块 ======================== */
.block {
  margin: 0 24rpx 30rpx;
  background: #fff;
  border-radius: $radius;
  box-shadow: $shadow;
  padding: 32rpx;
  
  /* 第一个卡片向上偏移量加大，产生更强的层叠感 */
  &.first-block { margin-top: -50rpx; }

  &-hd {
    display: flex;
    align-items: center;
    margin-bottom: 24rpx;
    padding-bottom: 16rpx;
    border-bottom: 2rpx solid #f5f5f5;

    .hd-icon {
      width: 44rpx;
      height: 44rpx;
      margin-right: 16rpx;
    }

    .hd-txt {
      font-size: 34rpx;
      font-weight: 700;
      color: $text-main;
    }
    
    /* 特殊症状标题标红 */
    .special-txt { color: $danger; }

    .hd-sub-badge {
      margin-left: auto;
      font-size: 24rpx;
      color: #ff9a9e;
      background: #fff0f0;
      padding: 4rpx 16rpx;
      border-radius: 20rpx;
    }
  }

  /* 富文本容器样式 */
  .rich-text-wrap {
    font-size: 30rpx;
    line-height: 1.7;
    color: #555;
    /* 确保富文本内的图片自适应 */
    :deep(img) {
      max-width: 100%;
      height: auto;
      border-radius: 12rpx;
      margin: 10rpx 0;
    }
  }
}

/* 特殊症状卡片强调 */
.special-block {
  border: 2rpx solid #ffecec;
  background: #fffbfc;
}

/* ======================== 药品列表 ======================== */
.drug-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
  margin-top: 24rpx;
}

.drug-card {
  display: flex;
  background: #fff; /* 卡片背景改回白色，更干净 */
  border-radius: $radius;
  padding: 24rpx;
  gap: 24rpx;
  border: 2rpx solid #f5f5f5;
  transition: all 0.2s;

  &:active {
    background: #f9f9f9;
    transform: scale(0.99);
  }

  .drug-img {
    width: 160rpx;
    height: 160rpx;
    border-radius: 20rpx;
    flex-shrink: 0;
    border: 1rpx solid #eee;
  }

  .drug-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .info-hd {
      display: flex;
      justify-content: space-between;
      align-items: baseline;

      .name {
        font-size: 34rpx;
        font-weight: 700;
        color: $text-main;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .price {
        font-size: 38rpx;
        color: $danger;
        font-weight: 800;
        margin-left: 10rpx;
      }
    }

    .brand {
      font-size: 26rpx;
      color: $text-sub;
      margin-top: 8rpx;
    }

    .text-ellipsis-2 {
      font-size: 28rpx;
      color: #666;
      margin-top: 12rpx;
      line-height: 1.5;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
    }

    .tags {
      margin-top: 16rpx;
      display: flex;
      flex-wrap: wrap;
      gap: 12rpx;

      .tag-small {
        font-size: 22rpx;
        padding: 6rpx 16rpx;
        border-radius: 12rpx;
        
        /* 用法标签：暖橙色 */
        &.tag-usage {
          color: #ff9a9e;
          background: #fff0f0;
          border: 1rpx solid #ffdbdb;
        }

        /* 禁忌标签：红色 */
        &.tag-taboo {
          color: $danger;
          background: #ffebeb;
          border: 1rpx solid #ffd6d6;
        }
      }
    }
  }
}

/* ======================== 底部 ======================== */
.footer {
  text-align: center;
  font-size: 22rpx;
  color: #bbb;
  padding: 40rpx 0;

  text {
    display: block;
    margin-top: 8rpx;
  }
}
.safe-area-bottom {
  height: constant(safe-area-inset-bottom);
  height: env(safe-area-inset-bottom);
}
</style>