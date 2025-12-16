<template>
  <div class="find-illness-root">
    <div class="nav2-wrapper">
      <nav2 />
    </div>

    <div class="container">
      <aside class="sidebar-card">
        <div class="sidebar-header">
          <span>全部病症</span>
        </div>
        <ul class="type-list">
          <li :class="{ active: selectedKindId === null }" @click="filterByKind(null)">
            全部
          </li>
          <li
            v-for="kind in illnessKindData"
            :key="kind.id"
            :class="{ active: selectedKindId === kind.id }"
            @click="filterByKind(kind.id)"
          >
            {{ kind.name }}
          </li>
        </ul>
      </aside>

      <main class="content-area">
        <div class="top-controls">
          <div class="search-box">
            <el-input
              v-model="searchQuery"
              placeholder="搜索疾病名称 / 症状 / 药物..."
              clearable
              @input="handleSearchInput"
              @clear="handleClear"
              class="custom-search-input"
            >
              <template #prefix>
                <el-icon class="search-icon"><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <div class="stats" v-if="totalCount !== null">共 {{ totalCount }} 条结果</div>
        </div>

        <div class="card-list">
          <transition-group name="list" tag="div">
            <div
              v-for="(item, index) in displayedItems"
              :key="item.id"
              class="illness-card"
              @click="gotoDetail(item)"
            >
              <div class="card-img-box">
                <img
                  class="illness-img"
                  :src="getStableImage(item.id)"
                  :alt="item.illnessName"
                  loading="lazy"
                />
              </div>

              <div class="card-info">
                <div class="info-header">
                  <h3 class="illness-name">
                    {{ item.illnessName }}
                    <span class="eng-name" v-if="item.engName">({{ item.engName }})</span>
                  </h3>
                  <div class="view-count">
                    <el-icon><View /></el-icon> {{ item.pageviews || 0 }}
                  </div>
                </div>

                <div class="info-meta">
                  <span class="meta-tag">分类: {{ item.kindName || getCategoryNameById(item.kindId) }}</span>
                  <span class="meta-date">{{ formatDate(item.createTime) }}</span>
                </div>

                <div class="info-body">
                  <div class="desc-row">
                    <span class="label">症状：</span>
                    <span class="value text-content" v-html="shortHtml(item.illnessSymptom, 60)"></span>
                  </div>

                  <div class="desc-row" v-if="getMedicinesByIllnessId(item.id).length">
                    <span class="label">主理药物：</span>
                    <div class="medicine-tags">
                      <span
                        v-for="(m, idx) in getMedicinesByIllnessId(item.id)"
                        :key="m.id"
                        class="medicine-item"
                        @click.stop="handleViewCombinedInfo(item.id, m.id)"
                      >
                        {{ m.name }}
                      </span>
                    </div>
                  </div>
                </div>

                <div class="card-footer">
                  <button class="custom-btn" @click.stop="gotoDetail(item)">查看详情</button>
                </div>
              </div>
            </div>
          </transition-group>
        </div>

        <div class="pagination-container">
          <el-pagination
            v-if="filteredItems.length > 0"
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="filteredItems.length"
            :page-sizes="[10, 20, 30]"
            layout="prev, pager, next"
            background
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>

        <CombinedInfoDialog
          :show="showCombinedDialog"
          :combinedForm="combinedForm"
          @update:show="showCombinedDialog = $event"
        />
        <DetailInfoDialog
          :show="showDetailDialog"
          :detailForm="detailForm"
          @update:show="showDetailDialog = $event"
        />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue';
import { useRouter } from 'vue-router';
import nav2 from '@/components/nav2.vue';
import CombinedInfoDialog from './CombinedInfoDialog.vue';
import DetailInfoDialog from './DetailInfoDialog.vue';
import DOMPurify from 'dompurify';
import { ElMessage } from 'element-plus';
import { Search, View } from '@element-plus/icons-vue';

