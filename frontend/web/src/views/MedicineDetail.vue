<template>
  <div class="detail-page">
    <div class="nav-header-bg">
      <div class="nav-center">
        <nav2 />
      </div>
    </div>

    <main class="main-content">

      <div v-if="loading" class="loading-wrap">
        <el-icon class="is-loading"><Loading /></el-icon> 正在加载药品档案...
      </div>

      <div v-else-if="error" class="error-wrap">
        <el-empty description="药品信息获取失败">
          <el-button type="primary" @click="fetchInfo">刷新重试</el-button>
          <el-button @click="$router.back()">返回列表</el-button>
        </el-empty>
      </div>

      <article v-else class="detail-card">
        <div class="action-bar">
          <el-button link class="back-btn" @click="$router.back()">
            <el-icon class="icon-left"><ArrowLeft /></el-icon> 返回药品列表
          </el-button>
        </div>

        <div class="detail-body">
          <div class="left-column">
            <div class="image-wrapper">
              <img :src="formatImagePath(medicine.imgPath)" alt="Medicine Image" />
            </div>

            <div class="price-box">
              <span class="currency">¥</span>
              <span class="amount">{{ Number(medicine.medicinePrice).toFixed(2) }}</span>
            </div>
          </div>

          <div class="right-column">
            <header class="header-info">
              <h1 class="title">{{ medicine.medicineName }}</h1>

              <div class="meta-row">
                 <span class="brand-tag">{{ medicine.medicineBrand }}</span>
                 <span class="update-time">更新于: {{ formatTime(medicine.updateTime) }}</span>
              </div>
            </header>

            <div class="info-content">
              <div class="info-block">
                <div class="block-title">
                  <el-icon><FirstAidKit /></el-icon> 主治功效
                </div>
                <p class="block-text">{{ medicine.medicineEffect }}</p>
              </div>

              <div class="info-block">
                <div class="block-title">
                  <el-icon><Timer /></el-icon> 用法用量
                </div>
                <p class="block-text">{{ medicine.usAge }}</p>
              </div>

              <div class="info-block warning-box" v-if="medicine.taboo">
                <div class="block-title danger">
                  <el-icon><Warning /></el-icon> 禁忌/注意事项
                </div>
                <p class="block-text danger-text">{{ medicine.taboo }}</p>
              </div>

              <div class="info-block" v-if="medicine.interaction">
                 <div class="block-title">
                  <el-icon><Connection /></el-icon> 相互作用
                </div>
                <p class="block-text">{{ medicine.interaction }}</p>
              </div>

              <div class="keywords-row">
                 <span class="label">关键词：</span>
                 <span class="tag" v-for="(k,i) in (medicine.keyword||'').split(/[,，]/)" :key="i">{{k}}</span>
              </div>
            </div>
          </div>
        </div>
      </article>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Loading, FirstAidKit, Timer, Warning, Connection } from '@element-plus/icons-vue'
import nav2 from '@/components/nav2.vue'
import { getmedicineInfo } from '@/api/admin/medicine.js'

const route = useRoute()
const router = useRouter()
const id = route.params.id

const loading = ref(true)
const error = ref(false)
const medicine = ref({})

async function fetchInfo() {
  loading.value = true
  error.value = false
  try {
    const res = await getmedicineInfo(id)
    medicine.value = res.data ?? res
  } catch (err) {
    error.value = true
  } finally {
    loading.value = false
  }
}

function formatImagePath(p) { return (p || '').replace(/[<>]/g, '') }
function formatTime(t) { return t ? t.split(' ')[0] : '2025-01-01' }

onMounted(() => {
  if (!id) return router.replace({ name: 'FineMedicine' })
  fetchInfo()
})
</script>

<style scoped>
/* ================= 1. 全局背景与布局修正 ================= */

