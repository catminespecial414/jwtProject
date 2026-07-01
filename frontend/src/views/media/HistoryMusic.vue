<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Delete,
  Clock,
  Headset,
  Refresh
} from '@element-plus/icons-vue';
import { useMediaStore } from '@/store/media.js';

// ========== Media Store 相关 ==========
const mediaStore = useMediaStore();

// ========== 历史数据处理相关 ==========
const groupedHistory = computed(() => {
  const groups = {};
  mediaStore.history.forEach(item => {
    const date = item.playTime
      ? item.playTime.substring(0, 10)
      : '未知日期';
    if (!groups[date]) {
      groups[date] = [];
    }
    groups[date].push(item);
  });
  // 按日期降序排序
  return Object.entries(groups)
    .sort(([a], [b]) => b.localeCompare(a))
    .map(([date, items]) => ({ date, items }));
});

const formatTime = (timeStr) => {
  if (!timeStr) return '--:--';
  // 假设时间格式为 "2024-01-01 14:30:00"
  const parts = timeStr.split(' ');
  return parts[1] || parts[0];
};

// ========== 操作相关 ==========
const handleClearHistory = () => {
  ElMessageBox.confirm(
    '确定要清空所有播放历史吗？此操作不可恢复。',
    '确认清空',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    mediaStore.clearHistory();
  }).catch(() => {
    // 用户取消操作
  });
};

const handleRefresh = () => {
  mediaStore.fetchHistory();
  ElMessage.success('列表已刷新');
};

// ========== 生命周期 ==========
onMounted(() => {
  mediaStore.fetchHistory();
});
</script>

<template>
  <div class="history-music">
    <!-- 统计卡片 -->
    <div class="history-music__dashboard">
      <div class="history-music__stat-card">
        <div class="history-music__stat-icon">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="history-music__stat-info">
          <div class="history-music__stat-value">{{ mediaStore.totalHistory }}</div>
          <div class="history-music__stat-label">播放记录</div>
        </div>
      </div>
      <div class="history-music__stat-card">
        <div class="history-music__stat-icon history-music__stat-icon--songs">
          <el-icon><Headset /></el-icon>
        </div>
        <div class="history-music__stat-info">
          <div class="history-music__stat-value">{{ groupedHistory.length }}</div>
          <div class="history-music__stat-label">播放天数</div>
        </div>
      </div>
    </div>

    <!-- 顶部工具栏 -->
    <div class="history-music__toolbar">
      <div class="history-music__actions">
        <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
        <el-button
          type="danger"
          :icon="Delete"
          :disabled="mediaStore.totalHistory === 0"
          @click="handleClearHistory"
        >
          清空记录
        </el-button>
      </div>
    </div>

    <!-- 时间线列表 -->
    <div class="history-music__timeline" v-loading="mediaStore.loading">
      <div
        v-if="groupedHistory.length === 0"
        class="history-music__empty"
      >
        <el-empty description="暂无播放记录" />
      </div>
      <template v-else>
        <div
          v-for="group in groupedHistory"
          :key="group.date"
          class="history-music__group"
        >
          <div class="history-music__date-header">
            <span class="history-music__date-label">{{ group.date }}</span>
            <span class="history-music__date-count">{{ group.items.length }} 首</span>
          </div>
          <div class="history-music__list">
            <div
              v-for="item in group.items"
              :key="item.id"
              class="history-music__item"
            >
              <div class="history-music__item-cover">
                <img
                  :src="item.cover || '@/assets/default-music.png'"
                  :alt="item.title"
                  class="history-music__item-img"
                />
              </div>
              <div class="history-music__item-info">
                <span class="history-music__item-title">{{ item.title }}</span>
                <span class="history-music__item-artist">{{ item.artist || '未知歌手' }}</span>
              </div>
              <div class="history-music__item-time">
                <el-icon><Clock /></el-icon>
                <span>{{ formatTime(item.playTime) }}</span>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped lang="less">
.history-music {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 统计卡片
  &__dashboard {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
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

    &--songs {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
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

  // 工具栏
  &__toolbar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
    flex-wrap: wrap;
    align-items: center;
    justify-content: flex-end;
  }

  &__actions {
    display: flex;
    gap: 12px;
  }

  // 时间线列表
  &__timeline {
    min-height: 300px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }

  &__group {
    margin-bottom: 24px;
  }

  &__date-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  &__date-label {
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__date-count {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    background: var(--el-fill-color-light);
    padding: 2px 10px;
    border-radius: 10px;
  }

  &__list {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  &__item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 12px;
    border-radius: 8px;
    transition: all 0.2s ease;
    cursor: pointer;

    &:hover {
      background: var(--el-fill-color-light);
    }
  }

  &__item-cover {
    width: 44px;
    height: 44px;
    border-radius: 6px;
    overflow: hidden;
    flex-shrink: 0;
    background: var(--el-fill-color-lighter);
  }

  &__item-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  &__item-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 3px;
    min-width: 0;
  }

  &__item-title {
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__item-artist {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  &__item-time {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: var(--el-text-color-secondary);
    flex-shrink: 0;

    .el-icon {
      font-size: 14px;
    }
  }
}

// 响应式适配
@media (max-width: 768px) {
  .history-music {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__actions {
      flex-direction: column;
    }

    &__dashboard {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .history-music {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
