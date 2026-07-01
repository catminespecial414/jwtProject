<script setup>
/**
 * 在线图库页面
 * @description 顶部搜索栏 + 瀑布流/网格布局，图片懒加载
 */
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';
import { Search, Download, StarFilled, Refresh } from '@element-plus/icons-vue';
import { useImageStore } from '@/store/image.js';

// ========== Image Store 相关 ==========
const imageStore = useImageStore();

// ========== 搜索相关 ==========
/** 搜索关键词输入 */
const searchInput = ref('');

/** 是否正在搜索 */
const isSearching = ref(false);

// ========== 懒加载相关 ==========
/** 是否正在加载更多 */
const loadingMore = ref(false);

/** 观察器实例 */
const observer = ref(null);

/** 底部哨兵元素引用 */
const sentinelRef = ref(null);

// ========== 计算属性 ==========
/** 显示模式：grid 或 masonry */
const displayMode = ref('grid');

// ========== 生命周期钩子 ==========
onMounted(() => {
  initIntersectionObserver();
});

onUnmounted(() => {
  if (observer.value) {
    observer.value.disconnect();
    observer.value = null;
  }
});

// ========== 搜索方法 ==========
/**
 * 执行搜索
 * @description 根据输入的关键词搜索在线图片
 */
const handleSearch = () => {
  if (!searchInput.value.trim()) {
    ElMessage.warning('请输入搜索关键词');
    return;
  }
  isSearching.value = true;
  imageStore.setSearchKeyword(searchInput.value.trim());
  imageStore.fetchOnlineImages(searchInput.value.trim(), true).finally(() => {
    isSearching.value = false;
  });
};

/**
 * 清空搜索
 */
const handleClearSearch = () => {
  searchInput.value = '';
  imageStore.setSearchKeyword('');
  imageStore.onlineImages = [];
};

/**
 * 加载更多图片
 */
const loadMore = () => {
  if (loadingMore.value || !imageStore.onlineHasMore) return;
  loadingMore.value = true;
  imageStore.fetchOnlineImages().finally(() => {
    loadingMore.value = false;
  });
};

// ========== 图片操作方法 ==========
/**
 * 收藏图片
 * @param {Object} image - 图片对象
 */
const handleFavorite = (image) => {
  imageStore.addFavorite(image.id);
};

/**
 * 下载图片
 * @param {Object} image - 图片对象
 */
const handleDownload = (image) => {
  const link = document.createElement('a');
  link.href = image.url;
  link.download = image.name || 'online-image';
  link.click();
  ElMessage.success('开始下载');
};

// ========== 懒加载初始化 ==========
/**
 * 初始化 IntersectionObserver
 * @description 用于实现图片懒加载和无限滚动
 */
const initIntersectionObserver = () => {
  if (typeof IntersectionObserver === 'undefined') return;

  observer.value = new IntersectionObserver(
    (entries) => {
      if (entries[0].isIntersecting && imageStore.onlineHasMore && imageStore.onlineImages.length > 0) {
        loadMore();
      }
    },
    { rootMargin: '200px' }
  );

  // 等待 DOM 渲染后观察哨兵元素
  setTimeout(() => {
    if (sentinelRef.value) {
      observer.value.observe(sentinelRef.value);
    }
  }, 500);
};
</script>

