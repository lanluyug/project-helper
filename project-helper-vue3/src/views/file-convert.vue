<template>
  <div class="file-convert">
    <div class="section-card">
      <div class="card-header">
        <div class="card-header-left">
          <el-icon class="header-icon"><Switch /></el-icon>
          <span class="card-title">文件转换</span>
        </div>
      </div>
      <div class="card-body">
        <!-- 类型选择 -->
        <div class="type-row">
          <div class="type-item">
            <span class="type-label">源文档类型</span>
            <el-select v-model="sourceType" placeholder="请选择源文档类型" style="width: 220px" @change="onSourceChange">
              <el-option v-for="item in supportList" :key="item.source" :label="item.label + '（' + item.extensions + '）'" :value="item.source" />
            </el-select>
          </div>
          <el-icon class="type-arrow"><Right /></el-icon>
          <div class="type-item">
            <span class="type-label">目标类型</span>
            <el-select v-model="targetType" placeholder="请选择目标类型" style="width: 160px">
              <el-option v-for="t in targetOptions" :key="t" :label="t.toUpperCase()" :value="t" />
            </el-select>
          </div>
          <button class="convert-btn" :disabled="converting" @click="convert">
            <el-icon class="convert-btn-icon"><CaretRight /></el-icon>
            <span>{{ converting ? '转换中...' : '开始转换' }}</span>
          </button>
        </div>

        <!-- 文件上传 -->
        <el-upload
          ref="uploadRef"
          class="upload-area"
          drag
          action="#"
          :limit="1"
          :auto-upload="false"
          :accept="acceptExtensions"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
          :on-exceed="handleExceed"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">
              {{ acceptExtensions ? '支持的后缀：' + acceptExtensions : '请先选择源文档类型' }}
            </div>
          </template>
        </el-upload>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="file-convert">
import { computed, onMounted, ref } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import type { UploadFile, UploadInstance, UploadFiles } from 'element-plus';
import { Switch, Right, CaretRight, UploadFilled } from '@element-plus/icons-vue';

interface ConvertSupport {
  source: string;
  label: string;
  extensions: string;
  targets: string[];
}

// 后缀 -> 源类型，用于上传文件后自动匹配
const EXT_SOURCE_MAP: Record<string, string> = {
  html: 'html', htm: 'html',
  doc: 'word', docx: 'word', xml: 'word',
  pdf: 'pdf',
  ppt: 'ppt', pptx: 'ppt',
  xls: 'excel', xlsx: 'excel',
  epub: 'epub',
  md: 'md',
};

const supportList = ref<ConvertSupport[]>([]);
const sourceType = ref('');
const targetType = ref('');
const file = ref<File | null>(null);
const converting = ref(false);
const uploadRef = ref<UploadInstance>();

const acceptExtensions = computed(() => {
  const item = supportList.value.find(s => s.source === sourceType.value);
  return item ? item.extensions : '';
});

const targetOptions = computed(() => {
  const item = supportList.value.find(s => s.source === sourceType.value);
  return item ? item.targets : [];
});

onMounted(() => {
  axios.get('/api/web/convertSupport')
    .then(response => {
      supportList.value = response.data.data;
      // 默认选中第一个源类型
      if (supportList.value.length > 0) {
        sourceType.value = supportList.value[0].source;
      }
    })
    .catch(error => {
      console.error(error);
      ElMessage.error('获取转换类型列表失败');
    });
});

const onSourceChange = () => {
  // 源类型变化后目标类型重置，且已选文件可能不再匹配
  targetType.value = '';
};

const handleFileChange = (uploadFile: UploadFile, _uploadFiles: UploadFiles) => {
  file.value = uploadFile.raw || null;
  // 根据文件后缀自动匹配源文档类型
  const name = uploadFile.name || '';
  const ext = name.includes('.') ? name.split('.').pop()!.toLowerCase() : '';
  const matched = EXT_SOURCE_MAP[ext];
  if (matched && matched !== sourceType.value) {
    sourceType.value = matched;
    targetType.value = '';
    ElMessage.success(`已根据文件后缀自动切换源类型为「${supportList.value.find(s => s.source === matched)?.label || matched}」`);
  }
};

const handleFileRemove = () => {
  file.value = null;
};

const handleExceed = () => {
  ElMessage.warning('一次只能转换一个文件，请先移除已选文件');
};

const convert = () => {
  if (!sourceType.value) {
    ElMessage.warning('请选择源文档类型！');
    return;
  }
  if (!targetType.value) {
    ElMessage.warning('请选择转换后的目标类型！');
    return;
  }
  if (!file.value) {
    ElMessage.warning('请先上传待转换的文件！');
    return;
  }

  const param = new FormData();
  param.append('file', file.value);
  param.append('sourceType', sourceType.value);
  param.append('targetType', targetType.value);

  converting.value = true;
  axios({
    method: 'POST',
    url: '/api/web/convert',
    data: param,
    responseType: 'arraybuffer',
    timeout: 300000,
  })
    .then(res => {
      const contentType: string = res.headers['content-type'] || '';
      // 转换失败时后端返回JSON错误信息
      if (contentType.includes('application/json')) {
        const text = new TextDecoder('utf-8').decode(new Uint8Array(res.data));
        let message = '转换失败';
        try {
          message = JSON.parse(text).message || message;
        } catch (e) {
          console.error(e);
        }
        ElMessage.error(message);
        return;
      }
      let fileName = 'converted';
      const disposition: string = res.headers['content-disposition'] || '';
      const match = disposition.match(/filename\*=UTF-8''([^;]+)/);
      if (match) {
        fileName = decodeURIComponent(match[1]);
      }
      const blob = new Blob([res.data], { type: contentType });
      const downloadElement = document.createElement('a');
      const href = window.URL.createObjectURL(blob);
      downloadElement.href = href;
      downloadElement.download = fileName;
      document.body.appendChild(downloadElement);
      downloadElement.click();
      document.body.removeChild(downloadElement);
      window.URL.revokeObjectURL(href);
      ElMessage.success('转换成功，已开始下载！');
    })
    .catch(error => {
      console.error(error);
      ElMessage.error('转换失败，请检查文件是否损坏');
    })
    .finally(() => {
      converting.value = false;
    });
};
</script>

<style scoped>
.file-convert {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.section-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 14px;
  box-shadow:
    0 1px 2px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 8px 28px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #eef1f5 100%);
  border-bottom: 1px solid #e8ecf1;
  flex-shrink: 0;
}

.card-header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-icon {
  font-size: 18px;
  color: #409eff;
}

.card-title {
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
  letter-spacing: 0.3px;
}

.card-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  overflow-y: auto;
}

/* ========== 类型选择 ========== */
.type-row {
  display: flex;
  align-items: flex-end;
  gap: 18px;
  flex-wrap: wrap;
}

.type-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.type-label {
  font-size: 13px;
  font-weight: 600;
  color: #4b5563;
}

.type-arrow {
  font-size: 18px;
  color: #9ca3af;
  margin-bottom: 8px;
}

.convert-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 24px;
  margin-left: auto;
  border: none;
  border-radius: 24px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #409eff 0%, #6366f1 100%);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.35);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  user-select: none;
  outline: none;
}

.convert-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(64, 158, 255, 0.45);
}

.convert-btn:active:not(:disabled) {
  transform: translateY(0) scale(0.96);
}

.convert-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.convert-btn-icon {
  font-size: 14px;
}

/* ========== 上传区域 ========== */
.upload-area {
  flex-shrink: 0;
}

.upload-area :deep(.el-upload-dragger) {
  border-radius: 12px;
}
</style>
