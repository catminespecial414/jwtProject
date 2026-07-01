<script setup>
import { reactive, onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  InfoFilled, Delete, Upload, Download, Monitor, Cpu, Folder, Clock, Refresh
} from '@element-plus/icons-vue';
import { useSettingsStore } from '@/store/settings.js';

// ========== Settings Store 相关 ==========
const settingsStore = useSettingsStore();

// ========== 日志相关 ==========
const showLogs = ref(false);
const logs = ref([]);

const fetchLogs = () => {
  // 模拟获取日志，实际应调用API
  logs.value = [
    { time: '2026-07-01 10:30:00', level: 'info', message: '系统启动完成' },
    { time: '2026-07-01 10:35:00', level: 'info', message: '数据库连接成功' },
    { time: '2026-07-01 10:40:00', level: 'warning', message: '缓存命中率偏低' }
  ];
  showLogs.value = true;
};

// ========== 操作方法 ==========
const handleClearCache = () => {
  ElMessageBox.confirm(
    '确定要清理系统所有缓存吗？',
    '确认清理',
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

const handleRestart = () => {
  ElMessageBox.confirm(
    '确定要重启系统吗？重启期间服务将不可用。',
    '确认重启',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.success('正在重启系统...');
  }).catch(() => {});
};

const getLogLevelType = (level) => {
  switch (level) {
    case 'info': return '';
    case 'warning': return 'warning';
    case 'error': return 'danger';
    default: return 'info';
  }
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  settingsStore.fetchSystemInfo();
});
</script>

