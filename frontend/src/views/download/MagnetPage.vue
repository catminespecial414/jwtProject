<script setup>
/**
 * Magnet链接管理页面
 * @description 输入magnet链接、解析种子信息、添加到下载
 */
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Search,
  Link,
  Delete,
  Download,
  Refresh,
  Document,
  Plus
} from '@element-plus/icons-vue';
import { useDownloadStore } from '@/store/download.js';

// ========== Store 相关 ==========
const downloadStore = useDownloadStore();

// ========== Magnet输入相关 ==========
/** Magnet链接输入 */
const magnetInput = ref('');

/** 解析后的种子信息 */
const parsedTorrent = ref(null);

/** 解析中状态 */
const parsing = ref(false);

// ========== 表格相关 ==========
/** 表格数据 */
const tableData = ref([]);

/** 加载状态 */
const loading = ref(false);

// ========== 生命周期钩子 ==========
onMounted(() => {
  fetchData();
});

// ========== 数据获取方法 ==========
/**
 * 获取Magnet链接列表
 */
const fetchData = () => {
  loading.value = true;
  downloadStore.fetchMagnetLinks().finally(() => {
    loading.value = false;
    tableData.value = downloadStore.magnetLinks;
  });
};

/**
 * 解析Magnet链接
 */
const handleParse = async () => {
  if (!magnetInput.value.trim()) {
    ElMessage.warning('请输入Magnet链接');
    return;
  }
  parsing.value = true;
  try {
    const result = await downloadStore.parseMagnet(magnetInput.value.trim());
    parsedTorrent.value = result;
    ElMessage.success('解析成功');
  } catch {
    parsedTorrent.value = null;
  } finally {
    parsing.value = false;
  }
};

/**
 * 添加下载任务
 * @param {Object} row - 种子数据
 */
const handleAddDownload = (row) => {
  downloadStore.addMagnetDownload({
    name: row.name,
    magnetUri: row.magnetUri || magnetInput.value
  }).then(() => {
    magnetInput.value = '';
    parsedTorrent.value = null;
    fetchData();
  });
};

/**
 * 删除Magnet链接
 * @param {string} hash - 哈希值
 */
const handleDelete = (hash) => {
  ElMessageBox.confirm(
    '确定要删除这个Magnet链接吗？',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    downloadStore.deleteMagnet(hash);
  }).catch(() => {});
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
  <div class="magnet-page">
    <!-- 顶部操作栏 -->
    <div class="magnet-page__toolbar">
      <div class="magnet-page__search">
        <el-input
          v-model="magnetInput"
          placeholder="输入Magnet链接 (magnet:?xt=...)"
          :prefix-icon="Link"
          clearable
        />
      </div>
      <div class="magnet-page__actions">
        <el-button
          type="primary"
          :icon="Search"
          :loading="parsing"
          @click="handleParse"
        >
          解析
        </el-button>
        <el-button
          :icon="Refresh"
          @click="handleRefresh"
        >
          刷新
        </el-button>
      </div>
    </div>

    <!-- 解析结果 -->
    <div v-if="parsedTorrent" class="magnet-page__parsed">
      <div class="magnet-page__parsed-header">
        <el-icon><Document /></el-icon>
        <span class="magnet-page__parsed-title">解析结果</span>
      </div>
      <div class="magnet-page__parsed-info">
        <div class="magnet-page__parsed-item">
          <span class="magnet-page__parsed-label">名称：</span>
          <span class="magnet-page__parsed-value">{{ parsedTorrent.name }}</span>
        </div>
        <div class="magnet-page__parsed-item">
          <span class="magnet-page__parsed-label">大小：</span>
          <span class="magnet-page__parsed-value">{{ parsedTorrent.size }}</span>
        </div>
        <div class="magnet-page__parsed-item">
          <span class="magnet-page__parsed-label">文件数：</span>
          <span class="magnet-page__parsed-value">{{ parsedTorrent.fileCount }}</span>
        </div>
      </div>
      <div class="magnet-page__parsed-actions">
        <el-button
          type="primary"
          :icon="Download"
          @click="handleAddDownload(parsedTorrent)"
        >
          添加到下载
        </el-button>
      </div>
    </div>

    <!-- Magnet链接列表 -->
    <div class="magnet-page__list" v-loading="loading">
      <div v-if="tableData.length === 0" class="magnet-page__empty">
        <el-empty description="暂无Magnet链接" />
      </div>
      <el-table
        v-else
        :data="tableData"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="size" label="大小" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'completed' ? 'success' : row.status === 'downloading' ? 'warning' : 'info'" size="small">
              {{ row.status === 'completed' ? '已完成' : row.status === 'downloading' ? '下载中' : '等待中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              :icon="Download"
              size="small"
              @click="handleAddDownload(row)"
              :disabled="row.status === 'completed' || row.status === 'downloading'"
            >
              下载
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
.magnet-page {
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
    min-width: 300px;
  }

  &__actions {
    display: flex;
    gap: 12px;
  }

  // 解析结果区域
  &__parsed {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
  }

  &__parsed-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    font-size: 16px;
    font-weight: 600;
    color: var(--el-color-primary);
  }

  &__parsed-title {
    color: var(--el-text-color-primary);
  }

  &__parsed-info {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-bottom: 16px;
  }

  &__parsed-item {
    font-size: 14px;
  }

  &__parsed-label {
    color: var(--el-text-color-secondary);
  }

  &__parsed-value {
    color: var(--el-text-color-primary);
    font-weight: 500;
  }

  &__parsed-actions {
    display: flex;
    gap: 12px;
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
  .magnet-page {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__search {
      min-width: auto;
    }

    &__actions {
      flex-direction: column;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .magnet-page {
    &__parsed {
      border-color: var(--el-border-color-lighter);
    }
  }
}
</style>
