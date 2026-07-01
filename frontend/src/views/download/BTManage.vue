<script setup>
/**
 * BT种子管理主页面
 * @description BT下载管理功能的核心页面，包含种子列表展示、搜索筛选、状态监控、批量操作等功能
 */
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Search,
  Plus,
  Delete,
  VideoPlay,
  VideoPause,
  Refresh,
  Document,
  Download,
  Upload,
  Check,
  Close,
  Link,
  Connection
} from '@element-plus/icons-vue';
import { useBtStore } from '@/store/bt.js';
import TorrentCard from '@/components/TorrentCard.vue';

// ========== BT Store 相关 ==========
/**
 * BT状态管理实例
 * @description 用于管理种子列表、筛选条件、轮询等全局状态
 */
const btStore = useBtStore();

// ========== 连接状态相关 ==========
/**
 * 连接状态检查中
 * @description 标识是否正在检查BT服务器连接状态
 */
const checkingConnection = ref(false);

/**
 * 检查BT服务器连接状态
 * @description 主动检查BT服务器是否可连接
 */
const handleCheckConnection = async () => {
  checkingConnection.value = true;
  await btStore.checkBtServer();
  checkingConnection.value = false;
};

// ========== 搜索和筛选相关 ==========
/**
 * 搜索关键词
 * @description 用于过滤种子列表的搜索文本
 */
const searchKeyword = ref('');

/**
 * 状态筛选选项
 * @description 可选的状态筛选值
 */
const stateFilterOptions = [
  { label: '全部', value: 'all' },
  { label: '下载中', value: 'downloading' },
  { label: '已完成', value: 'completed' },
  { label: '已暂停', value: 'paused' },
  { label: '错误', value: 'error' }
];

/**
 * 当前选中的状态筛选
 * @description 当前应用的状态筛选值
 */
const selectedStateFilter = ref('all');

/**
 * 分类筛选选项
 * @description 可选的分类筛选值
 */
const categoryFilterOptions = [
  { label: '全部', value: 'all' },
  { label: '电影', value: 'movie' },
  { label: '电视剧', value: 'tv' },
  { label: '音乐', value: 'music' },
  { label: '游戏', value: 'game' },
  { label: '软件', value: 'software' },
  { label: '其他', value: 'other' }
];

/**
 * 当前选中的分类筛选
 * @description 当前应用的分类筛选值
 */
const selectedCategoryFilter = ref('all');

// ========== 批量操作相关 ==========
/**
 * 是否处于批量选择模式
 * @description 控制是否显示复选框和批量操作按钮
 */
const isBatchMode = ref(false);

/**
 * 选中的种子哈希值集合
 * @description 存储当前选中的种子哈希值，用于批量操作
 */
const selectedHashes = ref(new Set());

/**
 * 计算选中的种子数量
 * @returns {number} 当前选中的种子数量
 */
const selectedCount = computed(() => selectedHashes.value.size);

// ========== 添加种子对话框相关 ==========
/**
 * 添加种子对话框是否可见
 * @description 控制添加种子对话框的显示状态
 */
const addDialogVisible = ref(false);

/**
 * 添加种子表单数据
 * @description 存储添加种子时填写的表单信息
 */
const addForm = ref({
  name: '',
  magnetUri: ''
});

// ========== 生命周期钩子 ==========
/**
 * 组件挂载时初始化
 * @description 获取种子列表并启动轮询
 */
onMounted(() => {
  btStore.fetchTorrents();
  btStore.startPolling();
});

/**
 * 组件卸载时清理
 * @description 停止轮询，释放资源
 */
onUnmounted(() => {
  btStore.stopPolling();
});

// ========== 搜索和筛选方法 ==========
/**
 * 处理搜索关键词变化
 * @description 更新搜索关键词并触发列表重新筛选
 * @param {string} value - 新的搜索关键词
 */
const handleSearchChange = (value) => {
  btStore.setSearchKeyword(value);
};

