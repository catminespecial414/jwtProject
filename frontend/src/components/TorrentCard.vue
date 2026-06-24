<script setup>
/**
 * BT种子卡片组件
 * @description 用于显示单个种子的详细信息和操作按钮
 */
import { computed } from 'vue';
import { ElIcon, ElProgress, ElButton, ElTag, ElCheckbox } from 'element-plus';
import { VideoPlay, VideoPause, Delete, Document, Download, Upload } from '@element-plus/icons-vue';

/**
 * Props 定义
 */
const props = defineProps({
  /**
   * 种子数据对象
   * @type {Object}
   * @property {string} hash - 种子唯一标识
   * @property {string} name - 种子名称
   * @property {number} progress - 下载进度 (0-1)
   * @property {string} state - 状态 (downloading|completed|paused|error)
   * @property {string} dlspeed - 下载速度
   * @property {string} upspeed - 上传速度
   * @property {string} category - 分类
   */
  torrent: {
    type: Object,
    required: true
  },
  
  /**
   * 是否选中
   * @type {boolean}
   */
  selected: {
    type: Boolean,
    default: false
  }
});

/**
 * Emits 定义
 */
const emit = defineEmits([
  /**
   * 删除事件
   * @event delete
   * @param {string} hash - 种子哈希
   */
  'delete',
  
  /**
   * 暂停事件
   * @event pause
   * @param {string} hash - 种子哈希
   */
  'pause',
  
  /**
   * 恢复事件
   * @event resume
   * @param {string} hash - 种子哈希
   */
  'resume',
  
  /**
   * 选中状态变化事件
   * @event update:selected
   * @param {boolean} value - 是否选中
   */
  'update:selected'
]);

/**
 * 状态标签类型映射
 * @description 根据种子状态返回对应的 Element Plus Tag 类型
 */
const stateTagType = computed(() => {
  const stateMap = {
    downloading: 'primary',
    completed: 'success',
    paused: 'warning',
    error: 'danger'
  };
  return stateMap[props.torrent.state] || 'info';
});

/**
 * 状态标签文本映射
 * @description 根据种子状态返回对应的中文标签
 */
const stateTagText = computed(() => {
  const stateMap = {
    downloading: '下载中',
    completed: '已完成',
    paused: '已暂停',
    error: '错误'
  };
  return stateMap[props.torrent.state] || '未知';
});

/**
 * 进度百分比
 * @description 将 0-1 的进度转换为 0-100 的百分比
 */
const progressPercent = computed(() => {
  return Math.round((props.torrent.progress || 0) * 100);
});

/**
 * 进度条状态
 * @description 根据状态和进度返回进度条的状态
 */
const progressStatus = computed(() => {
  if (props.torrent.state === 'error') return 'exception';
  if (progressPercent.value >= 100) return 'success';
  return '';
});

/**
 * 处理删除操作
 * @description 触发删除事件
 */
const handleDelete = () => {
  emit('delete', props.torrent.hash);
};

/**
 * 处理暂停/恢复操作
 * @description 根据当前状态触发暂停或恢复事件
 */
const handleTogglePlay = () => {
  if (props.torrent.state === 'paused') {
    emit('resume', props.torrent.hash);
  } else {
    emit('pause', props.torrent.hash);
  }
};

/**
 * 处理选中状态变化
 * @description 更新选中状态
 * @param {boolean} value - 新的选中状态
 */
const handleSelectChange = (value) => {
  emit('update:selected', value);
};
</script>

<template>
  <div class="torrent-card" :class="{ 'is-selected': selected }">
    <!-- 选中复选框 -->
    <div class="torrent-card__checkbox">
      <el-checkbox
        :model-value="selected"
        @update:model-value="handleSelectChange"
      />
    </div>

    <!-- 种子信息区域 -->
    <div class="torrent-card__content">
      <!-- 标题行 -->
      <div class="torrent-card__header">
        <el-icon class="torrent-card__icon">
          <Document />
        </el-icon>
        <div class="torrent-card__title" :title="torrent.name">
          {{ torrent.name }}
        </div>
        <el-tag
          :type="stateTagType"
          size="small"
          effect="light"
          class="torrent-card__state-tag"
        >
          {{ stateTagText }}
        </el-tag>
      </div>

      <!-- 进度条 -->
      <div class="torrent-card__progress">
        <el-progress
          :percentage="progressPercent"
          :status="progressStatus"
          :stroke-width="8"
          :show-text="false"
        />
        <span class="torrent-card__progress-text">
          {{ progressPercent }}%
        </span>
      </div>

      <!-- 速度信息 -->
      <div class="torrent-card__stats">
        <div class="torrent-card__stat">
          <el-icon class="torrent-card__stat-icon">
            <Download />
          </el-icon>
          <span class="torrent-card__stat-value">
            {{ torrent.dlspeed || '0 B/s' }}
          </span>
        </div>
        <div class="torrent-card__stat">
          <el-icon class="torrent-card__stat-icon">
            <Upload />
          </el-icon>
          <span class="torrent-card__stat-value">
            {{ torrent.upspeed || '0 B/s' }}
          </span>
        </div>
      </div>
    </div>

    <!-- 操作按钮区域 -->
    <div class="torrent-card__actions">
      <el-button
        :icon="torrent.state === 'paused' ? VideoPlay : VideoPause"
        :type="torrent.state === 'paused' ? 'success' : 'warning'"
        size="small"
        circle
        @click="handleTogglePlay"
        :disabled="torrent.state === 'completed' || torrent.state === 'error'"
      />
      <el-button
        :icon="Delete"
        type="danger"
        size="small"
        circle
        @click="handleDelete"
      />
    </div>
  </div>
</template>

<style scoped lang="less">
.torrent-card {
  display: flex;
  align-items: center;
  padding: 16px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  transition: all 0.3s ease;
  gap: 12px;

  &:hover {
    border-color: var(--el-color-primary-light-5);
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  }

  &.is-selected {
    border-color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);
  }

  // 复选框区域
  &__checkbox {
    flex-shrink: 0;
  }

  // 内容区域
  &__content {
    flex: 1;
    min-width: 0; // 允许内容收缩
  }

  // 标题行
  &__header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
  }

  &__icon {
    font-size: 18px;
    color: var(--el-color-primary);
    flex-shrink: 0;
  }

  &__title {
    flex: 1;
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__state-tag {
    flex-shrink: 0;
  }

  // 进度条
  &__progress {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;

    .el-progress {
      flex: 1;
    }
  }

  &__progress-text {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    min-width: 40px;
    text-align: right;
  }

  // 统计信息
  &__stats {
    display: flex;
    gap: 16px;
  }

  &__stat {
    display: flex;
    align-items: center;
    gap: 4px;

    &-icon {
      font-size: 14px;
      color: var(--el-text-color-secondary);
    }

    &-value {
      font-size: 12px;
      color: var(--el-text-color-regular);
    }
  }

  // 操作按钮区域
  &__actions {
    display: flex;
    gap: 8px;
    flex-shrink: 0;
  }
}

// 暗黑模式适配
:deep(.dark) {
  .torrent-card {
    &:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &.is-selected {
      background: var(--el-color-primary-light-9);
    }
  }
}
</style>
