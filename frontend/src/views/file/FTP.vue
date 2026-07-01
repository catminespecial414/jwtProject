<script setup>
/**
 * FTP 文件管理页面
 * @description 管理 FTP 远程连接，支持连接配置的增删改查，连接后浏览远程文件
 */
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Folder,
  FolderOpened,
  Document,
  Connection,
  Delete,
  Edit,
  Plus,
  Refresh,
  Back,
  Link
} from '@element-plus/icons-vue';
import { useFileStore } from '@/store/file.js';

// ========== File Store 相关 ==========
/** 文件管理状态实例 */
const fileStore = useFileStore();

// ========== 连接列表相关 ==========
/** 是否正在展示远程文件浏览 */
const browsing = ref(false);

// ========== 连接表单相关 ==========
/** 连接表单对话框是否可见 */
const formDialogVisible = ref(false);
/** 是否为编辑模式 */
const isEditMode = ref(false);
/** 编辑中的连接 ID */
const editingId = ref(null);
/** 连接表单数据 */
const connectionForm = ref({
  name: '',
  host: '',
  port: 21,
  username: '',
  password: ''
});

/**
 * 打开新增连接对话框
 */
const openAddDialog = () => {
  isEditMode.value = false;
  editingId.value = null;
  connectionForm.value = { name: '', host: '', port: 21, username: '', password: '' };
  formDialogVisible.value = true;
};

/**
 * 打开编辑连接对话框
 * @param {Object} connection - 连接数据
 */
const openEditDialog = (connection) => {
  isEditMode.value = true;
  editingId.value = connection.id;
  connectionForm.value = {
    name: connection.name,
    host: connection.host,
    port: connection.port || 21,
    username: connection.username,
    password: ''
  };
  formDialogVisible.value = true;
};

/**
 * 提交连接表单
 */
const submitForm = () => {
  if (!connectionForm.value.name.trim()) {
    ElMessage.warning('请输入连接名称');
    return;
  }
  if (!connectionForm.value.host.trim()) {
    ElMessage.warning('请输入主机地址');
    return;
  }
  if (isEditMode.value) {
    fileStore.updateFtpConnection({
      id: editingId.value,
      ...connectionForm.value
    });
  } else {
    fileStore.createFtpConnection({ ...connectionForm.value });
  }
  formDialogVisible.value = false;
};

/**
 * 确认删除连接
 * @param {Object} connection - 连接数据
 */
const handleDelete = (connection) => {
  ElMessageBox.confirm(
    '确定要删除 FTP 连接 "' + connection.name + '" 吗？',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    fileStore.deleteFtpConnection(connection.id);
  }).catch(() => {});
};

// ========== 远程文件浏览相关 ==========
/** 远程文件面包屑路径列表 */
const remoteBreadcrumb = ref([
  { label: '根目录', path: '/' }
]);

/**
 * 更新远程文件面包屑
 * @param {string} path - 当前路径
 */
const updateRemoteBreadcrumb = (path) => {
  if (path === '/') {
    remoteBreadcrumb.value = [{ label: '根目录', path: '/' }];
    return;
  }
  const parts = path.split('/').filter(Boolean);
  const items = [{ label: '根目录', path: '/' }];
  let currentPath = '';
  parts.forEach((part) => {
    currentPath += '/' + part;
    items.push({ label: part, path: currentPath });
  });
  remoteBreadcrumb.value = items;
};

/**
 * 连接并浏览远程文件
 * @param {Object} connection - 连接数据
 */
const handleConnect = (connection) => {
  browsing.value = true;
  remoteBreadcrumb.value = [{ label: '根目录', path: '/' }];
  fileStore.connectFtp(connection.id, '/');
};

/**
 * 断开远程连接，返回连接列表
 */
const handleDisconnect = () => {
  browsing.value = false;
  fileStore.ftpFiles = [];
};

/**
 * 进入远程目录
 * @param {string} path - 目录路径
 */
const enterRemoteDirectory = (path) => {
  updateRemoteBreadcrumb(path);
  if (fileStore.activeFtpId.value) {
    fileStore.connectFtp(fileStore.activeFtpId.value, path);
  }
};

/**
 * 返回上级远程目录
 */
const goRemoteBack = () => {
  const currentPath = fileStore.currentFtpPath;
  if (currentPath === '/') return;
  const parentPath = currentPath.substring(0, currentPath.lastIndexOf('/')) || '/';
  enterRemoteDirectory(parentPath);
};

/**
 * 点击远程面包屑导航
 * @param {Object} item - 面包屑项
 */
const handleRemoteBreadcrumbClick = (item) => {
  enterRemoteDirectory(item.path);
};

/**
 * 点击远程文件行
 * @param {Object} row - 表格行数据
 */
const handleRowClick = (row) => {
  if (row.isDirectory) {
    enterRemoteDirectory(fileStore.currentFtpPath + '/' + row.name);
  }
};

