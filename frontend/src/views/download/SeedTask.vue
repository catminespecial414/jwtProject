<script setup>
/**
 * 做种任务页面
 * @description 做种数量/上传量统计，管理做种任务
 */
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Upload,
  Download,
  TrendCharts,
  Delete,
  VideoPause,
  VideoPlay,
  Refresh,
  Document
} from '@element-plus/icons-vue';
import { useDownloadStore } from '@/store/download.js';

// ========== Store 相关 ==========
const downloadStore = useDownloadStore();

// ========== 表格相关 ==========
const loading = ref(false);

// ========== 生命周期钩子 ==========
onMounted(() => {
  fetchData();
});

// ========== 数据获取方法 ==========
/**
 * 获取做种任务列表
 */
const fetchData = () => {
  loading.value = true;
  downloadStore.fetchSeedTasks().finally(() => {
    loading.value = false;
  });
};

/**
 * 暂停做种
 * @param {string} hash - 种子哈希值
 */
const handlePause = (hash) => {
  downloadStore.pauseSeed(hash);
};

/**
 * 恢复做种
 * @param {string} hash - 种子哈希值
 */
const handleResume = (hash) => {
  downloadStore.resumeSeed(hash);
};

/**
 * 删除做种任务
 * @param {string} hash - 种子哈希值
 */
const handleDelete = (hash) => {
  ElMessageBox.confirm(
    '删除做种任务后对应的种子文件也会被删除，确定要继续吗？',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    downloadStore.deleteSeedTask(hash);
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
 * 刷新列表
 */
const handleRefresh = () => {
  fetchData();
  ElMessage.success('列表已刷新');
};
</script>

<template>
  <div class="seed-task">
    <!-- 统计卡片 -->
    <div class="seed-task__dashboard">
      <div class="seed-task__stat-card">
        <div class="seed-task__stat-icon seed-task__stat-icon--seeding">
          <el-icon><Upload /></el-icon>
        </div>
        <div class="seed-task__stat-info">
          <div class="seed-task__stat-value">{{ downloadStore.seedStats.seedingCount }}</div>
          <div class="seed-task__stat-label">做种数</div>
        </div>
      </div>
      <div class="seed-task__stat-card">
        <div class="seed-task__stat-icon seed-task__stat-icon--upload">
          <el-icon><Download /></el-icon>
        </div>
        <div class="seed-task__stat-info">
          <div class="seed-task__stat-value">{{ downloadStore.seedStats.uploadTotal }}</div>
          <div class="seed-task__stat-label">总上传量</div>
        </div>
      </div>
      <div class="seed-task__stat-card">
        <div class="seed-task__stat-icon seed-task__stat-icon--ratio">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="seed-task__stat-info">
          <div class="seed-task__stat-value">{{ downloadStore.seedStats.shareRatio }}</div>
          <div class="seed-task__stat-label">分享率</div>
        </div>
      </div>
      <div class="seed-task__stat-card">
        <div class="seed-task__stat-icon seed-task__stat-icon--total">
          <el-icon><Document /></el-icon>
        </div>
        <div class="seed-task__stat-info">
          <div class="seed-task__stat-value">{{ downloadStore.seedTasks.length }}</div>
          <div class="seed-task__stat-label">总任务数</div>
        </div>
      </div>
    </div>

    <!-- 顶部操作栏 -->
    <div class="seed-task__toolbar">
      <div class="seed-task__info">
        <span class="seed-task__info-text">正在做种 <strong>{{ downloadStore.seedStats.seedingCount }}</strong> 个任务</span>
      </div>
      <div class="seed-task__actions">
        <el-button
          :icon="Refresh"
          @click="handleRefresh"
        >
          刷新
        </el-button>
      </div>
    </div>

    <!-- 做种任务列表 -->
    <div class="seed-task__list" v-loading="loading">
      <div v-if="downloadStore.seedTasks.length === 0" class="seed-task__empty">
        <el-empty description="暂无做种任务" />
      </div>
      <el-table
        v-else
        :data="downloadStore.seedTasks"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip />
        <el-table-column label="大小" width="120">
          <template #default="{ row }">
            {{ formatSize(row.size) }}
          </template>
        </el-table-column>
        <el-table-column label="已上传" width="120">
          <template #default="{ row }">
            {{ formatSize(row.uploaded) }}
          </template>
        </el-table-column>
        <el-table-column label="已下载" width="120">
          <template #default="{ row }">
            {{ formatSize(row.downloaded) }}
          </template>
        </el-table-column>
        <el-table-column label="分享率" width="100">
          <template #default="{ row }">
            {{ row.downloaded > 0 ? (row.uploaded / row.downloaded).toFixed(2) : '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'seeding' ? 'success' : 'info'" size="small">
              {{ row.status === 'seeding' ? '做种中' : '已暂停' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'seeding'"
              type="warning"
              :icon="VideoPause"
              size="small"
              @click="handlePause(row.hash)"
            >
              暂停
            </el-button>
            <el-button
              v-else
              type="success"
              :icon="VideoPlay"
              size="small"
              @click="handleResume(row.hash)"
            >
              恢复
            </el-button>
            <el-button
              type="danger"
              :icon="Delete"
              size="small"
              @click="handleDelete(row.hash)"
            />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style scoped lang="less">
.seed-task {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 统计卡片
  &__dashboard {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 16px;
    margin-bottom: 20px;
  }

  &__stat-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
    }
  }

  &__stat-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    border-radius: 8px;
    font-size: 24px;

    &--seeding {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
    }

    &--upload {
      background: var(--el-color-primary-light-9);
      color: var(--el-color-primary);
    }

    &--ratio {
      background: var(--el-color-warning-light-9);
      color: var(--el-color-warning);
    }

    &--total {
      background: var(--el-color-info-light-9);
      color: var(--el-color-info);
    }
  }

  &__stat-info {
    flex: 1;
  }

  &__stat-value {
    font-size: 24px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    line-height: 1.2;
  }

  &__stat-label {
    font-size: 14px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }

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

  // 列表
  &__list {
    min-height: 300px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .seed-task {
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

    &__dashboard {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .seed-task {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