/* 页面整体背景：还原截图中的暖米色 */
.detail-page {
  background-color: #fffdf5;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 顶部导航背景：与页面背景一致或略深，带底边线 */
.nav-header-bg {
  width: 100%;
  background-color: #fffdf5; /* 保持一致 */
  border-bottom: 1px solid #efe6d5; /* 淡黄分割线 */
  padding-bottom: 10px;
  position: fixed; /* 固定头部，防止滚动消失 */
  top: 0;
  left: 0;
  z-index: 999;
}
.nav-center {
  max-width: 1200px;
  margin: 0 auto;
}

/* 2. 主内容区下移修复：
   因为头部固定了 (position: fixed)，或者为了避开头部，
   我们需要给 main-content 一个巨大的 padding-top/margin-top
*/
.main-content {
  max-width: 1100px;
  margin: 0 auto;
  width: 100%;
  /* 核心修改：距离顶部 100px，确保返回按钮绝对可见 */
  padding-top: 110px;
  padding-bottom: 60px;
  padding-left: 20px;
  padding-right: 20px;
}

.loading-wrap, .error-wrap { text-align: center; padding-top: 100px; color: #999; }

/* ================= 3. 详情卡片样式 ================= */

/* 卡片本体：纯白背景，浮在米色大背景上 */
.detail-card {
  background: #ffffff;
  border-radius: 16px;
  /* 柔和阴影 */
  box-shadow: 0 4px 20px rgba(0,0,0,0.03);
  padding: 40px;
  border: 1px solid #f8f8f8;
}

/* 返回按钮栏 */
.action-bar {
  margin-bottom: 30px;
}
.back-btn {
  font-size: 15px;
  color: #666;
}
.back-btn:hover { color: #00c68e; }
.icon-left { margin-right: 5px; }

/* 内容布局 Flex */
.detail-body {
  display: flex;
  align-items: flex-start;
  /* 这里虽然有 gap，但我们为了更强的隔离，会使用 padding-left */
  gap: 0;
}

/* --- 左侧区域 --- */
.left-column {
  width: 360px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.image-wrapper {
  width: 100%;
  height: 320px; /* 图片高度 */
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}
.image-wrapper img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

/* 价格条：粉色背景 */
.price-box {
  background: #fff0f0; /* 浅粉色背景 */
  border-radius: 8px;
  padding: 15px;
  text-align: center;
  color: #f56c6c;
  font-weight: 800;
}
.currency { font-size: 20px; margin-right: 5px; }
.amount { font-size: 32px; }

/* --- 右侧区域 (核心修复) --- */
.right-column {
  flex: 1;
  /* 核心修改：左内边距 60px，让文字远离图片 */
  padding-left: 60px;
}

.header-info {
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 20px;
  margin-bottom: 25px;
}
.title {
  font-size: 28px;
  color: #333;
  margin: 0 0 15px 0;
  font-weight: 700;
}
.meta-row { display: flex; align-items: center; gap: 15px; }
.brand-tag {
  color: #409eff;
  background: #ecf5ff;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 600;
}
.update-time { color: #999; font-size: 13px; }

/* 信息块 */
.info-content {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.block-title {
  font-size: 16px;
  font-weight: 700;
  color: #00c68e; /* 绿色标题 */
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.block-text {
  color: #555;
  line-height: 1.8;
  font-size: 15px;
  margin: 0;
}

/* 禁忌警告 */
.warning-box {
  background: #fffcf0; /* 淡黄背景 */
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #fdf6ec;
}
.block-title.danger { color: #f56c6c; }
.danger-text { color: #f56c6c; font-weight: 500; }

.keywords-row {
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px dashed #eee;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.keywords-row .label { color: #999; font-size: 14px; }
.tag {
  background: #f4f4f5; color: #909399; font-size: 12px;
  padding: 4px 12px; border-radius: 12px;
}

/* 响应式：屏幕变窄时改为上下布局 */
@media (max-width: 900px) {
  .detail-body { flex-direction: column; }
  .right-column { padding-left: 0; padding-top: 30px; } /* 取消左间距，改为上间距 */
  .left-column { width: 100%; }
  .image-wrapper { height: auto; aspect-ratio: 1/1; }
}
</style>