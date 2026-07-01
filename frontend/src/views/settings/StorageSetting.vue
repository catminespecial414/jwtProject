<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Folder,
  Delete,
  Upload,
  Refresh,
  Warning,
  CircleCheck
} from '@element-plus/icons-vue';
import { useSettingsStore } from '@/store/settings.js';

// ========== Settings Store 相关 ==========
const settingsStore = useSettingsStore();

// ========== 存储统计相关 ==========
/**
 * 已用空间百分比
 */
const usedPercent = computed(() => {
  const total = settingsStore.storageSettings.totalSpace;
  if (!total) return 0;
  return Math.round((settingsStore.storageSettings.usedSpace / total) * 100);
});

/**
 * 格式化字节数
 * @param {number} bytes - 字节数
 * @returns {string} 格式化后的大小
 */
const formatBytes = (bytes) => {
  if (!bytes) return '0 B';
  const units = ['B', 'KB', 'MB', 'GB', 'TB'];
  let i = 0;
  let size = bytes;
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024;
    i++;
  }
  return size.toFixed(i > 0 ? 2 : 0) + ' ' + units[i];
};

// ========== 表单相关 ==========
const formRef = ref(null);
const formLoading = ref(false);
const backupForm = reactive({
  backupPath: '',
  autoBackup: false,
  backupInterval: 'daily',
  maxVersions: 5
});

const backupIntervalOptions = [
  { label: '每小时', value: 'hourly' },
  { label: '每天', value: 'daily' },
  { label: '每周', value: 'weekly' },
  { label: '每月', value: 'monthly' }
];

// 初始化备份表单
const initBackupForm = () => {
  const s = settingsStore.storageSettings;
  backupForm.backupPath = s.backupPath || '';
  backupForm.autoBackup = s.autoBackup || false;
  backupForm.backupInterval = s.backupInterval || 'daily';
  backupForm.maxVersions = s.maxVersions || 5;
};

onMounted(() => {
  settingsStore.fetchStorageSettings();
});

// ========== 操作方法 ==========
const handleSave = () => {
  // 将备份表单数据合并到 store
  Object.assign(settingsStore.storageSettings, backupForm);
  settingsStore.saveStorageSettings().then(() => {
    formLoading.value = false;
  }).catch(() => {
    formLoading.value = false;
  });
};

const handleClearCache = () => {
  ElMessageBox.confirm(
    '确定要清理所有缓存吗？清理后可能需要重新加载部分数据。',
    '确认清理缓存',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    settingsStore.clearCache();
  }).catch(() => {});
};

const handleBackup = () => {
  settingsStore.backupData();
};
</script>

