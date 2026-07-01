<script setup>
/**
 * 本地文件管理页面
 * @description 浏览和管理服务器本地文件，支持目录导航、文件操作（复制/移动/删除/重命名）
 */
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Folder,
  FolderOpened,
  Document,
  CopyDocument,
  Upload,
  Delete,
  Edit,
  Refresh,
  Back,
  Plus
} from '@element-plus/icons-vue';
import { useFileStore } from '@/store/file.js';

// ========== File Store 相关 ==========
/** 文件管理状态实例 */
const fileStore = useFileStore();

// ========== 面包屑导航相关 ==========
/** 面包屑路径列表 */
const breadcrumbItems = ref([
  { label: '根目录', path: '/' }
]);

/**
 * 更新面包屑导航
 * @param {string} path - 当前路径
 */
const updateBreadcrumb = (path) => {
  if (path === '/') {
    breadcrumbItems.value = [{ label: '根目录', path: '/' }];
    return;
  }
  const parts = path.split('/').filter(Boolean);
  const items = [{ label: '根目录', path: '/' }];
  let currentPath = '';
  parts.forEach((part) => {
    currentPath += '/' + part;
    items.push({ label: part, path: currentPath });
  });
  breadcrumbItems.value = items;
};

// ========== 目录导航相关 ==========
/**
 * 进入目录
 * @param {string} path - 目录路径
 */
const enterDirectory = (path) => {
  updateBreadcrumb(path);
  fileStore.fetchLocalFiles(path);
};

/**
 * 返回上级目录
 */
const goBack = () => {
  const currentPath = fileStore.currentLocalPath;
  if (currentPath === '/') return;
  const parentPath = currentPath.substring(0, currentPath.lastIndexOf('/')) || '/';
  enterDirectory(parentPath);
};

/**
 * 点击面包屑导航
 * @param {Object} item - 面包屑项
 */
const handleBreadcrumbClick = (item) => {
  enterDirectory(item.path);
};

// ========== 文件操作对话框相关 ==========
/** 重命名对话框是否可见 */
const renameDialogVisible = ref(false);
/** 重命名表单 */
const renameForm = ref({ path: '', newName: '' });

/** 复制/移动对话框是否可见 */
const moveDialogVisible = ref(false);
/** 复制/移动表单 */
const moveForm = ref({ source: '', destination: '', action: 'copy' });

// ========== 文件操作方法 ==========
/**
 * 打开目录
 * @param {Object} row - 表格行数据
 */
const handleRowClick = (row) => {
  if (row.isDirectory) {
    enterDirectory(fileStore.currentLocalPath + '/' + row.name);
  }
};

/**
 * 打开重命名对话框
 * @param {Object} row - 表格行数据
 */
const handleRename = (row) => {
  const path = fileStore.currentLocalPath + '/' + row.name;
  renameForm.value = { path, newName: row.name };
  renameDialogVisible.value = true;
};

/**
 * 提交重命名
 */
const submitRename = () => {
  if (!renameForm.value.newName.trim()) {
    ElMessage.warning('请输入新名称');
    return;
  }
  fileStore.renameFile(renameForm.value.path, renameForm.value.newName);
  renameDialogVisible.value = false;
};

/**
 * 确认删除文件
 * @param {Object} row - 表格行数据
 */
const handleDelete = (row) => {
  const path = fileStore.currentLocalPath + '/' + row.name;
  ElMessageBox.confirm(
    '确定将 "' + row.name + '" 移入回收站吗？',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    fileStore.deleteLocalFile(path);
  }).catch(() => {});
};

/**
 * 打开移动/复制对话框
 * @param {Object} row - 表格行数据
 * @param {string} action - 操作类型 'copy' 或 'move'
 */
const handleMove = (row, action) => {
  const path = fileStore.currentLocalPath + '/' + row.name;
  moveForm.value = {
    source: path,
    destination: '',
    action
  };
  moveDialogVisible.value = true;
};

/**
 * 提交移动/复制
 */
const submitMove = () => {
  if (!moveForm.value.destination.trim()) {
    ElMessage.warning('请输入目标路径');
    return;
  }
  if (moveForm.value.action === 'copy') {
    fileStore.copyFile(moveForm.value.source, moveForm.value.destination);
  } else {
    fileStore.moveFile(moveForm.value.source, moveForm.value.destination);
  }
  moveDialogVisible.value = false;
};

