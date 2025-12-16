<template>
  <el-dialog
    v-model="showDialog"
    title="药品治疗详情"
    width="60%"
    class="custom-dialog"
  >
    <el-form :model="combinedForm" label-width="120px" class="warm-form">
      <div class="form-section-title">基本信息</div>
      <el-form-item label="疾病名称">
        <el-input v-model="combinedForm.illnessName" readonly class="warm-input"></el-input>
      </el-form-item>
      <el-form-item label="对应药品">
        <el-input v-model="combinedForm.medicineName" readonly class="warm-input"></el-input>
      </el-form-item>
      <el-form-item label="药品价格">
        <el-input-number
            v-model="combinedForm.medicinePrice"
            :precision="2"
            readonly
            :controls="false"
            class="warm-input"
        ></el-input-number>
      </el-form-item>

      <div class="form-section-title">详细说明</div>
      <el-form-item label="疾病症状">
        <el-input v-model="combinedForm.illnessSymptom" type="textarea" :rows="2" readonly class="warm-input"></el-input>
      </el-form-item>
      <el-form-item label="药品功效">
        <el-input v-model="combinedForm.medicineEffect" type="textarea" :rows="2" readonly class="warm-input"></el-input>
      </el-form-item>
      <el-form-item label="用法用量">
        <el-input v-model="combinedForm.usAge" type="textarea" :rows="2" readonly class="warm-input"></el-input>
      </el-form-item>
      <el-form-item label="禁忌">
        <el-input v-model="combinedForm.taboo" type="textarea" :rows="2" readonly class="warm-input"></el-input>
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button class="close-btn" @click="closeDialog">关 闭</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue';

const props = defineProps({
  show: {
    type: Boolean,
    default: false
  },
  combinedForm: {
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
</script>

<style scoped>
.form-section-title {
  color: #8D6E63;
  font-weight: 700;
  font-size: 16px;
  margin: 15px 0 10px 0;
  border-left: 4px solid #FFAB91;
  padding-left: 10px;
}

:deep(.el-dialog__header) {
  background-color: #FFF3E0;
  border-bottom: 1px solid #FFE0B2;
  margin-right: 0;
  border-radius: 8px 8px 0 0;
}
:deep(.el-dialog__title) {
  color: #3E2723;
  font-weight: bold;
}
:deep(.el-dialog) {
  border-radius: 12px;
  overflow: hidden;
}

.close-btn {
  background-color: #8D6E63;
  color: white;
  border: none;
}
.close-btn:hover {
  background-color: #6D4C41;
}

:deep(.el-input__wrapper), :deep(.el-textarea__inner) {
  background-color: #FAFAFA;
  box-shadow: 0 0 0 1px #E0E0E0 inset;
}
</style>