/**
 * 刷新远程文件列表
 */
const handleRefresh = () => {
  if (fileStore.activeFtpId.value) {
    fileStore.connectFtp(fileStore.activeFtpId.value, fileStore.currentFtpPath);
    ElMessage.success('列表已刷新');
  }
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  fileStore.fetchFtpConnections();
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
</script>

<template>
  <div class="ftp">
    <!-- 连接列表视图 -->
    <template v-if="!browsing">
      <!-- 工具栏 -->
      <div class="ftp__toolbar">
        <h3 class="ftp__title">FTP 连接</h3>
        <div class="ftp__actions">
          <el-button type="primary" :icon="Plus" @click="openAddDialog">
            新增连接
          </el-button>
          <el-button :icon="Refresh" @click="fileStore.fetchFtpConnections()">
            刷新
          </el-button>
        </div>
      </div>

      <!-- 连接列表 -->
      <div class="ftp__list" v-loading="fileStore.ftpLoading">
        <div
          v-if="fileStore.ftpConnections.length === 0"
          class="ftp__empty"
        >
          <el-empty description="暂无 FTP 连接" />
        </div>

        <el-table
          v-else
          :data="fileStore.ftpConnections"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="name" label="连接名称" min-width="150" />
          <el-table-column prop="host" label="主机地址" min-width="180" />
          <el-table-column prop="port" label="端口" width="80" />
          <el-table-column prop="username" label="用户名" width="150" />

          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                :icon="Link"
                @click="handleConnect(row)"
              >
                连接
              </el-button>
              <el-button
                text
                type="primary"
                size="small"
                :icon="Edit"
                @click="openEditDialog(row)"
              >
                编辑
              </el-button>
              <el-button
                text
                type="danger"
                size="small"
                :icon="Delete"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </template>

    <!-- 远程文件浏览视图 -->
    <template v-else>
      <!-- 远程文件工具栏 -->
      <div class="ftp__toolbar">
        <div class="ftp__breadcrumb">
          <el-button
            :icon="Back"
            size="small"
            :disabled="fileStore.currentFtpPath === '/'"
            @click="goRemoteBack"
          />
          <el-button text type="info" size="small" @click="handleDisconnect">
            返回连接列表
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in remoteBreadcrumb"
              :key="item.path"
            >
              <span
                class="ftp__breadcrumb-link"
                @click="handleRemoteBreadcrumbClick(item)"
              >
                <el-icon v-if="item.path === '/'">
                  <FolderOpened />
                </el-icon>
                {{ item.label }}
              </span>
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="ftp__actions">
          <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
        </div>
      </div>

      <!-- 远程文件列表 -->
      <div class="ftp__table">
        <el-table
          :data="fileStore.ftpFiles"
          stripe
          highlight-current-row
          style="width: 100%"
          @row-click="handleRowClick"
        >
          <el-table-column label="名称" min-width="300">
            <template #default="{ row }">
              <div class="ftp__name-cell">
                <el-icon
                  v-if="row.isDirectory"
                  class="ftp__folder-icon"
                >
                  <Folder />
                </el-icon>
                <el-icon v-else class="ftp__file-icon">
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
              <span>{{ row.modifiedTime || '-' }}</span>
            </template>
          </el-table-column>
        </el-table>

        <div
          v-if="fileStore.ftpFiles.length === 0"
          class="ftp__empty"
        >
          <el-empty description="暂无远程文件" />
        </div>
      </div>
    </template>

    <!-- 连接表单对话框 -->
    <el-dialog
      v-model="formDialogVisible"
      :title="isEditMode ? '编辑 FTP 连接' : '新增 FTP 连接'"
      width="500px"
    >
      <el-form :model="connectionForm" label-width="100px">
        <el-form-item label="连接名称">
          <el-input
            v-model="connectionForm.name"
            placeholder="请输入连接名称"
          />
        </el-form-item>
        <el-form-item label="主机地址">
          <el-input
            v-model="connectionForm.host"
            placeholder="ftp.example.com"
          />
        </el-form-item>
        <el-form-item label="端口">
          <el-input-number
            v-model="connectionForm.port"
            :min="1"
            :max="65535"
          />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input
            v-model="connectionForm.username"
            placeholder="请输入用户名"
          />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="connectionForm.password"
            type="password"
            show-password
            :placeholder="isEditMode ? '留空则不修改密码' : '请输入密码'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.ftp {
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

  &__title {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: var(--el-text-color-primary);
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

  // 连接列表
  &__list {
    min-height: 200px;
  }

  // 远程文件表格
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
    min-height: 200px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .ftp {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__breadcrumb {
      min-width: auto;
      flex-wrap: wrap;
    }

    &__actions {
      justify-content: flex-end;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .ftp {
    &__breadcrumb-link:hover {
      color: var(--el-color-primary-light-5);
    }
  }
}
</style>
