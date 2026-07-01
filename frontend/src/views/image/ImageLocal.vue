<script setup>
/**
 * 本地图库页面
 * @description 左侧文件夹树 + 右侧图片网格，支持图片预览和文件夹切换
 */
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  FolderOpened,
  Document,
  Delete,
  Download,
  Expand,
  Fold
} from '@element-plus/icons-vue';
import { useImageStore } from '@/store/image.js';

// ========== Image Store 相关 ==========
const imageStore = useImageStore();

// ========== 视图状态相关 ==========
/** 文件夹是否折叠 */
const folderCollapsed = ref(false);

/** 图片预览对话框是否可见 */
const previewVisible = ref(false);

/** 当前预览的图片 */
const previewImage = ref(null);

/** 预览图片列表 */
const previewImageList = ref([]);

/** 当前预览索引 */
const previewIndex = ref(0);

// ========== 计算属性 ==========
/** 当前显示的图片列表 */
const displayImages = computed(() => {
  return imageStore.currentFolderId
    ? imageStore.currentLocalImages
    : imageStore.localImages;
});

/** 当前文件夹名称 */
const currentFolderName = computed(() => {
  if (!imageStore.currentFolderId) return '全部图片';
  const folder = findFolder(imageStore.folders, imageStore.currentFolderId);
  return folder ? folder.name : '未知文件夹';
});

/** 图片总数 */
const imageCount = computed(() => displayImages.value.length);

// ========== 辅助方法 ==========
/**
 * 递归查找文件夹
 * @param {Array} tree - 文件夹树
 * @param {string|number} id - 文件夹ID
 * @returns {Object|null}
 */
const findFolder = (tree, id) => {
  for (const node of tree) {
    if (node.id === id) return node;
    if (node.children) {
      const found = findFolder(node.children, id);
      if (found) return found;
    }
  }
  return null;
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  imageStore.fetchFolders();
  imageStore.fetchLocalImages();
});

// ========== 文件夹操作方法 ==========
/**
 * 切换文件夹选中状态
 * @param {Object} folder - 文件夹节点
 */
const handleFolderClick = (folder) => {
  if (folder.isDirectory === false) return;
  imageStore.switchFolder(folder.id);
};

/**
 * 切换文件夹折叠状态
 */
const toggleFolderCollapse = () => {
  folderCollapsed.value = !folderCollapsed.value;
};

// ========== 图片预览方法 ==========
/**
 * 打开图片预览
 * @param {Object} image - 图片对象
 */
const openPreview = (image) => {
  previewImageList.value = displayImages.value.map(img => ({
    url: img.thumbnailUrl || img.url,
    name: img.name || img.fileName
  }));
  const idx = previewImageList.value.findIndex(img => img.url === (image.thumbnailUrl || image.url));
  previewIndex.value = idx >= 0 ? idx : 0;
  previewImage.value = previewImageList.value[previewIndex.value];
  previewVisible.value = true;
};

/**
 * 切换预览图片
 * @param {number} direction - 方向：-1 上一张，1 下一张
 */
const changePreview = (direction) => {
  previewIndex.value = (previewIndex.value + direction + previewImageList.value.length) % previewImageList.value.length;
  previewImage.value = previewImageList.value[previewIndex.value];
};

// ========== 图片操作方法 ==========
/**
 * 下载图片
 * @param {Object} image - 图片对象
 */
const handleDownload = (image) => {
  const link = document.createElement('a');
  link.href = image.url;
  link.download = image.name || image.fileName || 'image';
  link.click();
  ElMessage.success('开始下载');
};

/**
 * 删除图片
 * @param {Object} image - 图片对象
 */
const handleDelete = (image) => {
  ElMessageBox.confirm(
    '确定要删除这张图片吗？删除后无法恢复。',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    imageStore.deleteLocalImage(image.id);
  }).catch(() => {
    // 用户取消操作
  });
};

// ========== 树节点渲染 ==========
/**
 * 渲染文件夹树节点
 * @param {Object} node - 树节点数据
 * @returns {Object} 节点对象
 */
const renderFolderNode = (node) => {
  return {
    ...node,
    label: node.name,
    isLeaf: !(node.children && node.children.length > 0)
  };
};
</script>