// API 导入
import {
  illnessPage,
  illnessKindPage,
  pageviewPage,
  illnessMedicinePage,
  medicinePage,
  getillnessInfo,
  pageviewAdd
} from '@/api/admin/FindIllness';

const router = useRouter();

// 数据源
const illnesses = ref([]);
const illnessKindData = ref([]);
const pageviewPageData = ref([]);
const illnessMedicinePageData = ref([]);
const medicinePageData = ref([]);

// 交互状态
const searchQuery = ref('');
let searchTimer = null;
const selectedKindId = ref(null);
const pageSize = ref(10);
const currentPage = ref(1);
const showCombinedDialog = ref(false);
const combinedForm = ref({});
const showDetailDialog = ref(false);
const detailForm = ref({});
const totalCount = ref(null);

// ---------- 初始化 API 数据 ----------
async function loadAllData() {
  try {
    const [kRes, pRes, iRes, imRes, mRes] = await Promise.all([
      illnessKindPage({ pageNum: 1, pageSize: 200 }),
      pageviewPage({ pageNum: 1, pageSize: 1000 }),
      illnessPage({ pageNum: 1, pageSize: 1000 }),
      illnessMedicinePage({ pageNum: 1, pageSize: 1000 }),
      medicinePage({ pageNum: 1, pageSize: 1000 })
    ]);

    if (kRes?.code === 200) illnessKindData.value = kRes.data.data || [];
    if (pRes?.code === 200) pageviewPageData.value = pRes.data.data || [];
    if (iRes?.code === 200) {
      illnesses.value = (iRes.data.data || []).map(it => ({
        ...it,
        illnessSymptom: DOMPurify.sanitize(it.illnessSymptom || ''),
        includeReason: DOMPurify.sanitize(it.includeReason || ''),
        specialSymptom: DOMPurify.sanitize(it.specialSymptom || '')
      }));
    }
    if (imRes?.code === 200) illnessMedicinePageData.value = imRes.data.data || [];
    if (mRes?.code === 200) medicinePageData.value = mRes.data.data || [];

    mergeAuxFields();
    totalCount.value = illnesses.value.length;
  } catch (err) {
    console.error(err);
    ElMessage.error('初始化数据失败，请稍后重试');
  }
}

onMounted(() => {
  loadAllData();
});

function mergeAuxFields() {
  const kindMap = new Map((illnessKindData.value || []).map(k => [k.id, k]));
  const viewMap = new Map();
  (pageviewPageData.value || []).forEach(v => {
    viewMap.set(v.illnessId, (viewMap.get(v.illnessId) || 0) + (v.pageviews || 0));
  });

  illnesses.value = illnesses.value.map(it => {
    const kind = kindMap.get(it.kindId) || {};
    return {
      ...it,
      kindName: kind.name || '',
      pageviews: viewMap.get(it.id) || it.pageviews || 0
    };
  });
}

// ---------- 搜索 / 过滤 / 分页 ----------
const filteredItems = computed(() => {
  const q = searchQuery.value.trim().toLowerCase();
  let list = illnesses.value;

  if (selectedKindId.value) {
    list = list.filter(i => i.kindId === selectedKindId.value);
  }

  if (q) {
    list = list.filter(i => {
      const name = (i.illnessName || '').toLowerCase();
      const symptom = (stripText(i.illnessSymptom) || '').toLowerCase();
      const kindName = (i.kindName || getCategoryNameById(i.kindId) || '').toLowerCase();
      const meds = getMedicinesByIllnessId(i.id).map(m => (m.name || '').toLowerCase()).join(' ');
      return name.includes(q) || symptom.includes(q) || kindName.includes(q) || meds.includes(q);
    });
  }
  return list;
});

const displayedItems = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredItems.value.slice(start, end);
});

function handlePageChange(page) {
  currentPage.value = page;
  window.scrollTo({ top: 0, behavior: 'smooth' });
}
function handleSizeChange(size) {
  pageSize.value = size;
  currentPage.value = 1;
}

