<script setup>
/**
 * 局域网传输页面
 * @description 发现局域网设备，发送/接收文件
 */
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Monitor,
  Upload,
  Download,
  Refresh,
  Delete,
  CircleCheck,
  CircleClose,
  Close
} from '@element-plus/icons-vue';
import { useDownloadStore } from '@/store/download.js';

// ========== Store 相关 ==========
const downloadStore = useDownloadStore();

// ========== 设备相关 ==========
/** 是否正在扫描 */
const scanning = ref(false);

/** 选中的设备 */
const selectedDevice = ref(null);

/** 发送文件对话框可见 */
const sendDialogVisible = ref(false);

/** 要发送的文件 */
const sendFile = ref(null);

/** 文件输入引用 */
const fileInput = ref(null);

// ========== 生命周期钩子 ==========
onMounted(() => {
  scanDevices();
});

// ========== 设备操作方法 ==========
/**
 * 扫描局域网设备
 */
const scanDevices = () => {
  scanning.value = true;
  downloadStore.scanLocalDevices().finally(() => {
    scanning.value = false;
  });
};

/**
 * 选择设备
 * @param {Object} device - 设备对象
 */
const selectDevice = (device) => {
  selectedDevice.value = device;
};

/**
 * 打开发送文件对话框
 * @param {Object} device - 目标设备
 */
const openSendDialog = (device) => {
  selectedDevice.value = device;
  sendFile.value = null;
  sendDialogVisible.value = true;
};

/**
 * 选择要发送的文件
 * @param {Event} event - 文件输入事件
 */
const handleFileSelect = (event) => {
  const files = event.target.files;
  if (files && files.length > 0) {
    sendFile.value = files[0];
  }
  event.target.value = '';
};

/**
 * 发送文件到设备
 */
