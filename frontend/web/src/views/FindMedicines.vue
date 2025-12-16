<template>
  <div class="medicine-page">
    <div class="nav-header-bg">
      <div class="nav-center">
         <nav2 />
      </div>
    </div>

    <div class="main-container">

      <aside class="left-panel" :class="{ collapsed: collapsedTags }">
        <div class="tags-header">
          <div class="filter-title">
            <el-icon><Filter /></el-icon> 分类筛选
          </div>
          <button class="collapse-btn" @click="collapsedTags = !collapsedTags">
            {{ collapsedTags ? '展开' : '收起' }}
          </button>
        </div>

        <div class="tag-list">
          <button
            class="category-btn"
            :class="{ active: currentTag === '' }"
            @click="selectTag('')"
          >
            全部
          </button>

          <button
            v-for="t in allTags"
            :key="t"
            class="category-btn"
            :class="{ active: currentTag === t }"
            @click="selectTag(t)"
          >
            {{ t }}
          </button>
        </div>
      </aside>

      <main class="right-panel">

        <div class="search-section">
          <el-input
            v-model="searchText"
            placeholder="🔍 搜索药品名 / 适应症 / 关键词..."
            clearable
            size="large"
            @clear="onSearchClear"
            @input="onSearchInput"
            class="search-input-force-visible"
          >
          </el-input>
        </div>

        <section class="list-area">
          <div v-if="loading" class="skeleton-wrap">
            <div class="skeleton-card" v-for="n in 4" :key="n"></div>
          </div>

          <div v-else>
            <div v-if="filteredList.length === 0" class="no-result">
              <el-empty description="未找到相关药品" />
            </div>

            <div class="medicine-list">
              <article
                v-for="medicine in pagedList"
                :key="medicine.id"
                class="medicine-card"
                @click="openDetail(medicine.id)"
              >
                <div class="card-img-box">
                  <img
                    :src="formatImagePath(medicine.imgPath)"
                    alt="药品封面"
                    loading="lazy"
                  />
                </div>

                <div class="card-content">
                  <div class="card-header">
                    <h4 class="card-title">{{ medicine.medicineName }}</h4>
                    <span class="card-price">¥{{ Number(medicine.medicinePrice).toFixed(2) }}</span>
                  </div>

                  <p class="card-desc">{{ medicine.medicineEffect }}</p>

                  <div class="card-meta-rows">
                    <div class="meta-row warning" v-if="medicine.taboo">
                      <span class="label">禁忌：</span>
                      <span class="text">{{ medicine.taboo }}</span>
                    </div>

                    <div class="meta-row success">
                       <span class="label">药效：</span>
                       <span class="text">{{ medicine.keyword }}</span>
                    </div>

                    <div class="meta-row info">
                      <span class="brand-tag">品牌：{{ medicine.medicineBrand }}</span>
                      <span class="type-tag" :class="getTypeClass(medicine.medicineType)">
                        {{ getMedicineTypeName(medicine.medicineType) }}
                      </span>
                    </div>
                  </div>

                  <div class="card-footer">
                    <span class="usage-text">用法：{{ shorten(medicine.usAge, 30) }}</span>
                    <span class="danger-tip" v-if="medicine.taboo">⚠️ 切忌乱用</span>
                  </div>
                </div>
              </article>
            </div>
          </div>
        </section>

        <footer class="pagination-wrap">
          <el-pagination
            v-if="filteredList.length > 0"
            background
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="filteredList.length"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </footer>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { Filter } from '@element-plus/icons-vue'
import nav2 from '@/components/nav2.vue'
import { medicinePage } from '@/api/admin/medicine.js'
import debounce from 'lodash/debounce'

const router = useRouter()
const collapsedTags = ref(false)
const currentTag = ref('')
const searchText = ref('')
const loading = ref(true)
const currentPage = ref(1)
const pageSize = ref(5)
const medicinePageData = shallowRef([])
const allItemsCache = shallowRef([])