function filterByKind(kindId) {
  selectedKindId.value = kindId;
  currentPage.value = 1;
}

function handleSearchInput() {
  if (searchTimer) clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    currentPage.value = 1;
  }, 300);
}
function handleClear() {
  searchQuery.value = '';
  currentPage.value = 1;
}

// ---------- 辅助函数 ----------
function stripText(html) {
  if (!html) return '';
  const doc = new DOMParser().parseFromString(html, 'text/html');
  return doc.body.textContent || '';
}
function shortHtml(html, maxLength = 80) {
  const text = stripText(html);
  if (!text) return '';
  return text.length > maxLength ? text.slice(0, maxLength) + '...' : text;
}
function formatDate(dt) {
  if (!dt) return '';
  return dt.split(' ')[0].replace(/-/g, '/');
}

function getCategoryNameById(kindId) {
  const k = illnessKindData.value.find(x => x.id === kindId);
  return k ? k.name : '未知种类';
}

function getMedicinesByIllnessId(illnessId) {
  if (!illnessMedicinePageData.value || !medicinePageData.value) return [];
  const rels = illnessMedicinePageData.value.filter(r => r.illnessId === illnessId);
  return rels.map(r => {
    const m = medicinePageData.value.find(x => x.id === r.medicineId) || {};
    return { id: r.medicineId, name: m.medicineName || m.name || '未知药物' };
  });
}

async function gotoDetail(item) {
  try {
    await pageviewAdd({
      illnessId: item.id,
      pageviews: (item.pageviews || 0) + 1
    });
  } catch (e) {
    console.warn('pageview update failed', e);
  } finally {
    // 默认打开详情弹窗
    handleViewIllnessInfo(item.id);
  }
}

async function handleViewIllnessInfo(illnessId) {
  const item = illnesses.value.find(i => i.id === illnessId);
  if (item) {
     detailForm.value = { ...item };
     showDetailDialog.value = true;
  }
}

function handleViewCombinedInfo(illnessId, medicineId) {
  const illness = illnesses.value.find(i => i.id === illnessId);
  const medicine = medicinePageData.value.find(m => m.id === medicineId);
  if (illness && medicine) {
    combinedForm.value = { ...medicine, illnessName: illness.illnessName, illnessSymptom: illness.illnessSymptom };
    showCombinedDialog.value = true;
  }
}

// ---------- 图片资源 (猫咪) ----------
const catImages = [
  'https://cdn-icons-png.flaticon.com/512/3069/3069172.png',
  'https://cdn-icons-png.flaticon.com/512/3069/3069188.png',
  'https://cdn-icons-png.flaticon.com/512/3069/3069224.png',
  'https://cdn-icons-png.flaticon.com/512/3069/3069205.png',
  'https://cdn-icons-png.flaticon.com/512/3069/3069201.png'
];