const handleSendFile = () => {
  if (!selectedDevice.value) {
    ElMessage.warning('请先选择目标设备');
    return;
  }
  if (!sendFile.value) {
    ElMessage.warning('请选择要发送的文件');
    return;
  }

  sendDialogVisible.value = false;
  downloadStore.sendToDevice(selectedDevice.value, sendFile.value).catch(() => {
    // 错误已在store中处理
  });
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
 * 获取传输状态图标
 * @param {string} status
 * @returns {string}
 */
const getTransferStatusIcon = (status) => {
  switch (status) {
    case 'completed':
      return CircleCheck;
    case 'failed':
      return CircleClose;
    default:
      return Upload;
  }
};

/**
 * 获取传输状态类型
 * @param {string} status
 * @returns {string}
 */
const getTransferStatusType = (status) => {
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
  <div class="local-send">
    <!-- 顶部操作栏 -->
    <div class="local-send__toolbar">
      <div class="local-send__info">
        <span class="local-send__info-text">
          已发现 <strong>{{ downloadStore.localDevices.length }}</strong> 台设备
        </span>
      </div>
      <div class="local-send__actions">
        <el-button
          type="primary"
          :icon="Refresh"
          :loading="scanning"
          @click="scanDevices"
        >
          扫描设备
        </el-button>
      </div>
    </div>

    <!-- 设备列表 -->
    <div class="local-send__devices" v-loading="scanning">
      <div v-if="downloadStore.localDevices.length === 0 && !scanning" class="local-send__empty">
        <el-empty description="未发现局域网设备" />
      </div>
      <div v-else class="local-send__device-grid">
        <div
          v-for="device in downloadStore.localDevices"
          :key="device.id"
          class="local-send__device-card"
          :class="{ 'local-send__device-card--selected': selectedDevice?.id === device.id }"
          @click="selectDevice(device)"
        >
          <div class="local-send__device-icon">
            <el-icon><Monitor /></el-icon>
          </div>
          <div class="local-send__device-name">{{ device.name }}</div>
          <div class="local-send__device-ip">{{ device.ip }}</div>
          <div class="local-send__device-status">
            <el-tag size="small" type="success" effect="plain">在线</el-tag>
          </div>
          <div class="local-send__device-actions">
            <el-button
              type="primary"
              size="small"
              :icon="Upload"
              @click.stop="openSendDialog(device)"
            >
              发送文件
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 传输任务列表 -->
    <div class="local-send__transfers">
      <div class="local-send__section-title">
        <span>传输任务</span>
        <el-button
          v-if="downloadStore.localTransfers.length > 0"
          text
          type="danger"
          size="small"
          :icon="Delete"
          @click="downloadStore.clearTransfers()"
        >
          清除记录
        </el-button>
      </div>

      <div v-if="downloadStore.localTransfers.length === 0" class="local-send__empty">
        <el-empty description="暂无传输任务" />
      </div>
      <div v-else class="local-send__transfer-list">
        <div
          v-for="(transfer, index) in downloadStore.localTransfers"
          :key="index"
          class="local-send__transfer-card"
        >
          <div class="local-send__transfer-header">
            <div class="local-send__transfer-info">
              <el-icon
                class="local-send__transfer-icon"
                :style="{ color: `var(--el-color-${getTransferStatusType(transfer.status)})` }"
              >
                <Component :is="getTransferStatusIcon(transfer.status)" />
              </el-icon>
              <div class="local-send__transfer-detail">
                <span class="local-send__transfer-name">{{ transfer.fileName }}</span>
                <span class="local-send__transfer-device">
                  {{ transfer.type === 'send' ? '发送至' : '接收自' }} {{ transfer.deviceName }}
                </span>
              </div>
            </div>
            <el-tag
              :type="getTransferStatusType(transfer.status)"
              size="small"
              effect="plain"
            >
              {{ transfer.status === 'sending' ? '传输中' : transfer.status === 'completed' ? '已完成' : '传输失败' }}
            </el-tag>
          </div>
          <div v-if="transfer.status === 'sending'" class="local-send__transfer-progress">
            <el-progress
              :percentage="transfer.progress"
              :stroke-width="6"
              :text-inside="true"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 发送文件对话框 -->
    <el-dialog
      v-model="sendDialogVisible"
      title="发送文件"
      width="450px"
    >
      <div class="local-send__dialog-content">
        <div class="local-send__dialog-info">
          <span class="local-send__dialog-label">目标设备：</span>
          <span class="local-send__dialog-value">{{ selectedDevice?.name }} ({{ selectedDevice?.ip }})</span>
        </div>
        <div class="local-send__file-select" @click="fileInput?.click()">
          <el-icon class="local-send__file-select-icon"><Upload /></el-icon>
          <span v-if="!sendFile" class="local-send__file-select-text">点击选择文件</span>
          <span v-else class="local-send__file-selected">{{ sendFile.name }} ({{ formatSize(sendFile.size) }})</span>
          <input
            ref="fileInput"
            type="file"
            style="display: none"
            @change="handleFileSelect"
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="sendDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          @click="handleSendFile"
          :disabled="!sendFile"
        >
          发送
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.local-send {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 顶部操作栏
  &__toolbar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
    flex-wrap: wrap;
    align-items: center;
  }

  &__info {
    flex: 1;
  }

  &__info-text {
    font-size: 14px;
    color: var(--el-text-color-secondary);

    strong {
      color: var(--el-color-primary);
    }
  }

  &__actions {
    display: flex;
    gap: 12px;
    margin-left: auto;
  }

  // 设备列表
  &__devices {
    min-height: 200px;
    margin-bottom: 24px;
  }

  &__device-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 16px;
  }

  &__device-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 20px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
    }

    &--selected {
      border-color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }
  }

  &__device-icon {
    font-size: 36px;
    color: var(--el-color-primary);
  }

  &__device-name {
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__device-ip {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  &__device-status {
    margin-top: 4px;
  }

  &__device-actions {
    margin-top: 8px;
  }

  // 传输任务
  &__transfers {
    min-height: 200px;
  }

  &__section-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  &__transfer-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  &__transfer-card {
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

  &__transfer-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__transfer-info {
    display: flex;
    align-items: center;
    gap: 12px;
    flex: 1;
    min-width: 0;
  }

  &__transfer-icon {
    font-size: 20px;
    flex-shrink: 0;
  }

  &__transfer-detail {
    display: flex;
    flex-direction: column;
    min-width: 0;
  }

  &__transfer-name {
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__transfer-device {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 2px;
  }

  &__transfer-progress {
    margin-top: 12px;
  }

  // 空状态
  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 200px;
  }

  // 对话框
  &__dialog-content {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  &__dialog-info {
    font-size: 14px;
  }

  &__dialog-label {
    color: var(--el-text-color-secondary);
  }

  &__dialog-value {
    color: var(--el-text-color-primary);
    font-weight: 500;
  }

  &__file-select {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
    padding: 32px;
    border: 2px dashed var(--el-border-color-lighter);
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }
  }

  &__file-select-icon {
    font-size: 36px;
    color: var(--el-color-primary);
  }

  &__file-select-text {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  &__file-selected {
    font-size: 14px;
    color: var(--el-color-primary);
    font-weight: 500;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .local-send {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__info {
      text-align: center;
    }

    &__actions {
      margin-left: 0;
      flex-direction: column;
    }

    &__device-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .local-send {
    &__device-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__transfer-card:hover {
      box-shadow: 0 2px 8px 0 rgba(0, 0, 0, 0.3);
    }

    &__file-select:hover {
      background: var(--el-color-primary-light-9);
    }
  }
}
</style>
