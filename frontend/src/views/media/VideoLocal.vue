<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import {
  Folder,
  FolderOpened,
  Document,
  VideoPlay,
  Search,
  Refresh
} from '@element-plus/icons-vue';
import { useMediaStore } from '@/store/media.js';

// ========== Media Store 相关 ==========
const mediaStore = useMediaStore();

// ========== 文件夹树相关 ==========
const defaultProps = {
  children: 'children',
  label: 'name'
};

const selectedFolder = ref('');

const handleNodeClick = (node) => {
  selectedFolder.value = node.path;
  mediaStore.fetchLocalVideos(node.path);
};

// ========== 搜索筛选相关 ==========
const searchKeyword = ref('');

const filteredVideos = computed(() => {
  if (!searchKeyword.value) {
    return mediaStore.localVideos;
  }
  const kw = searchKeyword.value.toLowerCase();
  return mediaStore.localVideos.filter(v =>
    v.name.toLowerCase().includes(kw)
  );
});

// ========== 视频操作相关 ==========
const handlePlay = (video) => {
  ElMessage.info('播放: ' + video.name);
};

const handleRefresh = () => {
  mediaStore.fetchLocalVideos(selectedFolder.value);
  ElMessage.success('列表已刷新');
};

const formatSize = (bytes) => {
  if (!bytes) return '未知';
  const units = ['B', 'KB', 'MB', 'GB', 'TB'];
  let i = 0;
  let size = bytes;
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024;
    i++;
  }
  return size.toFixed(1) + ' ' + units[i];
};

// ========== 生命周期 ==========
onMounted(() => {
  mediaStore.fetchFolderTree();
  mediaStore.fetchLocalVideos();
});
</script>

<template>
  <div class="video-local">
    <!-- 统计卡片 -->
    <div class="video-local__dashboard">
      <div class="video-local__stat-card">
        <div class="video-local__stat-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="video-local__stat-info">
          <div class="video-local__stat-value">{{ mediaStore.totalLocalVideos }}</div>
          <div class="video-local__stat-label">视频文件</div>
        </div>
      </div>
      <div class="video-local__stat-card">
        <div class="video-local__stat-icon video-local__stat-icon--folder">
          <el-icon><Folder /></el-icon>
        </div>
        <div class="video-local__stat-info">
          <div class="video-local__stat-value">{{ mediaStore.folderTree.length }}</div>
          <div class="video-local__stat-label">文件夹</div>
        </div>
      </div>
    </div>

    <!-- 工具栏 -->
    <div class="video-local__toolbar">
      <div class="video-local__search">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索视频文件..."
          :prefix-icon="Search"
          clearable
        />
      </div>
      <div class="video-local__actions">
        <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="video-local__content">
      <!-- 左侧文件夹树 -->
      <div class="video-local__sidebar">
        <div class="video-local__sidebar-header">
          <span class="video-local__sidebar-title">文件夹</span>
        </div>
        <div class="video-local__tree" v-loading="mediaStore.loading">
          <el-tree
            v-if="mediaStore.folderTree.length > 0"
            :data="mediaStore.folderTree"
            :props="defaultProps"
            node-key="path"
            :highlight-current="true"
            @node-click="handleNodeClick"
            :icon="FolderOpened"
          >
            <template #default="{ node }">
              <span class="video-local__tree-node">
                <el-icon><Folder /></el-icon>
                <span>{{ node.label }}</span>
              </span>
            </template>
          </el-tree>
          <el-empty
            v-else
            description="暂无文件夹"
            :image-size="80"
          />
        </div>
      </div>

      <!-- 右侧视频列表 -->
      <div class="video-local__main">
        <div
          v-if="filteredVideos.length === 0"
          class="video-local__empty"
        >
          <el-empty description="暂无视频文件" />
        </div>
        <el-table
          v-else
          :data="filteredVideos"
          stripe
          style="width: 100%"
          v-loading="mediaStore.loading"
        >
          <el-table-column prop="name" label="文件名" min-width="200">
            <template #default="{ row }">
              <div class="video-local__file-name">
                <el-icon><Document /></el-icon>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="size" label="大小" width="120" align="center">
            <template #default="{ row }">
              {{ formatSize(row.size) }}
            </template>
          </el-table-column>
          <el-table-column prop="duration" label="时长" width="100" align="center">
            <template #default="{ row }">
              {{ row.duration || '--:--' }}
            </template>
          </el-table-column>
          <el-table-column prop="resolution" label="分辨率" width="120" align="center">
            <template #default="{ row }">
              {{ row.resolution || '未知' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                :icon="VideoPlay"
                circle
                @click="handlePlay(row)"
              />
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.video-local {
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

    &--folder {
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
  }

  &__search {
    flex: 1;
    min-width: 250px;
    max-width: 400px;
  }

  &__actions {
    display: flex;
    gap: 12px;
    margin-left: auto;
  }

  // 主内容区
  &__content {
    display: flex;
    gap: 16px;
    min-height: 500px;
  }

  // 左侧栏
  &__sidebar {
    width: 260px;
    flex-shrink: 0;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    overflow: hidden;
  }

  &__sidebar-header {
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    font-size: 14px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__sidebar-title {
    display: block;
  }

  &__tree {
    padding: 8px 0;
    max-height: 600px;
    overflow-y: auto;
  }

  &__tree-node {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
  }

  // 右侧主区域
  &__main {
    flex: 1;
    min-width: 0;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }

  &__file-name {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;

    .el-icon {
      font-size: 16px;
      color: var(--el-color-primary);
    }
  }
}

// 响应式适配
@media (max-width: 768px) {
  .video-local {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__search {
      max-width: none;
    }

    &__actions {
      margin-left: 0;
    }

    &__sidebar {
      display: none;
    }

    &__dashboard {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .video-local {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