// API 与 逻辑部分保持不变
const fetchData = async () => {
  loading.value = true
  try {
    const res = await medicinePage({ pageNum: 1, pageSize: 999 })
    if (res && (res.code === 200 || res.data)) {
      const data = res.data.data || res.data || []
      medicinePageData.value = data
      allItemsCache.value = data
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => { fetchData() })

const debouncedSearch = debounce(() => { currentPage.value = 1 }, 300)
function onSearchInput() { debouncedSearch() }
function onSearchClear() { searchText.value = ''; currentPage.value = 1 }
function selectTag(tag) { currentTag.value = tag; currentPage.value = 1 }
const handlePageChange = (page) => { currentPage.value = page }
function openDetail(id) { router.push({ name: 'MedicineDetail', params: { id } }) }

const allTags = computed(() => {
  const set = new Set()
  const source = allItemsCache.value
  source.forEach((it) => {
    (it.keyword || '').split(/[,，]/).forEach(k => { const s = k.trim(); if (s) set.add(s) })
  })
  return Array.from(set)
})

const filteredList = computed(() => {
  const list = medicinePageData.value || [];
  const q = searchText.value.trim().toLowerCase();
  return list.filter(item => {
    const hitTag = !currentTag.value || (item.keyword || '').includes(currentTag.value);
    const hitKeyword = !q || (item.medicineName || '').toLowerCase().includes(q) || (item.medicineEffect || '').toLowerCase().includes(q) || (item.keyword || '').toLowerCase().includes(q);
    return hitTag && hitKeyword;
  });
});

const pagedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredList.value.slice(start, end);
});

const getMedicineTypeName = (t) => { const map = { 0: '西药', 1: '中药', 2: '中成药' }; return map[+t] || '其他' }
const getTypeClass = (t) => { if (t === 0) return 'western'; if (t === 1) return 'chinese'; return 'neutral' }
const formatImagePath = (p) => (p || '').replace(/[<>]/g, '')
const shorten = (str, len) => (str && str.length > len ? str.slice(0, len) + '…' : str)
</script>

<style scoped>
/* ================= CSS 配色核心修复区 ================= */