<template>
  <div class="system-setting">
    <!-- 页面头部 -->
    <div class="system-setting__header">
      <h2 class="system-setting__title">系统维护</h2>
      <p class="system-setting__desc">查看系统信息、管理日志和执行维护操作</p>
    </div>

    <div class="system-setting__content" v-loading="settingsStore.loading">
      <!-- 系统信息卡片 -->
      <div class="system-setting__info-grid">
        <div class="system-setting__info-card">
          <div class="system-setting__info-icon">
            <el-icon><Monitor /></el-icon>
          </div>
          <div class="system-setting__info-content">
            <div class="system-setting__info-label">系统版本</div>
            <div class="system-setting__info-value">
              {{ settingsStore.systemInfo.version || 'v1.0.0' }}
            </div>
          </div>
        </div>

        <div class="system-setting__info-card">
          <div class="system-setting__info-icon system-setting__info-icon--cpu">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="system-setting__info-content">
            <div class="system-setting__info-label">操作系统</div>
            <div class="system-setting__info-value">
              {{ settingsStore.systemInfo.os || 'Linux x86_64' }}
            </div>
          </div>
        </div>

        <div class="system-setting__info-card">
          <div class="system-setting__info-icon system-setting__info-icon--memory">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="system-setting__info-content">
            <div class="system-setting__info-label">Java 版本</div>
            <div class="system-setting__info-value">
              {{ settingsStore.systemInfo.javaVersion || '17.0.9' }}
            </div>
          </div>
        </div>

        <div class="system-setting__info-card">
          <div class="system-setting__info-icon system-setting__info-icon--uptime">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="system-setting__info-content">
            <div class="system-setting__info-label">运行时间</div>
            <div class="system-setting__info-value">
              {{ settingsStore.systemInfo.uptime || 'N/A' }}
            </div>
          </div>
        </div>
      </div>

      <!-- 资源使用 -->
      <div class="system-setting__card">
        <div class="system-setting__card-header">
          <el-icon><Disk /></el-icon>
          <span>资源使用</span>
        </div>
        <div class="system-setting__resource-list">
          <div class="system-setting__resource-item">
            <div class="system-setting__resource-label">
              <el-icon><Cpu /></el-icon>
              <span>内存使用</span>
            </div>
            <div class="system-setting__resource-bar">
              <el-progress
                :percentage="settingsStore.systemInfo.memoryUsage || 0"
                :stroke-width="10"
                :format="() => (settingsStore.systemInfo.memoryUsage || 0) + '%'"
                :color="(settingsStore.systemInfo.memoryUsage || 0) > 80 ? 'var(--el-color-danger)' : 'var(--el-color-primary)'"
              />
            </div>
          </div>
          <div class="system-setting__resource-item">
            <div class="system-setting__resource-label">
              <el-icon><Cpu /></el-icon>
              <span>CPU 负载</span>
            </div>
            <div class="system-setting__resource-bar">
              <el-progress
                :percentage="settingsStore.systemInfo.cpuLoad || 0"
                :stroke-width="10"
                :format="() => (settingsStore.systemInfo.cpuLoad || 0) + '%'"
                :color="(settingsStore.systemInfo.cpuLoad || 0) > 80 ? 'var(--el-color-danger)' : 'var(--el-color-success)'"
              />
            </div>
          </div>
          <div class="system-setting__resource-item">
            <div class="system-setting__resource-label">
              <el-icon><Disk /></el-icon>
              <span>磁盘使用</span>
            </div>
            <div class="system-setting__resource-bar">
              <el-progress
                :percentage="settingsStore.systemInfo.diskUsage || 0"
                :stroke-width="10"
                :format="() => (settingsStore.systemInfo.diskUsage || 0) + '%'"
                :color="(settingsStore.systemInfo.diskUsage || 0) > 90 ? 'var(--el-color-danger)' : 'var(--el-color-warning)'"
              />
            </div>
          </div>
        </div>
      </div>

      <!-- 维护操作 -->
      <div class="system-setting__card">
        <div class="system-setting__card-header">
          <el-icon><InfoFilled /></el-icon>
          <span>维护操作</span>
        </div>
        <div class="system-setting__actions-grid">
          <div class="system-setting__action-card">
            <el-icon class="system-setting__action-icon"><Delete /></el-icon>
            <div class="system-setting__action-info">
              <div class="system-setting__action-title">清理缓存</div>
              <div class="system-setting__action-desc">清理系统运行时产生的缓存数据</div>
            </div>
            <el-button type="warning" plain @click="handleClearCache">
              清理
            </el-button>
          </div>

          <div class="system-setting__action-card">
            <el-icon class="system-setting__action-icon system-setting__action-icon--backup"><Upload /></el-icon>
            <div class="system-setting__action-info">
              <div class="system-setting__action-title">数据备份</div>
              <div class="system-setting__action-desc">备份系统数据库和配置文件</div>
            </div>
            <el-button type="primary" plain @click="handleBackup">
              备份
            </el-button>
          </div>

          <div class="system-setting__action-card">
            <el-icon class="system-setting__action-icon system-setting__action-icon--restart"><Refresh /></el-icon>
            <div class="system-setting__action-info">
              <div class="system-setting__action-title">重启系统</div>
              <div class="system-setting__action-desc">重新启动应用程序服务</div>
            </div>
            <el-button type="danger" plain @click="handleRestart">
              重启
            </el-button>
          </div>

          <div class="system-setting__action-card">
            <el-icon class="system-setting__action-icon system-setting__action-icon--log"><InfoFilled /></el-icon>
            <div class="system-setting__action-info">
              <div class="system-setting__action-title">查看日志</div>
              <div class="system-setting__action-desc">浏览系统运行日志记录</div>
            </div>
            <el-button plain @click="fetchLogs">
              查看
            </el-button>
          </div>
        </div>
      </div>

      <!-- 日志查看 -->
      <div v-if="showLogs" class="system-setting__card">
        <div class="system-setting__card-header">
          <el-icon><InfoFilled /></el-icon>
          <span>系统日志</span>
        </div>
        <div class="system-setting__log-list">
          <div
            v-for="(log, index) in logs"
            :key="index"
            class="system-setting__log-item"
          >
            <el-tag
              :type="getLogLevelType(log.level)"
              size="small"
              effect="plain"
            >
              {{ log.level.toUpperCase() }}
            </el-tag>
            <span class="system-setting__log-time">{{ log.time }}</span>
            <span class="system-setting__log-message">{{ log.message }}</span>
          </div>
        </div>
        <div v-if="logs.length === 0" class="system-setting__log-empty">
          <el-empty description="暂无日志记录" :image-size="60" />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.system-setting {
  padding: 20px;
  max-width: 1000px;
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

  // 信息卡片网格
  &__info-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 16px;
    margin-bottom: 16px;
  }

  &__info-card {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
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

  &__info-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 44px;
    height: 44px;
    border-radius: 8px;
    background: var(--el-color-primary-light-9);
    color: var(--el-color-primary);
    font-size: 22px;

    &--cpu {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
    }

    &--memory {
      background: var(--el-color-info-light-9);
      color: var(--el-color-info);
    }

    &--uptime {
      background: var(--el-color-warning-light-9);
      color: var(--el-color-warning);
    }
  }

  &__info-content {
    flex: 1;
  }

  &__info-label {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-bottom: 2px;
  }

  &__info-value {
    font-size: 15px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  // 通用卡片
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

  // 资源使用
  &__resource-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  &__resource-item {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  &__resource-label {
    display: flex;
    align-items: center;
    gap: 6px;
    width: 120px;
    font-size: 14px;
    color: var(--el-text-color-secondary);
    flex-shrink: 0;
  }

  &__resource-bar {
    flex: 1;
  }

  // 操作卡片网格
  &__actions-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
    gap: 12px;
  }

  &__action-card {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 14px;
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      background: var(--el-color-primary-light-9);
    }
  }

  &__action-icon {
    font-size: 24px;
    color: var(--el-color-warning);

    &--backup {
      color: var(--el-color-primary);
    }

    &--restart {
      color: var(--el-color-danger);
    }

    &--log {
      color: var(--el-color-info);
    }
  }

  &__action-info {
    flex: 1;
    min-width: 0;
  }

  &__action-title {
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    margin-bottom: 2px;
  }

  &__action-desc {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  // 日志列表
  &__log-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
    max-height: 400px;
    overflow-y: auto;
  }

  &__log-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 8px 12px;
    background: var(--el-fill-color-light);
    border-radius: 6px;
    font-size: 13px;
  }

  &__log-time {
    color: var(--el-text-color-secondary);
    font-family: monospace;
    font-size: 12px;
    flex-shrink: 0;
  }

  &__log-message {
    color: var(--el-text-color-primary);
    flex: 1;
  }

  &__log-empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .system-setting {
    padding: 12px;

    &__info-grid {
      grid-template-columns: 1fr 1fr;
    }

    &__actions-grid {
      grid-template-columns: 1fr;
    }

    &__resource-item {
      flex-direction: column;
      align-items: flex-start;
    }

    &__resource-label {
      width: auto;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .system-setting {
    &__info-card:hover,
    &__card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__action-card:hover {
      background: var(--el-color-primary-light-9);
    }
  }
}
</style>