function getStableImage(id) {
  const s = String(id || '');
  let hash = 0;
  for (let i = 0; i < s.length; i++) hash += s.charCodeAt(i);
  return catImages[hash % catImages.length];
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700&display=swap');

/* 全局容器：暖米色背景 */
.find-illness-root {
  background: #FFF8F0;
  min-height: 100vh;
  font-family: 'Nunito', sans-serif;
  /* 核心修复：增加顶部 padding，防止被 fixed 导航栏遮挡 */
  padding-top: 80px;
}

.nav2-wrapper {
  background: #fff;
  box-shadow: 0 2px 10px rgba(0,0,0,0.03);
  position: relative;
  z-index: 90;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
  display: flex;
  gap: 25px;
  align-items: flex-start;
}

/* 侧边栏 */
.sidebar-card {
  width: 240px;
  background: #fff;
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 5px 15px rgba(141, 110, 99, 0.05);
  flex-shrink: 0;
  position: sticky;
  top: 90px; /* 侧边栏吸顶位置 */
}
.sidebar-header {
  padding: 10px 10px 20px 10px;
  font-size: 18px;
  font-weight: 800;
  color: #3E2723;
  text-align: center;
  border-bottom: 1px dashed #eee;
  margin-bottom: 15px;
}
.type-list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.type-list li {
  padding: 12px 15px;
  margin-bottom: 8px;
  border-radius: 50px;
  color: #795548;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  font-size: 15px;
  text-align: center;
}
.type-list li:hover {
  background-color: #FFF3E0;
  color: #D84315;
}
.type-list li.active {
  background-color: #FFCCBC;
  color: #BF360C;
  box-shadow: 0 4px 10px rgba(255, 112, 67, 0.2);
}

/* 内容区 */
.content-area {
  flex: 1;
}

/* 顶部搜索 */
.top-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  background: #fff;
  padding: 15px 20px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(141, 110, 99, 0.05);
  /* 确保搜索栏在图层上方 */
  position: relative;
  z-index: 2;
}
.search-box {
  flex: 1;
  max-width: 500px;
}
:deep(.custom-search-input .el-input__wrapper) {
  border-radius: 20px;
  background-color: #FAFAFA;
  box-shadow: none;
  border: 1px solid #EEE;
}
:deep(.custom-search-input .el-input__wrapper.is-focus) {
  border-color: #FFAB91;
  background-color: #fff;
  box-shadow: 0 0 0 1px #FFAB91 inset;
}
.stats {
  color: #A1887F;
  font-size: 14px;
}

/* 列表样式 */
.card-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.illness-card {
  display: flex;
  background: #fff;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 5px 15px rgba(141, 110, 99, 0.06);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid transparent;
}
.illness-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(141, 110, 99, 0.12);
  border-color: #FFE0B2;
}

/* 图片 */
.card-img-box {
  width: 150px;
  height: 150px;
  border-radius: 16px;
  overflow: hidden;
  background: #FFF8E1;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 25px;
  flex-shrink: 0;
}
.illness-img {
  width: 80%;
  height: 80%;
  object-fit: contain;
  transition: transform 0.5s ease;
}
.illness-card:hover .illness-img {
  transform: scale(1.1) rotate(5deg);
}

/* 信息区 */
.card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.info-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}
.illness-name {
  font-size: 20px;
  color: #3E2723;
  margin: 0;
  font-weight: 700;
}
.eng-name {
  font-size: 16px;
  color: #8D6E63;
  margin-left: 8px;
  font-weight: 500;
}
.view-count {
  font-size: 12px;
  color: #BCAAA4;
  display: flex;
  align-items: center;
  gap: 4px;
}
.info-meta {
  font-size: 13px;
  color: #BCAAA4;
  margin-bottom: 12px;
  display: flex;
  gap: 15px;
}
.info-body {
  flex: 1;
}
.desc-row {
  margin-bottom: 8px;
  font-size: 14px;
  line-height: 1.6;
  display: flex;
  align-items: flex-start;
}
.label {
  color: #8D6E63;
  font-weight: 600;
  min-width: 70px;
  flex-shrink: 0;
}
.text-content {
  color: #5D4037;
}

/* 药物标签 */
.medicine-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.medicine-item {
  background: #F0F9EB;
  color: #67C23A;
  padding: 2px 10px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}
.medicine-item:hover {
  background: #E1F3D8;
  text-decoration: underline;
}

/* 按钮 */
.card-footer {
  margin-top: 10px;
  display: flex;
  justify-content: flex-start;
}
.custom-btn {
  background-color: #FFF3E0;
  color: #D84315;
  border: 1px solid #FFE0B2;
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}
.custom-btn:hover {
  background-color: #FFCCBC;
  color: #BF360C;
  border-color: #FFAB91;
}

/* 分页 */
.pagination-container {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}
:deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
  background-color: #FFCCBC !important;
  color: #BF360C;
}
:deep(.el-pagination.is-background .el-pager li:hover) {
  color: #D84315;
}

/* 列表动画 */
.list-enter-active,
.list-leave-active {
  transition: all 0.5s ease;
}
.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>