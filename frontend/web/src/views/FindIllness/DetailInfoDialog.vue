<template>
  <el-dialog
    v-model="showDialog"
    width="60%"
    class="detail-dialog"
    :show-close="false"
    append-to-body
  >
    <template #header>
      <div class="custom-header">
        <div class="header-main">
          <span class="illness-title">{{ detailForm.illnessName }}</span>
          <span class="create-time">{{ formatTime(detailForm.createTime) }}</span>
        </div>
        <el-button circle size="small" @click="closeDialog" class="close-icon-btn">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
    </template>

    <div class="detail-content">
      <div class="section-block">
        <h5 class="subtitle">诱发因素</h5>
        <div v-html="detailForm.includeReason" class="detail-body"></div>
      </div>

      <div class="section-block">
        <h5 class="subtitle">疾病症状</h5>
        <div v-html="detailForm.illnessSymptom" class="detail-body"></div>
      </div>

      <div class="section-block">
        <h5 class="subtitle">特殊症状</h5>
        <div v-html="detailForm.specialSymptom" class="detail-body"></div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue';
import { Close } from '@element-plus/icons-vue';

const props = defineProps({
  show: {
    type: Boolean,
    default: false
  },
  detailForm: {
    type: Object,
    default: () => ({})
  }
});

const emit = defineEmits(['update:show']);
const showDialog = ref(props.show);

watch(() => props.show, (newValue) => {
  showDialog.value = newValue;
});

watch(showDialog, (newValue) => {
  emit('update:show', newValue);
});

const closeDialog = () => {
  showDialog.value = false;
};

// 格式化时间
const formatTime = (timeStr) => {
  if(!timeStr) return '';
  return timeStr.split(' ')[0];
};
</script>

<style scoped>
/* 深度选择器覆盖 Dialog 样式 */
:deep(.el-dialog__header) {
  padding: 0;
  margin: 0;
}
:deep(.el-dialog__body) {
  padding: 0;
}

.custom-header {
  background-color: #FFF3E0;
  padding: 20px 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #FFE0B2;
}

.header-main {
  display: flex;
  flex-direction: column;
}

.illness-title {
  font-size: 24px;
  font-weight: 800;
  color: #3E2723;
}
.create-time {
  font-size: 13px;
  color: #8D6E63;
  margin-top: 5px;
}

.close-icon-btn {
  background: transparent;
  border: 1px solid #D7CCC8;
  color: #5D4037;
}
.close-icon-btn:hover {
  background: #FFCCBC;
  color: #BF360C;
  border-color: #FFAB91;
}

.detail-content {
  padding: 30px;
  max-height: 70vh;
  overflow-y: auto;
  background-color: #FAFAFA;
}

.section-block {
  margin-bottom: 25px;
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.02);
  border: 1px solid #F5F5F5;
}

.subtitle {
  font-size: 18px;
  font-weight: 700;
  color: #5D4037;
  margin: 0 0 15px 0;
  padding-bottom: 10px;
  border-bottom: 2px dashed #FFE0B2;
}

.detail-body {
  color: #4E342E;
  line-height: 1.8;
  font-size: 15px;
}

/* 适配 v-html 内部样式 */
:deep(.detail-body p) {
  margin-bottom: 10px;
}
</style>