/**
 * 刷新本地文件列表
 */
const handleRefresh = () => {
  fileStore.fetchLocalFiles(fileStore.currentLocalPath);
  ElMessage.success('列表已刷新');
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  fileStore.fetchLocalFiles('/');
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
  <div class="local-file">
    <!-- 工具栏 -->
    <div class="local-file__toolbar">
      <div class="local-file__breadcrumb">
        <el-button
          :icon="Back"
          size="small"
          :disabled="fileStore.currentLocalPath === '/'"
          @click="goBack"
        />
        <el-breadcrumb separator="/">
          <el-breadcrumb-item
            v-for="item in breadcrumbItems"
            :key="item.path"
          >
            <span
              class="local-file__breadcrumb-link"
              @click="handleBreadcrumbClick(item)"
            >
              <el-icon v-if="item.path === '/'">
                <FolderOpened />
              </el-icon>
              {{ item.label }}
            </span>
          </el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="local-file__actions">
        <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
      </div>
    </div>

    <!-- 文件表格 -->
    <div class="local-file__table" v-loading="fileStore.localLoading">
      <el-table
        :data="fileStore.localFiles"
        stripe
        highlight-current-row
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column label="名称" min-width="300">
          <template #default="{ row }">
            <div class="local-file__name-cell">
              <el-icon v-if="row.isDirectory" class="local-file__folder-icon">
                <Folder />
              </el-icon>
              <el-icon v-else class="local-file__file-icon">
                <Document />
              </el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="size" label="大小" width="120">
          <template #default="{ row }">
            <span>{{ row.isDirectory ? '-' : formatSize(row.size) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="modifiedTime" label="修改时间" width="180">
          <template #default="{ row }">
            <span>{{ formatTime(row.modifiedTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!row.isDirectory"
              text
              type="primary"
              size="small"
              :icon="CopyDocument"
              @click.stop="handleMove(row, 'copy')"
            >
              复制
            </el-button>
            <el-button
              text
              type="warning"
              size="small"
              :icon="Upload"
              @click.stop="handleMove(row, 'move')"
            >
              移动
            </el-button>
            <el-button
              text
              type="primary"
              size="small"
              :icon="Edit"
              @click.stop="handleRename(row)"
            >
              重命名
            </el-button>
            <el-button
              text
              type="danger"
              size="small"
              :icon="Delete"
              @click.stop="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="fileStore.localFiles.length === 0" class="local-file__empty">
        <el-empty description="暂无文件" />
      </div>
    </div>

    <!-- 重命名对话框 -->
    <el-dialog
      v-model="renameDialogVisible"
      title="重命名"
      width="420px"
    >
      <el-form :model="renameForm" label-width="80px">
        <el-form-item label="新名称">
          <el-input
            v-model="renameForm.newName"
            placeholder="请输入新名称"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRename">确定</el-button>
      </template>
    </el-dialog>

    <!-- 复制/移动对话框 -->
    <el-dialog
      v-model="moveDialogVisible"
      :title="moveForm.action === 'copy' ? '复制文件' : '移动文件'"
      width="420px"
    >
      <el-form :model="moveForm" label-width="80px">
        <el-form-item label="源路径">
          <el-input v-model="moveForm.source" disabled />
        </el-form-item>
        <el-form-item label="目标路径">
          <el-input
            v-model="moveForm.destination"
            placeholder="请输入目标路径"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="moveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMove">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.local-file {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 工具栏
  &__toolbar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
  }

  &__breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    flex: 1;
    min-width: 200px;
  }

  &__breadcrumb-link {
    cursor: pointer;
    display: inline-flex;
    align-items: center;
    gap: 4px;
    color: var(--el-color-primary);
    transition: color 0.2s;

    &:hover {
      color: var(--el-color-primary-light-3);
    }
  }

  &__actions {
    display: flex;
    gap: 12px;
  }

  // 文件表格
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

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .local-file {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__breadcrumb {
      min-width: auto;
    }

    &__actions {
      justify-content: flex-end;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .local-file {
    &__breadcrumb-link:hover {
      color: var(--el-color-primary-light-5);
    }
  }
}
</style>