<template>
  <div class="storage-setting">
    <!-- 页面头部 -->
    <div class="storage-setting__header">
      <h2 class="storage-setting__title">存储设置</h2>
      <p class="storage-setting__desc">管理系统存储空间和备份配置</p>
    </div>

    <div class="storage-setting__content" v-loading="settingsStore.loading">
      <!-- 存储统计卡片 -->
      <div class="storage-setting__stats">
        <div class="storage-setting__stat-card">
          <div class="storage-setting__stat-icon">
            <el-icon><Folder /></el-icon>
          </div>
          <div class="storage-setting__stat-info">
            <div class="storage-setting__stat-value">
              {{ formatBytes(settingsStore.storageSettings.usedSpace) }}
            </div>
            <div class="storage-setting__stat-label">已用空间</div>
          </div>
        </div>

        <div class="storage-setting__stat-card">
          <div class="storage-setting__stat-icon storage-setting__stat-icon--total">
            <el-icon><Folder /></el-icon>
          </div>
          <div class="storage-setting__stat-info">
            <div class="storage-setting__stat-value">
              {{ formatBytes(settingsStore.storageSettings.totalSpace) }}
            </div>
            <div class="storage-setting__stat-label">总空间</div>
          </div>
        </div>

        <div class="storage-setting__stat-card">
          <div class="storage-setting__stat-icon storage-setting__stat-icon--cache">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="storage-setting__stat-info">
            <div class="storage-setting__stat-value">
              {{ formatBytes(settingsStore.storageSettings.cacheSize) }}
            </div>
            <div class="storage-setting__stat-label">缓存大小</div>
          </div>
        </div>
      </div>

      <!-- 空间使用进度条 -->
      <div class="storage-setting__card">
        <div class="storage-setting__card-header">
          <el-icon><Folder /></el-icon>
          <span>空间使用情况</span>
        </div>
        <div class="storage-setting__progress-section">
          <div class="storage-setting__progress-header">
            <span>存储空间使用率</span>
            <span :class="{
              'storage-setting__progress-danger': usedPercent > 90,
              'storage-setting__progress-warning': usedPercent > 70 && usedPercent <= 90
            }">
              {{ usedPercent }}%
            </span>
          </div>
          <el-progress
            :percentage="usedPercent"
            :color="usedPercent > 90 ? 'var(--el-color-danger)' : usedPercent > 70 ? 'var(--el-color-warning)' : 'var(--el-color-primary)'"
            :stroke-width="12"
            :format="() => usedPercent + '%'"
          />
          <div class="storage-setting__progress-footer">
            <span>已用: {{ formatBytes(settingsStore.storageSettings.usedSpace) }}</span>
            <span>总计: {{ formatBytes(settingsStore.storageSettings.totalSpace) }}</span>
          </div>
        </div>
      </div>

      <!-- 缓存管理 -->
      <div class="storage-setting__card">
        <div class="storage-setting__card-header">
          <el-icon><Delete /></el-icon>
          <span>缓存管理</span>
        </div>
        <div class="storage-setting__cache-info">
          <div class="storage-setting__cache-detail">
            <span>当前缓存大小</span>
            <strong>{{ formatBytes(settingsStore.storageSettings.cacheSize) }}</strong>
          </div>
          <el-button
            type="danger"
            plain
            :icon="Delete"
            @click="handleClearCache"
          >
            清理缓存
          </el-button>
        </div>
      </div>

      <!-- 备份设置 -->
      <div class="storage-setting__card">
        <div class="storage-setting__card-header">
          <el-icon><Upload /></el-icon>
          <span>备份设置</span>
        </div>
        <el-form
          ref="formRef"
          :model="backupForm"
          label-position="top"
          class="storage-setting__form"
        >
          <el-form-item label="备份路径">
            <el-input
              v-model="backupForm.backupPath"
              placeholder="请输入备份存储路径"
            />
          </el-form-item>

          <el-form-item>
            <el-switch
              v-model="backupForm.autoBackup"
              active-text="开启自动备份"
              inactive-text="关闭自动备份"
            />
          </el-form-item>

          <el-row :gutter="20" v-if="backupForm.autoBackup">
            <el-col :span="12">
              <el-form-item label="备份频率">
                <el-select v-model="backupForm.backupInterval" style="width: 100%">
                  <el-option
                    v-for="opt in backupIntervalOptions"
                    :key="opt.value"
                    :label="opt.label"
                    :value="opt.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="最大保留版本数">
                <el-input-number
                  v-model="backupForm.maxVersions"
                  :min="1"
                  :max="50"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>

        <div class="storage-setting__backup-actions">
          <el-button
            type="primary"
            plain
            :icon="Upload"
            @click="handleBackup"
          >
            立即备份
          </el-button>
          <el-button
            type="primary"
            :loading="formLoading"
            @click="handleSave"
          >
            保存设置
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.storage-setting {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;

  // 页面头部
  &__header {
    margin-bottom: 24px;
  }

  &__title {
    margin: 0 0 8px;
    font-size: 22px;
    color: var(--el-text-color-primary);
  }

  &__desc {
    margin: 0;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  // 统计卡片
  &__stats {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 16px;
    margin-bottom: 16px;
  }

  &__stat-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
    opacity: 0.8;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    }
  }

  &__stat-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    border-radius: 8px;
    background: var(--el-color-primary-light-9);
    color: var(--el-color-primary);
    font-size: 24px;

    &--total {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
    }

    &--cache {
      background: var(--el-color-warning-light-9);
      color: var(--el-color-warning);
    }
  }

  &__stat-info {
    flex: 1;
  }

  &__stat-value {
    font-size: 20px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    line-height: 1.2;
  }

  &__stat-label {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }

  // 卡片
  &__card {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
    padding: 20px;
    margin-bottom: 16px;
    opacity: 0.8;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
    }
  }

  &__card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    padding-bottom: 12px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    margin-bottom: 16px;
  }

  // 进度条
  &__progress-section {
    padding: 8px 0;
  }

  &__progress-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  &__progress-danger {
    color: var(--el-color-danger);
    font-weight: 600;
  }

  &__progress-warning {
    color: var(--el-color-warning);
    font-weight: 600;
  }

  &__progress-footer {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: var(--el-text-color-placeholder);
    margin-top: 8px;
  }

  // 缓存管理
  &__cache-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__cache-detail {
    font-size: 14px;
    color: var(--el-text-color-secondary);

    strong {
      color: var(--el-text-color-primary);
      margin-left: 8px;
    }
  }

  // 备份设置
  &__form {
    max-width: 600px;
  }

  &__backup-actions {
    display: flex;
    gap: 12px;
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid var(--el-border-color-lighter);
  }
}

// 响应式适配
@media (max-width: 768px) {
  .storage-setting {
    padding: 12px;

    &__stats {
      grid-template-columns: 1fr;
    }

    &__form {
      max-width: none;
    }

    &__backup-actions {
      flex-direction: column;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .storage-setting {
    &__stat-card:hover,
    &__card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