/* 1. 全局背景：改为淡米黄色 (#fffdf5)
   这是猫咪主题页面的核心基调
*/
.medicine-page {
  background-color: #fffdf5; /* 核心修改 */
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 2. 顶部导航背景：改为纯白 (#ffffff)
   并加上一条淡黄色的底边
*/
.nav-header-bg {
  width: 100%;
  background-color: #ffffff !important; /* 核心修改 */
  border-bottom: 1px solid #f0e6d2;      /* 核心修改 */
  padding-top: 10px;
  padding-bottom: 15px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02); /* 增加一点点轻微的层次感 */
}
.nav-center {
  max-width: 1200px;
  margin: 0 auto;
}

/* 主容器布局 */
.main-container {
  width: 100%;
  max-width: 1200px;
  margin: 50px auto 30px auto;
  display: flex;
  gap: 24px;
  padding: 0 20px;
  align-items: flex-start;
}

/* 3. 左侧分类栏：必须是纯白背景 (#ffffff)
   这样才能在米黄背景上显现出来，并加上阴影
*/
.left-panel {
  width: 180px;
  flex-shrink: 0;
  position: sticky;
  top: 20px;
  background: #ffffff; /* 核心修改 */
  border-radius: 16px; /* 加圆角 */
  padding: 16px;       /* 加内边距 */
  box-shadow: 0 4px 12px rgba(0,0,0,0.03); /* 加阴影 */
}
.left-panel.collapsed { width: 60px; padding: 16px 8px; }

.tags-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 4px;
}
.filter-title { font-weight: 800; color: #333; display: flex; align-items: center; gap: 6px; font-size: 16px; }
.collapse-btn { font-size: 12px; color: #888; border: 1px solid #ddd; background: #fff; padding: 2px 8px; cursor: pointer; border-radius: 4px; }
.tag-list { display: flex; flex-direction: column; gap: 8px; }

.category-btn {
  width: 100%; padding: 10px 16px; border: none; background: #f5f7fa; color: #606266;
  border-radius: 20px; text-align: center; font-size: 14px; cursor: pointer; transition: all 0.2s; font-weight: 500;
}
.category-btn:hover { background: #e6eefb; color: #409eff; }
.category-btn.active { background: #00c68e; color: #fff; font-weight: 600; box-shadow: 0 3px 8px rgba(0, 198, 142, 0.3); }

/* 右侧内容 */
.right-panel { flex: 1; min-width: 0; }

.search-section {
  margin-bottom: 30px;
  padding: 0 10px;
}

/* 搜索框样式保持之前的“强制可见”状态 */
:deep(.search-input-force-visible .el-input__wrapper) {
  background-color: #fff !important;
  border: 1px solid #aaa !important;
  box-shadow: 0 3px 8px rgba(0,0,0,0.06) !important;
  border-radius: 8px;
  padding: 6px 15px;
  height: 48px;
}
:deep(.search-input-force-visible .el-input__wrapper:hover) { border-color: #666 !important; }
:deep(.search-input-force-visible .el-input__wrapper.is-focus) { border-color: #00c68e !important; box-shadow: 0 0 0 3px rgba(0, 198, 142, 0.15) !important; }
:deep(.search-input-force-visible .el-input__inner) { font-size: 15px; color: #333; }

/* 卡片列表 */
.medicine-list { display: flex; flex-direction: column; gap: 20px; }

/* 4. 药品卡片：纯白背景 (#ffffff)
*/
.medicine-card {
  display: flex;
  background: #ffffff; /* 核心修改 */
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0; /* 边框颜色调淡一点 */
  cursor: pointer; transition: transform 0.2s, box-shadow 0.2s; position: relative; gap: 24px;
}
.medicine-card:hover { transform: translateY(-3px); box-shadow: 0 8px 24px rgba(0,0,0,0.08); border-color: #dcdfe6; }

.card-price { position: absolute; top: 24px; right: 24px; font-size: 24px; font-weight: 700; color: #f56c6c; }

.card-img-box {
  width: 180px; height: 180px; flex-shrink: 0; border-radius: 8px; border: 1px solid #f2f2f2;
  display: flex; align-items: center; justify-content: center; padding: 10px;
  background: #fff; /* 图片背景纯白 */
}
.card-img-box img { max-width: 100%; max-height: 100%; object-fit: contain; }

.card-content { flex: 1; display: flex; flex-direction: column; padding-right: 60px; }
.card-header { margin-bottom: 12px; }
.card-title { font-size: 20px; font-weight: 700; color: #303133; margin: 0; }
.card-desc { font-size: 14px; color: #606266; margin: 0 0 16px 0; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }

.card-meta-rows { display: flex; flex-direction: column; gap: 8px; font-size: 14px; flex: 1; }
.meta-row { display: flex; align-items: baseline; }
.meta-row .label { color: #909399; margin-right: 4px; min-width: 45px;}
.meta-row.warning .text { color: #f56c6c; }
.meta-row.success .text { color: #16a34a; }
.meta-row.info { margin-top: auto; font-size: 13px; color: #909399; gap: 10px; align-items: center;}

.brand-tag { background: #f4f4f5; padding: 2px 6px; border-radius: 4px; }
.type-tag.western { color: #409eff; background: #ecf5ff; padding: 2px 6px; border-radius: 4px; }
.type-tag.chinese { color: #67c23a; background: #f0f9eb; padding: 2px 6px; border-radius: 4px; }

.card-footer { margin-top: 12px; padding-top: 12px; border-top: 1px dashed #ebeef5; display: flex; justify-content: space-between; font-size: 13px; color: #909399; }
.danger-tip { color: #e6a23c; font-weight: bold; }

.pagination-wrap { margin-top: 30px; display: flex; justify-content: center; padding-bottom: 40px;}
.skeleton-wrap { display: flex; flex-direction: column; gap: 20px; }
/* 骨架屏也要是白色 */
.skeleton-card { height: 200px; background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.02); }
</style>