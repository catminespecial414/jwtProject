<script setup>
/**
 * 回收站管理页面
 * @description 显示已删除的文件，支持恢复、永久删除和批量操作
 */
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Refresh,
  Delete,
  Folder,
  Document,
  WarningFilled
} from '@element-plus/icons-vue';
import { useFileStore } from '@/store/file.js';

// ========== File Store 相关 ==========
/** 文件管理状态实例 */
const fileStore = useFileStore();

// ========== 批量操作相关 ==========
/** 选中的文件 ID 集合 */
const selectedIds = ref(new Set());

/**
 * 计算选中的文件数量
 * @returns {number} 当前选中的文件数量
 */
const selectedCount = computed(() => selectedIds.value.size);

/**
 * 处理选中状态变化
 * @param {Array} selection - 选中的行数据
 */
const handleSelectionChange = (selection) => {
  selectedIds.value = new Set(selection.map(item => item.id));
};

// ========== 操作方法 ==========
/**
 * 恢复文件
 * @param {Object} row - 文件数据
 */
const handleRestore = (row) => {
  fileStore.restoreFile(row.id);
};

/**
 * 永久删除文件
 * @param {Object} row - 文件数据
 */
const handlePermanentlyDelete = (row) => {
  ElMessageBox.confirm(
    '确定要永久删除 "' + row.name + '" 吗？此操作不可恢复。',
    '确认永久删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    fileStore.permanentlyDelete(row.id);
  }).catch(() => {});
};

/**
 * 批量恢复文件
 */
const handleBatchRestore = () => {
  if (selectedIds.value.size === 0) {
    ElMessage.warning('请先选择要恢复的文件');
    return;
  }
  fileStore.batchRestoreFiles(Array.from(selectedIds.value));
  selectedIds.value.clear();
};

/**
 * 批量永久删除文件
 */
const handleBatchDelete = () => {
  const count = selectedIds.value.size;
  if (count === 0) {
    ElMessage.warning('请先选择要删除的文件');
    return;
  }

  ElMessageBox.confirm(
    '确定要永久删除选中的 ' + count + ' 个文件吗？此操作不可恢复。',
    '确认批量删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    fileStore.batchPermanentlyDelete(Array.from(selectedIds.value));
    selectedIds.value.clear();
  }).catch(() => {});
};

/**
 * 清空回收站
 */
const handleEmptyTrash = () => {
  fileStore.emptyTrash();
};

/**
 * 刷新回收站列表
 */
const handleRefresh = () => {
  fileStore.fetchTrash();
  ElMessage.success('列表已刷新');
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  fileStore.fetchTrash();
});

/**
 * 格式化文件大小
 * @param {number} size - 文件大小（字节）
 * @returns {string} 格式化后的大小
 */
const formatSize = (size) => {
  if (!size && size !== 0) return '-';
  if (size === 0) return '0 B';
  const units = ['B', 'KB', 'MB', 'GB', 'TB'];
  const i = Math.floor(Math.log(size) / Math.log(1024));
  return (size / Math.pow(1024, i)).toFixed(2) + ' ' + units[i];
};

/**
 * 格式化时间
 * @param {string|number} timestamp - 时间戳
 * @returns {string} 格式化后的时间字符串
 */
const formatTime = (timestamp) => {
  if (!timestamp) return '-';
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN');
};
</script>

<template>
  <div class="trash">
    <!-- 顶部操作栏 -->
    <div class="trash__toolbar">
      <div class="trash__info">
        <h3 class="trash__title">回收站</h3>
        <span class="trash__count">
          共 {{ fileStore.trash.length }} 个文件
        </span>
      </div>

      <div class="trash__actions">
        <el-button
          type="success"
          :icon="Refresh"
          :disabled="selectedCount === 0"
          @click="handleBatchRestore"
        >
          批量恢复
        </el-button>
        <el-button
          type="danger"
          :icon="Delete"
          :disabled="selectedCount === 0"
          @click="handleBatchDelete"
        >
          批量删除
        </el-button>
        <el-button type="danger" plain @click="handleEmptyTrash">
          清空回收站
        </el-button>
        <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
      </div>
    </div>

    <!-- 文件列表 -->
    <div class="trash__table" v-loading="fileStore.trashLoading">
      <el-table
        :data="fileStore.trash"
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column label="名称" min-width="300">
          <template #default="{ row }">
            <div class="trash__name-cell">
              <el-icon
                v-if="row.isDirectory"
                class="trash__folder-icon"
              >
                <Folder />
              </el-icon>
              <el-icon v-else class="trash__file-icon">
                <Document />
              </el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="originalPath" label="原路径" min-width="250">
          <template #default="{ row }">
            <span class="trash__original-path">{{ row.originalPath }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="size" label="大小" width="120">
          <template #default="{ row }">
            <span>{{ row.isDirectory ? '-' : formatSize(row.size) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="deletedTime" label="删除时间" width="180">
          <template #default="{ row }">
            <span>{{ formatTime(row.deletedTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="success"
              size="small"
              @click="handleRestore(row)"
            >
              恢复
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handlePermanentlyDelete(row)"
            >
              永久删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="fileStore.trash.length === 0" class="trash__empty">
        <el-empty description="回收站暂无文件" />
      </div>
    </div>

    <!-- 操作提示 -->
    <div class="trash__hint">
      <el-icon class="trash__hint-icon"><WarningFilled /></el-icon>
      <span>提示：回收站中的文件将在 30 天后自动永久删除，请及时处理。</span>
    </div>
  </div>
</template>

<style scoped lang="less">
.trash {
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
    justify-content: space-between;
  }

  &__info {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  &__title {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__count {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  &__actions {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
  }

  // 文件列表
  &__table {
    min-height: 300px;
  }

  &__name-cell {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  &__folder-icon {
    color: var(--el-color-warning);
    font-size: 18px;
  }

  &__file-icon {
    color: var(--el-color-info);
    font-size: 18px;
  }

  &__original-path {
    color: var(--el-text-color-secondary);
    font-size: 13px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }

  // 操作提示
  &__hint {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 16px;
    padding: 12px 16px;
    background: var(--el-color-warning-light-9);
    border: 1px solid var(--el-color-warning-light-5);
    border-radius: 8px;
    font-size: 13px;
    color: var(--el-text-color-secondary);
  }

  &__hint-icon {
    color: var(--el-color-warning);
    font-size: 16px;
    flex-shrink: 0;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .trash {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__info {
      flex-direction: column;
      align-items: flex-start;
    }

    &__actions {
      flex-direction: column;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .trash {
    &__hint {
      background: var(--el-color-warning-light-9);
    }
  }
}
</style>