/**
 * 处理状态筛选变化
 * @description 更新状态筛选条件并触发列表重新筛选
 * @param {string} value - 新的状态筛选值
 */
const handleStateFilterChange = (value) => {
  btStore.setFilterState(value);
};

/**
 * 处理分类筛选变化
 * @description 更新分类筛选条件并触发列表重新筛选
 * @param {string} value - 新的分类筛选值
 */
const handleCategoryFilterChange = (value) => {
  btStore.setSelectedCategory(value);
};

/**
 * 重置所有筛选条件
 * @description 清空搜索关键词和所有筛选条件
 */
const resetFilters = () => {
  searchKeyword.value = '';
  selectedStateFilter.value = 'all';
  selectedCategoryFilter.value = 'all';
  btStore.resetFilters();
};

// ========== 种子操作方法 ==========
/**
 * 处理删除种子
 * @description 删除指定的种子，带确认对话框
 * @param {string} hash - 要删除的种子哈希值
 */
const handleDelete = (hash) => {
  ElMessageBox.confirm(
    '确定要删除这个种子吗？删除后无法恢复。',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    btStore.deleteTorrent(hash);
  }).catch(() => {
    // 用户取消操作
  });
};

/**
 * 处理暂停种子
 * @description 暂停指定的种子下载
 * @param {string} hash - 要暂停的种子哈希值
 */
const handlePause = (hash) => {
  btStore.pauseTorrent(hash);
};

/**
 * 处理恢复种子
 * @description 恢复指定的种子下载
 * @param {string} hash - 要恢复的种子哈希值
 */
const handleResume = (hash) => {
  btStore.resumeTorrent(hash);
};

/**
 * 处理选中状态变化
 * @description 更新种子的选中状态
 * @param {string} hash - 种子哈希值
 * @param {boolean} selected - 是否选中
 */
const handleSelectChange = (hash, selected) => {
  if (selected) {
    selectedHashes.value.add(hash);
  } else {
    selectedHashes.value.delete(hash);
  }
  // 触发响应式更新
  selectedHashes.value = new Set(selectedHashes.value);
};

/**
 * 检查种子是否被选中
 * @param {string} hash - 种子哈希值
 * @returns {boolean} 是否被选中
 */
const isSelected = (hash) => {
  return selectedHashes.value.has(hash);
};

// ========== 批量操作方法 ==========
/**
 * 切换批量选择模式
 * @description 进入或退出批量选择模式
 */
const toggleBatchMode = () => {
  isBatchMode.value = !isBatchMode.value;
  if (!isBatchMode.value) {
    // 退出批量模式时清空选择
    selectedHashes.value.clear();
    selectedHashes.value = new Set(selectedHashes.value);
  }
};

/**
 * 批量删除选中的种子
 * @description 删除所有选中的种子，带确认对话框
 */
