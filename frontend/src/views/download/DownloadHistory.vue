<script setup>
/**
 * 下载历史页面
 * @description 按时间/状态筛选，查看下载完成/失败记录
 */
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Delete,
  Refresh,
  Download,
  Close,
  Finished
} from '@element-plus/icons-vue';
import { useDownloadStore } from '@/store/download.js';

// ========== Store 相关 ==========
const downloadStore = useDownloadStore();

// ========== 筛选相关 ==========
/** 状态筛选选项 */
const statusFilterOptions = [
  { label: '全部', value: 'all' },
  { label: '已完成', value: 'completed' },
  { label: '已失败', value: 'failed' }
];

/** 当前选中的状态筛选 */
const selectedStatus = ref('all');

/** 时间范围筛选 */
const dateRange = ref(null);

// ========== 表格相关 ==========
/** 加载状态 */
const loading = ref(false);

// ========== 计算属性 ==========
/**
 * 筛选后的历史记录
 */
const filteredHistory = computed(() => {
  let result = downloadStore.history;
  if (selectedStatus.value !== 'all') {
    result = result.filter(item => item.status === selectedStatus.value);
  }
  if (dateRange.value && dateRange.value.length === 2) {
    const start = new Date(dateRange.value[0]).getTime();
    const end = new Date(dateRange.value[1]).getTime();
    result = result.filter(item => {
      const time = new Date(item.createTime).getTime();
      return time >= start && time <= end;
    });
  }
  return result;
});

// ========== 生命周期钩子 ==========
onMounted(() => {
  fetchData();
});

// ========== 数据获取方法 ==========
/**
 * 获取下载历史
 */
const fetchData = () => {
  loading.value = true;
  downloadStore.fetchHistory().finally(() => {
    loading.value = false;
  });
};

/**
 * 处理状态筛选变化
 * @param {string} value - 筛选值
 */
const handleStatusChange = (value) => {
  selectedStatus.value = value;
};

/**
 * 删除单条历史记录
 * @param {number|string} id - 记录ID
 */
const handleDelete = (id) => {
  ElMessageBox.confirm(
    '确定要删除这条下载记录吗？',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    downloadStore.deleteHistory(id);
  }).catch(() => {});
};

/**
 * 清空所有历史记录
 */
const handleClearAll = () => {
  ElMessageBox.confirm(
    '确定要清空所有下载历史记录吗？此操作不可恢复。',
    '确认清空',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    downloadStore.clearHistory();
  }).catch(() => {});
};

/**
 * 下载完成/失败计数
 */
const historyCounts = computed(() => {
  const total = downloadStore.history.length;
  const completed = downloadStore.completedHistory.length;
  const failed = downloadStore.failedHistory.length;
  return { total, completed, failed };
});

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
 * 格式化时间
 * @param {string|number} time
 * @returns {string}
 */
const formatTime = (time) => {
  if (!time) return '-';
  const date = new Date(time);
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  const h = String(date.getHours()).padStart(2, '0');
  const min = String(date.getMinutes()).padStart(2, '0');
  const s = String(date.getSeconds()).padStart(2, '0');
  return `${y}-${m}-${d} ${h}:${min}:${s}`;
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
  <div class="download-history">
    <!-- 统计卡片 -->
    <div class="download-history__dashboard">
      <div class="download-history__stat-card">
        <div class="download-history__stat-icon">
          <el-icon><Download /></el-icon>
        </div>
        <div class="download-history__stat-info">
          <div class="download-history__stat-value">{{ historyCounts.total }}</div>
          <div class="download-history__stat-label">下载总次数</div>
        </div>
      </div>
      <div class="download-history__stat-card">
        <div class="download-history__stat-icon download-history__stat-icon--completed">
          <el-icon><Finished /></el-icon>
        </div>
        <div class="download-history__stat-info">
          <div class="download-history__stat-value">{{ historyCounts.completed }}</div>
          <div class="download-history__stat-label">已完成</div>
        </div>
      </div>
      <div class="download-history__stat-card">
        <div class="download-history__stat-icon download-history__stat-icon--failed">
          <el-icon><Close /></el-icon>
        </div>
        <div class="download-history__stat-info">
          <div class="download-history__stat-value">{{ historyCounts.failed }}</div>
          <div class="download-history__stat-label">已失败</div>
        </div>
      </div>
    </div>

    <!-- 顶部操作栏 -->
    <div class="download-history__toolbar">
      <div class="download-history__filters">
        <el-select
          v-model="selectedStatus"
          placeholder="状态筛选"
          @change="handleStatusChange"
        >
          <el-option
            v-for="option in statusFilterOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
        />
      </div>
      <div class="download-history__actions">
        <el-button
          type="danger"
          :icon="Delete"
          @click="handleClearAll"
        >
          清空记录
        </el-button>
        <el-button
          :icon="Refresh"
          @click="handleRefresh"
        >
          刷新
        </el-button>
      </div>
    </div>

    <!-- 历史记录列表 -->
    <div class="download-history__list" v-loading="loading">
      <div v-if="filteredHistory.length === 0" class="download-history__empty">
        <el-empty description="暂无下载历史" />
      </div>
      <el-table
        v-else
        :data="filteredHistory"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="name" label="文件名" min-width="200" show-overflow-tooltip />
        <el-table-column label="大小" width="120">
          <template #default="{ row }">
            {{ formatSize(row.size) }}
          </template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'completed' ? 'success' : 'danger'" size="small">
              {{ row.status === 'completed' ? '已完成' : '已失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              type="danger"
              :icon="Delete"
              size="small"
              @click="handleDelete(row.id)"
            />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style scoped lang="less">
.download-history {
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
    background: var(--el-color-primary-light-9);
    color: var(--el-color-primary);
    font-size: 24px;

    &--completed {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
    }

    &--failed {
      background: var(--el-color-danger-light-9);
      color: var(--el-color-danger);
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

  &__filters {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    flex: 1;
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
  .download-history {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__filters {
      flex-direction: column;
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
  .download-history {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
