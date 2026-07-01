<script setup>
/**
 * 图片收藏页面
 * @description 网格布局显示收藏图片，支持取消收藏功能
 */
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  StarFilled,
  Download,
  Delete,
  Refresh
} from '@element-plus/icons-vue';
import { useImageStore } from '@/store/image.js';

// ========== Image Store 相关 ==========
const imageStore = useImageStore();

// ========== 视图状态相关 ==========
/** 图片预览对话框是否可见 */
const previewVisible = ref(false);

/** 当前预览的图片 */
const previewImage = ref(null);

/** 预览图片列表 */
const previewImageList = ref([]);

/** 当前预览索引 */
const previewIndex = ref(0);

// ========== 计算属性 ==========
/** 收藏图片是否为空 */
const isEmpty = computed(() => imageStore.favorites.length === 0);

// ========== 生命周期钩子 ==========
onMounted(() => {
  imageStore.fetchFavorites();
});

// ========== 收藏操作方法 ==========
/**
 * 取消收藏
 * @param {Object} image - 图片对象
 */
const handleRemoveFavorite = (image) => {
  ElMessageBox.confirm(
    '确定要取消收藏这张图片吗？',
    '确认取消收藏',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    imageStore.removeFavorite(image.id);
  }).catch(() => {
    // 用户取消操作
  });
};

/**
 * 下载图片
 * @param {Object} image - 图片对象
 */
const handleDownload = (image) => {
  const link = document.createElement('a');
  link.href = image.url;
  link.download = image.name || image.fileName || 'favorite-image';
  link.click();
  ElMessage.success('开始下载');
};

// ========== 图片预览方法 ==========
/**
 * 打开图片预览
 * @param {Object} image - 图片对象
 * @param {number} index - 图片索引
 */
const openPreview = (image, index) => {
  previewImageList.value = imageStore.favorites.map(img => ({
    url: img.url,
    name: img.name || img.fileName || '收藏图片'
  }));
  previewIndex.value = index;
  previewImage.value = previewImageList.value[index];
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

/**
 * 格式化日期
 * @param {string|number|Date} date - 日期
 * @returns {string} 格式化后的日期字符串
 */
const formatDate = (date) => {
  if (!date) return '';
  const d = new Date(date);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
};
</script>

<template>
  <div class="favorite-image">
    <!-- 顶部工具栏 -->
    <div class="favorite-image__toolbar">
      <div class="favorite-image__toolbar-left">
        <span class="favorite-image__title">图片收藏</span>
        <span class="favorite-image__count" v-if="!isEmpty">
          共 {{ imageStore.favoriteCount }} 张收藏
        </span>
      </div>
      <div class="favorite-image__toolbar-actions">
        <el-button
          :icon="Refresh"
          @click="imageStore.fetchFavorites()"
        >
          刷新
        </el-button>
      </div>
    </div>

    <!-- 收藏图片列表 -->
    <div class="favorite-image__content" v-loading="imageStore.loading">
      <div
        v-if="isEmpty && !imageStore.loading"
        class="favorite-image__empty"
      >
        <el-empty description="暂无收藏图片" />
      </div>

      <div v-else class="favorite-image__grid">
        <div
          v-for="(image, index) in imageStore.favorites"
          :key="image.id"
          class="favorite-image__card"
        >
          <div class="favorite-image__card-img" @click="openPreview(image, index)">
            <el-image
              :src="image.thumbnailUrl || image.url"
              :alt="image.name || image.fileName || '收藏图片'"
              fit="cover"
              lazy
            >
              <template #placeholder>
                <div class="favorite-image__img-placeholder">
                  <el-icon :size="24" class="favorite-image__loading-icon"><Refresh /></el-icon>
                </div>
              </template>
              <template #error>
                <div class="favorite-image__img-error">
                  <el-icon :size="32"><StarFilled /></el-icon>
                </div>
              </template>
            </el-image>
          </div>

          <!-- 收藏标记 -->
          <div class="favorite-image__card-badge">
            <el-icon><StarFilled /></el-icon>
          </div>

          <div class="favorite-image__card-info">
            <span class="favorite-image__card-name" :title="image.name || image.fileName">
              {{ image.name || image.fileName || '未知图片' }}
            </span>
            <span class="favorite-image__card-date" v-if="image.favoriteTime || image.createTime">
              {{ formatDate(image.favoriteTime || image.createTime) }}
            </span>
          </div>

          <div class="favorite-image__card-actions">
            <el-tooltip content="下载" placement="top">
              <el-button
                :icon="Download"
                size="small"
                circle
                @click="handleDownload(image)"
              />
            </el-tooltip>
            <el-tooltip content="取消收藏" placement="top">
              <el-button
                :icon="Delete"
                size="small"
                circle
                type="danger"
                @click="handleRemoveFavorite(image)"
              />
            </el-tooltip>
          </div>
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
      class="favorite-image__preview-dialog"
    >
      <div class="favorite-image__preview-container">
        <el-image
          :src="previewImage?.url"
          fit="contain"
          class="favorite-image__preview-img"
          :preview-src-list="previewImageList.map(i => i.url)"
          :initial-index="previewIndex"
          hide-on-click-modal
        />
      </div>
      <div class="favorite-image__preview-info">
        <span>{{ previewIndex + 1 }} / {{ previewImageList.length }}</span>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.favorite-image {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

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

  &__title {
    font-size: 18px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__count {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  &__toolbar-actions {
    display: flex;
    gap: 12px;
  }

  // 内容区
  &__content {
    min-height: 300px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 400px;
  }

  // 图片网格
  &__grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 16px;
  }

  &__card {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s ease;
    position: relative;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);

      .favorite-image__card-actions {
        opacity: 1;
      }
    }
  }

  &__card-img {
    width: 100%;
    aspect-ratio: 4 / 3;
    overflow: hidden;

    .el-image {
      width: 100%;
      height: 100%;
    }
  }

  &__card-badge {
    position: absolute;
    top: 8px;
    left: 8px;
    width: 28px;
    height: 28px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
    color: var(--el-color-warning);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 16px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }

  &__img-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    min-height: 150px;
    background: var(--el-fill-color-light);
  }

  &__img-error {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    min-height: 150px;
    background: var(--el-fill-color-light);
    color: var(--el-text-color-placeholder);
  }

  &__loading-icon {
    animation: rotating 2s linear infinite;
  }

  &__card-info {
    padding: 8px 12px;
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  &__card-name {
    font-size: 12px;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__card-date {
    font-size: 11px;
    color: var(--el-text-color-secondary);
  }

  &__card-actions {
    position: absolute;
    top: 8px;
    right: 8px;
    display: flex;
    gap: 6px;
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

  &__preview-info {
    text-align: center;
    padding: 12px;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// 响应式适配
@media (max-width: 768px) {
  .favorite-image {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__grid {
      grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
      gap: 12px;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .favorite-image {
    &__card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__card-badge {
      background: rgba(0, 0, 0, 0.6);
    }
  }
}
</style>