const handleBatchDelete = () => {
  if (selectedHashes.value.size === 0) {
    ElMessage.warning('请先选择要删除的种子');
    return;
  }
  
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedHashes.value.size} 个种子吗？删除后无法恢复。`,
    '确认批量删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    btStore.batchDeleteTorrents(Array.from(selectedHashes.value));
    selectedHashes.value.clear();
    selectedHashes.value = new Set(selectedHashes.value);
  }).catch(() => {
    // 用户取消操作
  });
};

/**
 * 批量暂停选中的种子
 * @description 暂停所有选中的种子下载
 */
const handleBatchPause = () => {
  if (selectedHashes.value.size === 0) {
    ElMessage.warning('请先选择要暂停的种子');
    return;
  }
  
  btStore.batchPauseTorrents(Array.from(selectedHashes.value));
};

/**
 * 批量恢复选中的种子
 * @description 恢复所有选中的种子下载
 */
const handleBatchResume = () => {
  if (selectedHashes.value.size === 0) {
    ElMessage.warning('请先选择要恢复的种子');
    return;
  }
  
  btStore.batchResumeTorrents(Array.from(selectedHashes.value));
};

// ========== 添加种子方法 ==========
/**
 * 打开添加种子对话框
 * @description 显示添加种子对话框并重置表单
 */
const openAddDialog = () => {
  addForm.value = {
    name: '',
    magnetUri: ''
  };
  addDialogVisible.value = true;
};

/**
 * 提交添加种子表单
 * @description 验证表单并提交添加种子请求
 */
const submitAddForm = () => {
  if (!addForm.value.name.trim()) {
    ElMessage.warning('请输入种子名称');
    return;
  }
  
  if (!addForm.value.magnetUri.trim()) {
    ElMessage.warning('请输入磁力链接');
    return;
  }
  
  btStore.addTorrent(addForm.value).then(() => {
    addDialogVisible.value = false;
  });
};

/**
 * 刷新种子列表
 * @description 手动刷新种子列表数据
 */
const handleRefresh = () => {
  btStore.fetchTorrents();
  ElMessage.success('列表已刷新');
};
</script>

<template>
  <div class="bt-manage">
    <!-- 顶部操作栏 -->
    <div class="bt-manage__toolbar">
      <!-- 搜索框 -->
      <div class="bt-manage__search">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索种子名称..."
          :prefix-icon="Search"
          clearable
          @input="handleSearchChange"
        />
      </div>

      <!-- 筛选下拉框 -->
      <div class="bt-manage__filters">
        <el-select
          v-model="selectedStateFilter"
          placeholder="状态筛选"
          @change="handleStateFilterChange"
        >
          <el-option
            v-for="option in stateFilterOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>

        <el-select
          v-model="selectedCategoryFilter"
          placeholder="分类筛选"
          @change="handleCategoryFilterChange"
        >
          <el-option
            v-for="option in categoryFilterOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>

        <el-button @click="resetFilters" :icon="Close">
          重置
        </el-button>
      </div>

      <!-- 操作按钮 -->
      <div class="bt-manage__actions">
        <el-button
          type="primary"
          :icon="Plus"
          @click="openAddDialog"
          :disabled="!btStore.btServerConnected"
        >
          添加种子
        </el-button>

        <el-button
          :type="isBatchMode ? 'warning' : 'default'"
          @click="toggleBatchMode"
        >
          {{ isBatchMode ? '退出批量' : '批量操作' }}
        </el-button>

        <el-button
          :icon="Refresh"
          @click="handleRefresh"
        >
          刷新
        </el-button>

        <el-button
          :type="btStore.btServerConnected ? 'success' : 'danger'"
          :icon="btStore.btServerConnected ? Connection : Link"
          @click="handleCheckConnection"
          :loading="checkingConnection"
        >
          {{ btStore.btServerConnected ? '已连接' : '未连接' }}
        </el-button>
      </div>
    </div>

    <!-- 连接状态提示条 -->
    <div
      v-if="!btStore.btServerConnected"
      class="bt-manage__connection-warning"
    >
      <el-alert
        title="BT服务器连接失败"
        description="请检查qBittorrent服务是否正常运行，点击右上角按钮重新连接"
        type="error"
        show-icon
        :closable="false"
      />
    </div>

    <!-- 批量操作栏 -->
    <div v-if="isBatchMode" class="bt-manage__batch-bar">
      <span class="bt-manage__batch-info">
        已选择 {{ selectedCount }} 个种子
      </span>
      <div class="bt-manage__batch-actions">
        <el-button
          type="danger"
          :icon="Delete"
          size="small"
          @click="handleBatchDelete"
          :disabled="selectedCount === 0"
        >
          批量删除
        </el-button>
        <el-button
          type="warning"
          :icon="VideoPause"
          size="small"
          @click="handleBatchPause"
          :disabled="selectedCount === 0"
        >
          批量暂停
        </el-button>
        <el-button
          type="success"
          :icon="VideoPlay"
          size="small"
          @click="handleBatchResume"
          :disabled="selectedCount === 0"
        >
          批量恢复
        </el-button>
      </div>
    </div>

    <!-- 状态仪表盘 -->
    <div class="bt-manage__dashboard">
      <div class="bt-manage__stat-card">
        <div class="bt-manage__stat-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="bt-manage__stat-info">
          <div class="bt-manage__stat-value">{{ btStore.totalCount }}</div>
          <div class="bt-manage__stat-label">总种子数</div>
        </div>
      </div>

      <div class="bt-manage__stat-card">
        <div class="bt-manage__stat-icon bt-manage__stat-icon--downloading">
          <el-icon><Download /></el-icon>
        </div>
        <div class="bt-manage__stat-info">
          <div class="bt-manage__stat-value">{{ btStore.downloadingCount }}</div>
          <div class="bt-manage__stat-label">下载中</div>
        </div>
      </div>

      <div class="bt-manage__stat-card">
        <div class="bt-manage__stat-icon bt-manage__stat-icon--completed">
          <el-icon><Check /></el-icon>
        </div>
        <div class="bt-manage__stat-info">
          <div class="bt-manage__stat-value">{{ btStore.completedCount }}</div>
          <div class="bt-manage__stat-label">已完成</div>
        </div>
      </div>

      <div class="bt-manage__stat-card">
        <div class="bt-manage__stat-icon bt-manage__stat-icon--paused">
          <el-icon><VideoPause /></el-icon>
        </div>
        <div class="bt-manage__stat-info">
          <div class="bt-manage__stat-value">{{ btStore.pausedCount }}</div>
          <div class="bt-manage__stat-label">已暂停</div>
        </div>
      </div>
    </div>

    <!-- 种子列表 -->
    <div class="bt-manage__list" v-loading="btStore.loading">
      <div v-if="btStore.filteredTorrents.length === 0" class="bt-manage__empty">
        <el-empty description="暂无种子数据" />
      </div>
      
      <div v-else class="bt-manage__list-content">
        <TorrentCard
          v-for="torrent in btStore.filteredTorrents"
          :key="torrent.hash"
          :torrent="torrent"
          :selected="isSelected(torrent.hash)"
          @delete="handleDelete"
          @pause="handlePause"
          @resume="handleResume"
          @update:selected="(val) => handleSelectChange(torrent.hash, val)"
        />
      </div>
    </div>

    <!-- 添加种子对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加种子"
      width="500px"
    >
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="种子名称">
          <el-input
            v-model="addForm.name"
            placeholder="请输入种子名称"
          />
        </el-form-item>
        <el-form-item label="磁力链接">
          <el-input
            v-model="addForm.magnetUri"
            type="textarea"
            :rows="3"
            placeholder="请输入磁力链接 (magnet:?xt=...)"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.bt-manage {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 顶部工具栏
  &__toolbar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
    flex-wrap: wrap;
    align-items: center;
  }

  &__search {
    flex: 1;
    min-width: 250px;
    max-width: 400px;
  }

  &__filters {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
  }

  &__actions {
    display: flex;
    gap: 12px;
    margin-left: auto;
  }

  // 批量操作栏
  &__batch-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: var(--el-color-primary-light-9);
    border: 1px solid var(--el-color-primary-light-5);
    border-radius: 8px;
    margin-bottom: 20px;
  }

  &__batch-info {
    font-size: 14px;
    color: var(--el-text-color-primary);
  }

  &__batch-actions {
    display: flex;
    gap: 12px;
  }

  // 状态仪表盘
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

    &--downloading {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
    }

    &--completed {
      background: var(--el-color-info-light-9);
      color: var(--el-color-info);
    }

    &--paused {
      background: var(--el-color-warning-light-9);
      color: var(--el-color-warning);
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

  // 种子列表
  &__list {
    min-height: 300px;
  }

  &__list-content {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }

  // 连接状态警告
  &__connection-warning {
    margin-bottom: 20px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .bt-manage {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__search {
      max-width: none;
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
  .bt-manage {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__batch-bar {
      background: var(--el-color-primary-light-9);
    }
  }
}
</style>
