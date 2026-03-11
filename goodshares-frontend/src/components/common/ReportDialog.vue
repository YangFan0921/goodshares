<template>
  <el-dialog
    :model-value="modelValue"
    title="举报内容"
    width="480px"
    @close="handleClose"
  >
    <div class="report-dialog-body">
      <p class="report-target">举报对象：{{ targetLabel || targetType }}</p>
      <el-input
        v-model="reason"
        type="textarea"
        :rows="5"
        maxlength="500"
        show-word-limit
        placeholder="请填写举报原因"
      />
    </div>

    <template #footer>
      <div class="report-dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="handleSubmit">提交举报</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { createReport } from '../../api/report'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  targetType: {
    type: String,
    default: ''
  },
  targetId: {
    type: [Number, String],
    default: null
  },
  targetLabel: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const reason = ref('')
const submitting = ref(false)

watch(
  () => props.modelValue,
  visible => {
    if (!visible) {
      reason.value = ''
    }
  }
)

function handleClose() {
  reason.value = ''
  emit('update:modelValue', false)
}

async function handleSubmit() {
  const trimmedReason = reason.value.trim()
  if (!trimmedReason) {
    ElMessage.warning('请输入举报原因')
    return
  }
  submitting.value = true
  try {
    await createReport({
      targetType: props.targetType,
      targetId: Number(props.targetId),
      reason: trimmedReason
    })
    ElMessage.success('举报已提交')
    emit('success')
    handleClose()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.report-dialog-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.report-target {
  margin: 0;
  color: var(--color-text-secondary, #666);
  font-size: 14px;
}

.report-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