<template>
  <div class="image-local">
    <!-- 顶部工具栏 -->
    <div class="image-local__toolbar">
      <div class="image-local__toolbar-left">
        <el-button
          :icon="folderCollapsed ? Expand : Fold"
          @click="toggleFolderCollapse"
          size="default"
        >
          {{ folderCollapsed ? '展开文件夹' : '折叠文件夹' }}
        </el-button>
        <span class="image-local__path">
          <el-icon><FolderOpened /></el-icon>
          {{ currentFolderName }}
        </span>
      </div>
      <div class="image-local__toolbar-info">
        <span class="image-local__count">共 {{ imageCount }} 张图片</span>
        <el-button
          :icon="Document"
          @click="imageStore.fetchLocalImages(imageStore.currentFolderId)"
        >
          刷新
        </el-button>
      </div>
    </div>

    <!-- 主体区域 -->
    <div class="image-local__body" :class="{ 'image-local__body--folder-collapsed': folderCollapsed }">
      <!-- 左侧文件夹树 -->
      <div
        v-show="!folderCollapsed"
        class="image-local__sidebar"
      >
        <div class="image-local__sidebar-header">
          <span class="image-local__sidebar-title">文件夹</span>
        </div>
        <div class="image-local__folder-tree">
          <el-tree
            :data="imageStore.folders"
            :props="{
              children: 'children',
              label: 'name'
            }"
            :highlight-current="true"
            :expand-on-click-node="false"
            node-key="id"
            :current-node-key="imageStore.currentFolderId"
            @node-click="handleFolderClick"
            :render-content="renderFolderNode"
          >
            <template #default="{ node, data }">
              <span class="image-local__tree-node">
                <el-icon>
                  <FolderOpened />
                </el-icon>
                <span class="image-local__tree-label">{{ data.name }}</span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>

      <!-- 右侧图片网格 -->
      <div class="image-local__content">
        <div
          v-loading="imageStore.loading"
          class="image-local__grid"
        >
          <div
            v-if="displayImages.length === 0 && !imageStore.loading"
            class="image-local__empty"
          >
            <el-empty description="暂无图片" />
          </div>

          <template v-else>
            <div
              v-for="image in displayImages"
              :key="image.id"
              class="image-local__card"
              @click="openPreview(image)"
            >
              <div class="image-local__card-img">
                <el-image
                  :src="image.thumbnailUrl || image.url"
                  :alt="image.name || image.fileName"
                  fit="cover"
                  lazy
                >
                  <template #error>
                    <div class="image-local__img-error">
                      <el-icon :size="32"><Document /></el-icon>
                    </div>
                  </template>
                </el-image>
              </div>
              <div class="image-local__card-info">
                <span class="image-local__card-name" :title="image.name || image.fileName">
                  {{ image.name || image.fileName }}
                </span>
                <div class="image-local__card-actions">
                  <el-tooltip content="下载" placement="top">
                    <el-button
                      :icon="Download"
                      size="small"
                      circle
                      @click.stop="handleDownload(image)"
                    />
                  </el-tooltip>
                  <el-tooltip content="删除" placement="top">
                    <el-button
                      :icon="Delete"
                      size="small"
                      circle
                      type="danger"
                      @click.stop="handleDelete(image)"
                    />
                  </el-tooltip>
                </div>
              </div>
            </div>
          </template>
        </div>
      </div>
    </div>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      :title="previewImage?.name || '图片预览'"
      width="80vw"
      top="5vh"
      :destroy-on-close="true"
      class="image-local__preview-dialog"
    >
      <div class="image-local__preview-container">
        <el-button
          class="image-local__preview-nav image-local__preview-nav--prev"
          :icon="Fold"
          circle
          @click="changePreview(-1)"
          v-if="previewImageList.length > 1"
        />
        <el-image
          :src="previewImage?.url"
          fit="contain"
          class="image-local__preview-img"
          :preview-src-list="previewImageList.map(i => i.url)"
          :initial-index="previewIndex"
          hide-on-click-modal
        />
        <el-button
          class="image-local__preview-nav image-local__preview-nav--next"
          :icon="Expand"
          circle
          @click="changePreview(1)"
          v-if="previewImageList.length > 1"
        />
      </div>
      <div class="image-local__preview-info">
        <span>{{ previewIndex + 1 }} / {{ previewImageList.length }}</span>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.image-local {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;

  // 顶部工具栏
  &__toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 12px;
  }

  &__toolbar-left {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  &__path {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 16px;
    font-weight: 500;
    color: var(--el-text-color-primary);
  }

  &__toolbar-info {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  &__count {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  // 主体区域
  &__body {
    display: flex;
    gap: 16px;
    flex: 1;
    min-height: 0;
    transition: all 0.3s ease;
  }

  // 左侧边栏
  &__sidebar {
    width: 240px;
    min-width: 240px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    transition: all 0.3s ease;
  }

  &__sidebar-header {
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
    font-weight: 600;
    font-size: 14px;
    color: var(--el-text-color-primary);
  }

  &__folder-tree {
    flex: 1;
    overflow-y: auto;
    padding: 8px 0;
  }

  &__tree-node {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 2px 0;
  }

  &__tree-label {
    font-size: 13px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  // 右侧内容区
  &__content {
    flex: 1;
    min-width: 0;
    overflow-y: auto;
  }

  &__grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 16px;
  }

  &__empty {
    grid-column: 1 / -1;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 400px;
  }

  // 图片卡片
  &__card {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);

      .image-local__card-actions {
        opacity: 1;
      }
    }
  }

  &__card-img {
    width: 100%;
    aspect-ratio: 1;
    overflow: hidden;

    .el-image {
      width: 100%;
      height: 100%;
    }
  }

  &__img-error {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: var(--el-fill-color-light);
    color: var(--el-text-color-placeholder);
  }

  &__card-info {
    padding: 8px 12px;
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  &__card-name {
    font-size: 12px;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__card-actions {
    display: flex;
    gap: 6px;
    justify-content: flex-end;
    opacity: 0;
    transition: opacity 0.2s ease;
  }

  // 预览对话框
  &__preview-dialog {
    :deep(.el-dialog__body) {
      padding: 0;
    }
  }

  &__preview-container {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 60vh;
    background: var(--el-fill-color);
  }

  &__preview-img {
    max-width: 100%;
    max-height: 70vh;
  }

  &__preview-nav {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    z-index: 10;

    &--prev {
      left: 16px;
    }

    &--next {
      right: 16px;
    }
  }

  &__preview-info {
    text-align: center;
    padding: 12px;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }
}

// 响应式适配
@media (max-width: 768px) {
  .image-local {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__body {
      flex-direction: column;
    }

    &__sidebar {
      width: 100%;
      min-width: unset;
      max-height: 200px;
    }

    &__grid {
      grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
      gap: 12px;
    }

    &__preview-nav {
      display: none;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .image-local {
    &__card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
