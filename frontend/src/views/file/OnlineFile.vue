<script setup>
/**
 * 在线文件管理页面
 * @description 管理云端存储的文件，支持目录浏览、上传、下载和删除操作
 */
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Folder,
  FolderOpened,
  Document,
  Download,
  Upload,
  Delete,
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
  fileStore.fetchOnlineFiles(path);
};

/**
 * 返回上级目录
 */
const goBack = () => {
  const currentPath = fileStore.currentOnlinePath;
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

// ========== 上传相关 ==========
/** 上传对话框是否可见 */
const uploadDialogVisible = ref(false);
/** 上传文件列表 */
const uploadFiles = ref([]);

/**
 * 打开上传对话框
 */
const openUploadDialog = () => {
  uploadFiles.value = [];
  uploadDialogVisible.value = true;
};

/**
 * 处理文件上传
 * @param {Object} uploadRaw - 上传文件的原始数据
 */
const handleFileUpload = (uploadRaw) => {
  const formData = new FormData();
  formData.append('file', uploadRaw.file);
  formData.append('path', fileStore.currentOnlinePath);
  fileStore.uploadFile(formData);
  uploadDialogVisible.value = false;
};

// ========== 文件操作方法 ==========
/**
 * 打开目录
 * @param {Object} row - 表格行数据
 */
const handleRowClick = (row) => {
  if (row.isDirectory) {
    enterDirectory(fileStore.currentOnlinePath + '/' + row.name);
  }
};

/**
 * 下载文件
 * @param {Object} row - 表格行数据
 */
const handleDownload = (row) => {
  const path = fileStore.currentOnlinePath + '/' + row.name;
  fileStore.downloadFile(path);
};

/**
 * 确认删除文件
 * @param {Object} row - 表格行数据
 */
const handleDelete = (row) => {
  const path = fileStore.currentOnlinePath + '/' + row.name;
  ElMessageBox.confirm(
    '确定要删除 "' + row.name + '" 吗？删除后可在回收站恢复。',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    fileStore.deleteOnlineFile(path);
  }).catch(() => {});
};

/**
 * 刷新在线文件列表
 */
const handleRefresh = () => {
  fileStore.fetchOnlineFiles(fileStore.currentOnlinePath);
  ElMessage.success('列表已刷新');
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  fileStore.fetchOnlineFiles('/');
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
  <div class="online-file">
    <!-- 工具栏 -->
    <div class="online-file__toolbar">
      <div class="online-file__breadcrumb">
        <el-button
          :icon="Back"
          size="small"
          :disabled="fileStore.currentOnlinePath === '/'"
          @click="goBack"
        />
        <el-breadcrumb separator="/">
          <el-breadcrumb-item
            v-for="item in breadcrumbItems"
            :key="item.path"
          >
            <span
              class="online-file__breadcrumb-link"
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

      <div class="online-file__actions">
        <el-button type="primary" :icon="Upload" @click="openUploadDialog">
          上传文件
        </el-button>
        <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
      </div>
    </div>

    <!-- 文件表格 -->
    <div class="online-file__table" v-loading="fileStore.onlineLoading">
      <el-table
        :data="fileStore.onlineFiles"
        stripe
        highlight-current-row
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column label="名称" min-width="300">
          <template #default="{ row }">
            <div class="online-file__name-cell">
              <el-icon v-if="row.isDirectory" class="online-file__folder-icon">
                <Folder />
              </el-icon>
              <el-icon v-else class="online-file__file-icon">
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

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!row.isDirectory"
              text
              type="primary"
              size="small"
              :icon="Download"
              @click.stop="handleDownload(row)"
            >
              下载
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

      <div v-if="fileStore.onlineFiles.length === 0" class="online-file__empty">
        <el-empty description="暂无文件" />
      </div>
    </div>

    <!-- 上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传文件"
      width="500px"
    >
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :show-file-list="true"
        :on-change="handleFileUpload"
        drag
        multiple
      >
        <el-icon class="el-icon--upload"><Upload /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或 <em>点击选择文件</em>
        </div>
      </el-upload>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFileUpload">开始上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.online-file {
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
  .online-file {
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
  .online-file {
    &__breadcrumb-link:hover {
      color: var(--el-color-primary-light-5);
    }
  }
}
</style>
