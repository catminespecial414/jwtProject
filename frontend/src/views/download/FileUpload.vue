<script setup>
/**
 * 文件上传页面
 * @description 拖拽上传/选择文件，进度显示
 */
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Upload,
  UploadFilled,
  Delete,
  Document,
  Download,
  Close,
  CircleCheck,
  CircleClose
} from '@element-plus/icons-vue';
import { useDownloadStore } from '@/store/download.js';

// ========== Store 相关 ==========
const downloadStore = useDownloadStore();

// ========== 上传相关 ==========
/** 拖拽上传是否激活 */
const dragOver = ref(false);

/** 文件输入引用 */
const fileInput = ref(null);

/** 支持的文件类型 */
const acceptTypes = '.torrent,.zip,.rar,.7z,.iso,.mp4,.mkv,.avi';

// ========== 生命周期钩子 ==========
onMounted(() => {
  downloadStore.clearUploadQueue();
});

// ========== 上传操作方法 ==========
/**
 * 处理文件选择
 * @param {Event} event - 文件输入事件
 */
const handleFileSelect = (event) => {
  const files = event.target.files;
  if (!files || files.length === 0) return;
  Array.from(files).forEach(file => {
    handleUploadFile(file);
  });
  // 重置input，允许重复选择同一文件
  event.target.value = '';
};

/**
 * 处理拖拽上传
 * @param {Event} event - 拖拽事件
 */
const handleDrop = (event) => {
  dragOver.value = false;
  const files = event.dataTransfer.files;
  if (!files || files.length === 0) return;
  Array.from(files).forEach(file => {
    handleUploadFile(file);
  });
};

/**
 * 处理拖拽悬停
 */
const handleDragOver = () => {
  dragOver.value = true;
};

/**
 * 处理拖拽离开
 */
const handleDragLeave = () => {
  dragOver.value = false;
};

/**
 * 上传单个文件
 * @param {File} file - 文件对象
 */
const handleUploadFile = (file) => {
  // 检查文件是否已在队列中
  if (downloadStore.uploadQueue.some(item => item.name === file.name)) {
    ElMessage.warning('文件已在上传队列中: ' + file.name);
    return;
  }
  
  // 检查文件大小（限制为2GB）
  const maxSize = 2 * 1024 * 1024 * 1024;
  if (file.size > maxSize) {
    ElMessage.error('文件大小超过2GB限制: ' + file.name);
    return;
  }

  downloadStore.addUpload(file).catch(() => {
    // 错误已在store中处理
  });
};

/**
 * 从队列中移除文件
 * @param {string} fileName - 文件名
 */
const handleRemoveFile = (fileName) => {
  downloadStore.removeFromUploadQueue(fileName);
};

/**
 * 清空上传队列
 */
const handleClearQueue = () => {
  if (downloadStore.uploadQueue.length === 0) return;
  ElMessageBox.confirm(
    '确定要清空上传队列吗？正在上传的任务将被取消。',
    '确认清空',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    downloadStore.clearUploadQueue();
  }).catch(() => {});
};

/**
 * 格式化文件大小
 * @param {number} bytes
 * @returns {string}
 */
const formatSize = (bytes) => {
  if (!bytes) return '0 B';
  const units = ['B', 'KB', 'MB', 'GB', 'TB'];
  let i = 0;
  let size = bytes;
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024;
    i++;
  }
  return size.toFixed(2) + ' ' + units[i];
};

/**
 * 获取状态图标
 * @param {string} status - 状态
 * @returns {string} 图标组件
 */
const getStatusIcon = (status) => {
  switch (status) {
    case 'completed':
      return CircleCheck;
    case 'failed':
      return CircleClose;
    default:
      return Document;
  }
};

/**
 * 获取状态类型
 * @param {string} status - 状态
 * @returns {string}
 */
const getStatusType = (status) => {
  switch (status) {
    case 'completed':
      return 'success';
    case 'failed':
      return 'danger';
    default:
      return 'primary';
  }
};
</script>