<template>
  <div class="image-online">
    <!-- 顶部搜索栏 -->
    <div class="image-online__toolbar">
      <div class="image-online__search-bar">
        <el-input
          v-model="searchInput"
          placeholder="搜索在线图片（如：风景、动物、科技...）"
          :prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleClearSearch"
          class="image-online__search-input"
        />
        <el-button
          type="primary"
          :icon="Search"
          :loading="isSearching"
          @click="handleSearch"
        >
          搜索
        </el-button>
      </div>

      <div class="image-online__toolbar-actions">
        <el-radio-group v-model="displayMode" size="small">
          <el-radio-button value="grid">网格</el-radio-button>
          <el-radio-button value="masonry">瀑布流</el-radio-button>
        </el-radio-group>
        <el-button
          :icon="Refresh"
          size="small"
          @click="imageStore.fetchOnlineImages(searchInput.value, true)"
          v-if="imageStore.onlineImages.length > 0"
        >
          刷新
        </el-button>
      </div>
    </div>

    <!-- 搜索提示 -->
    <div class="image-online__hint" v-if="!isSearching && imageStore.onlineImages.length === 0 && !imageStore.loading">
      <el-empty description="输入关键词搜索在线图片" />
    </div>

    <!-- 搜索结果 -->
    <div
      v-loading="imageStore.loading && isSearching"
      class="image-online__content"
    >
      <!-- 网格模式 -->
      <div
        v-if="imageStore.onlineImages.length > 0 && displayMode === 'grid'"
        class="image-online__grid"
      >
        <div
          v-for="image in imageStore.onlineImages"
          :key="image.id"
          class="image-online__card"
        >
          <div class="image-online__card-img">
            <el-image
              :src="image.thumbnailUrl || image.url"
              :alt="image.name || '在线图片'"
              fit="cover"
              lazy
            >
              <template #placeholder>
                <div class="image-online__img-placeholder">
                  <el-icon :size="24" class="image-online__loading-icon"><Refresh /></el-icon>
                </div>
              </template>
              <template #error>
                <div class="image-online__img-error">
                  <el-icon :size="32"><Search /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <div class="image-online__card-overlay">
            <div class="image-online__card-actions">
              <el-tooltip content="收藏" placement="top">
                <el-button
                  :icon="Star"
                  size="small"
                  circle
                  @click="handleFavorite(image)"
                />
              </el-tooltip>
              <el-tooltip content="下载" placement="top">
                <el-button
                  :icon="Download"
                  size="small"
                  circle
                  @click="handleDownload(image)"
                />
              </el-tooltip>
            </div>
          </div>
          <div class="image-online__card-info">
            <span class="image-online__card-name" :title="image.name">
              {{ image.name || '未知图片' }}
            </span>
          </div>
        </div>
      </div>

      <!-- 瀑布流模式 -->
      <div
        v-if="imageStore.onlineImages.length > 0 && displayMode === 'masonry'"
        class="image-online__masonry"
      >
        <div
          v-for="image in imageStore.onlineImages"
          :key="image.id"
          class="image-online__masonry-item"
        >
          <div class="image-online__masonry-img">
            <el-image
              :src="image.thumbnailUrl || image.url"
              :alt="image.name || '在线图片'"
              fit="cover"
              lazy
            >
              <template #placeholder>
                <div class="image-online__img-placeholder">
                  <el-icon :size="24" class="image-online__loading-icon"><Refresh /></el-icon>
                </div>
              </template>
              <template #error>
                <div class="image-online__img-error">
                  <el-icon :size="32"><Search /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <div class="image-online__masonry-overlay">
            <el-tooltip content="收藏" placement="top">
              <el-button
                :icon="Star"
                size="small"
                circle
                @click="handleFavorite(image)"
              />
            </el-tooltip>
            <el-tooltip content="下载" placement="top">
              <el-button
                :icon="Download"
                size="small"
                circle
                @click="handleDownload(image)"
              />
            </el-tooltip>
          </div>
        </div>
      </div>

      <!-- 加载更多 -->
      <div
        v-if="imageStore.onlineImages.length > 0"
        ref="sentinelRef"
        class="image-online__sentinel"
      >
        <div v-if="loadingMore" class="image-online__loading-more">
          <el-icon class="image-online__loading-icon"><Refresh /></el-icon>
          <span>加载更多...</span>
        </div>
        <div v-else-if="!imageStore.onlineHasMore" class="image-online__no-more">
          <span>已经到底了</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.image-online {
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

  &__search-bar {
    flex: 1;
    display: flex;
    gap: 12px;
    min-width: 300px;
  }

  &__search-input {
    flex: 1;
  }

  &__toolbar-actions {
    display: flex;
    gap: 12px;
    align-items: center;
  }

  // 搜索提示
  &__hint {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 400px;
  }

  // 内容区
  &__content {
    min-height: 300px;
  }

  // 网格模式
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

      .image-online__card-overlay {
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

  &__card-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.3);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &__card-actions {
    display: flex;
    gap: 12px;
  }

  &__card-info {
    padding: 8px 12px;
  }

  &__card-name {
    font-size: 12px;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    display: block;
  }

  // 瀑布流模式
  &__masonry {
    column-count: 4;
    column-gap: 16px;
  }

  &__masonry-item {
    break-inside: avoid;
    margin-bottom: 16px;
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

      .image-online__masonry-overlay {
        opacity: 1;
      }
    }
  }

  &__masonry-img {
    width: 100%;

    .el-image {
      width: 100%;
      display: block;
    }
  }

  &__masonry-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    padding: 8px;
    display: flex;
    gap: 8px;
    justify-content: flex-end;
    background: linear-gradient(to bottom, rgba(0,0,0,0.4), transparent);
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  // 占位和错误状态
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

  // 哨兵/加载更多
  &__sentinel {
    display: flex;
    justify-content: center;
    padding: 24px;
  }

  &__loading-more {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--el-text-color-secondary);
    font-size: 14px;
  }

  &__no-more {
    color: var(--el-text-color-placeholder);
    font-size: 14px;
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
  .image-online {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__search-bar {
      min-width: unset;
      flex-direction: column;
    }

    &__toolbar-actions {
      justify-content: space-between;
    }

    &__grid {
      grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
      gap: 12px;
    }

    &__masonry {
      column-count: 2;
      column-gap: 12px;

      &-item {
        margin-bottom: 12px;
      }
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .image-online {
    &__card:hover,
    &__masonry-item:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__card-overlay {
      background: rgba(0, 0, 0, 0.5);
    }
  }
}
</style>
