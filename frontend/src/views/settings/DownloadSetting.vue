<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import {
  Download, FolderOpened, TrendCharts, Connection, Timer, Refresh
} from '@element-plus/icons-vue';
import { useSettingsStore } from '@/store/settings.js';

// ========== Settings Store 相关 ==========
const settingsStore = useSettingsStore();

// ========== 表单相关 ==========
const formRef = ref(null);
const formLoading = ref(false);

const rule = {
  downloadPath: [
    { required: true, message: '请输入下载路径', trigger: 'blur' }
  ],
  maxSpeed: [
    { type: 'number', min: 0, message: '速度必须为非负数', trigger: 'blur' }
  ],
  maxConcurrentDownloads: [
    { type: 'number', min: 1, max: 20, message: '数量范围为1-20', trigger: 'blur' }
  ]
};

// ========== 设置操作方法 ==========
const handleSave = () => {
  formRef.value.validate(isValid => {
    if (isValid) {
      settingsStore.saveDownloadSettings().then(() => {
        formLoading.value = false;
      }).catch(() => {
        formLoading.value = false;
      });
    }
  });
};

const handleSelectPath = () => {
  ElMessage.info('请直接输入下载路径');
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  settingsStore.fetchDownloadSettings();
});
</script>

<template>
  <div class="download-setting">
    <!-- 页面头部 -->
    <div class="download-setting__header">
      <h2 class="download-setting__title">下载设置</h2>
      <p class="download-setting__desc">配置下载相关的参数和偏好</p>
    </div>

    <div class="download-setting__content" v-loading="settingsStore.loading">
      <!-- 基本设置 -->
      <div class="download-setting__card">
        <div class="download-setting__card-header">
          <el-icon><Download /></el-icon>
          <span>基本设置</span>
        </div>
        <el-form
          ref="formRef"
          :model="settingsStore.downloadSettings"
          :rules="rule"
          label-position="top"
          class="download-setting__form"
        >
          <el-form-item label="下载路径" prop="downloadPath">
            <el-input
              v-model="settingsStore.downloadSettings.downloadPath"
              placeholder="请输入下载保存路径"
            >
              <template #prefix>
                <el-icon><FolderOpened /></el-icon>
              </template>
              <template #append>
                <el-button @click="handleSelectPath">浏览</el-button>
              </template>
            </el-input>
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="最大下载速度 (KB/s)" prop="maxSpeed">
                <el-input-number
                  v-model="settingsStore.downloadSettings.maxSpeed"
                  :min="0"
                  :step="100"
                  style="width: 100%"
                >
                  <template #prefix>
                    <el-icon><TrendCharts /></el-icon>
                  </template>
                </el-input-number>
                <div class="download-setting__tip">0 表示不限速</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="同时下载数" prop="maxConcurrentDownloads">
                <el-input-number
                  v-model="settingsStore.downloadSettings.maxConcurrentDownloads"
                  :min="1"
                  :max="20"
                  style="width: 100%"
                >
                  <template #prefix>
                    <el-icon><Connection /></el-icon>
                  </template>
                </el-input-number>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>

      <!-- 自动任务 -->
      <div class="download-setting__card">
        <div class="download-setting__card-header">
          <el-icon><Timer /></el-icon>
          <span>自动任务</span>
        </div>
        <el-form
          :model="settingsStore.downloadSettings"
          label-position="top"
          class="download-setting__form"
        >
          <el-form-item>
            <el-switch
              v-model="settingsStore.downloadSettings.autoDownload"
              active-text="开启自动下载"
              inactive-text="关闭自动下载"
            />
          </el-form-item>

          <el-form-item v-if="settingsStore.downloadSettings.autoDownload" label="自动下载时间">
            <el-time-picker
              v-model="settingsStore.downloadSettings.autoDownloadTime"
              placeholder="选择自动下载时间"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item>
            <el-switch
              v-model="settingsStore.downloadSettings.autoSeed"
              active-text="自动做种"
              inactive-text="关闭自动做种"
            />
          </el-form-item>

          <el-form-item v-if="settingsStore.downloadSettings.autoSeed" label="做种分享率">
            <el-input-number
              v-model="settingsStore.downloadSettings.seedRatio"
              :min="0.5"
              :max="10"
              :step="0.5"
              :precision="1"
              style="width: 200px"
            />
            <div class="download-setting__tip">达到分享率后自动停止做种</div>
          </el-form-item>

          <el-form-item>
            <el-switch
              v-model="settingsStore.downloadSettings.notifications"
              active-text="下载完成通知"
              inactive-text="关闭通知"
            />
          </el-form-item>
        </el-form>
      </div>

      <!-- 保存按钮 -->
      <div class="download-setting__actions">
        <el-button
          type="primary"
          :loading="formLoading"
          @click="handleSave"
        >
          保存设置
        </el-button>
        <el-button @click="settingsStore.fetchDownloadSettings">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.download-setting {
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

  // 内容区域
  &__content {
    min-height: 200px;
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

  // 表单
  &__form {
    max-width: 600px;
  }

  &__tip {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }

  // 操作按钮
  &__actions {
    display: flex;
    gap: 12px;
    padding: 8px 0;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .download-setting {
    padding: 12px;

    &__form {
      max-width: none;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .download-setting {
    &__card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