<template>
  <div class="file-upload">
    <!-- 拖拽上传区 -->
    <div
      class="file-upload__dropzone"
      :class="{ 'file-upload__dropzone--active': dragOver }"
      @drop.prevent="handleDrop"
      @dragover.prevent="handleDragOver"
      @dragleave.prevent="handleDragLeave"
      @click="fileInput?.click()"
    >
      <el-icon class="file-upload__dropzone-icon"><UploadFilled /></el-icon>
      <p class="file-upload__dropzone-text">
        将文件拖拽到此处，或 <em>点击选择文件</em>
      </p>
      <p class="file-upload__dropzone-hint">
        支持 .torrent, .zip, .rar, .7z, .iso, .mp4, .mkv, .avi 格式，单文件最大2GB
      </p>
      <input
        ref="fileInput"
        type="file"
        :accept="acceptTypes"
        multiple
        style="display: none"
        @change="handleFileSelect"
      />
    </div>

    <!-- 工具栏 -->
    <div v-if="downloadStore.uploadQueue.length > 0" class="file-upload__toolbar">
      <span class="file-upload__info">
        共 <strong>{{ downloadStore.uploadQueue.length }}</strong> 个文件
      </span>
      <div class="file-upload__actions">
        <el-button
          type="danger"
          size="small"
          :icon="Delete"
          @click="handleClearQueue"
        >
          清空队列
        </el-button>
      </div>
    </div>

    <!-- 文件列表 -->
    <div class="file-upload__list">
      <div v-if="downloadStore.uploadQueue.length === 0" class="file-upload__empty">
        <el-empty description="暂无上传文件" />
      </div>
      <div v-else class="file-upload__files">
        <div
          v-for="(file, index) in downloadStore.uploadQueue"
          :key="index"
          class="file-upload__file-card"
        >
          <div class="file-upload__file-header">
            <div class="file-upload__file-info">
              <el-icon
                class="file-upload__file-icon"
                :style="{ color: `var(--el-color-${getStatusType(file.status)})` }"
              >
                <Component :is="getStatusIcon(file.status)" />
              </el-icon>
              <div class="file-upload__file-detail">
                <span class="file-upload__file-name">{{ file.name }}</span>
                <span class="file-upload__file-size">{{ formatSize(file.size) }}</span>
              </div>
            </div>
            <el-button
              text
              type="danger"
              :icon="Close"
              size="small"
              @click="handleRemoveFile(file.name)"
              :disabled="file.status === 'pending' || file.status === 'completed'"
            />
          </div>
          <div class="file-upload__file-progress">
            <el-progress
              :percentage="file.progress"
              :status="file.status === 'completed' ? 'success' : file.status === 'failed' ? 'exception' : undefined"
              :stroke-width="8"
              :text-inside="true"
            />
          </div>
          <div class="file-upload__file-status">
            <el-tag
              :type="getStatusType(file.status)"
              size="small"
              effect="plain"
            >
              {{ file.status === 'pending' ? '等待中' : file.status === 'completed' ? '已完成' : file.status === 'failed' ? '上传失败' : '上传中' }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.file-upload {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 拖拽上传区
  &__dropzone {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 48px 20px;
    border: 2px dashed var(--el-border-color-lighter);
    border-radius: 12px;
    background: var(--el-bg-color);
    cursor: pointer;
    transition: all 0.3s ease;
    margin-bottom: 20px;

    &:hover {
      border-color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }

    &--active {
      border-color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
      border-style: solid;
    }
  }

  &__dropzone-icon {
    font-size: 48px;
    color: var(--el-color-primary);
    margin-bottom: 16px;
  }

  &__dropzone-text {
    font-size: 16px;
    color: var(--el-text-color-primary);
    margin: 0 0 8px;

    em {
      color: var(--el-color-primary);
      font-style: normal;
      font-weight: 600;
    }
  }

  &__dropzone-hint {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin: 0;
  }

  // 工具栏
  &__toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }

  &__info {
    font-size: 14px;
    color: var(--el-text-color-secondary);

    strong {
      color: var(--el-color-primary);
    }
  }

  &__actions {
    display: flex;
    gap: 12px;
  }

  // 文件列表
  &__list {
    min-height: 200px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 200px;
  }

  &__files {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  &__file-card {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    padding: 16px;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 8px 0 rgba(0, 0, 0, 0.06);
    }
  }

  &__file-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }

  &__file-info {
    display: flex;
    align-items: center;
    gap: 12px;
    flex: 1;
    min-width: 0;
  }

  &__file-icon {
    font-size: 20px;
    flex-shrink: 0;
  }

  &__file-detail {
    display: flex;
    flex-direction: column;
    min-width: 0;
  }

  &__file-name {
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__file-size {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 2px;
  }

  &__file-progress {
    margin-bottom: 8px;
  }

  &__file-status {
    display: flex;
    justify-content: flex-end;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .file-upload {
    padding: 12px;

    &__dropzone {
      padding: 32px 16px;
    }

    &__dropzone-icon {
      font-size: 36px;
    }

    &__dropzone-text {
      font-size: 14px;
      text-align: center;
    }

    &__toolbar {
      flex-direction: column;
      gap: 12px;
      align-items: stretch;
    }

    &__info {
      text-align: center;
    }

    &__actions {
      justify-content: center;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .file-upload {
    &__dropzone {
      &:hover,
      &--active {
        background: var(--el-color-primary-light-9);
      }
    }

    &__file-card:hover {
      box-shadow: 0 2px 8px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
