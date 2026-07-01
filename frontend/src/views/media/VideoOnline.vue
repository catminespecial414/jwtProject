<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import {
  VideoPlay,
  Film,
  Clock,
  Collection,
  Search
} from '@element-plus/icons-vue';
import { useMediaStore } from '@/store/media.js';

// ========== Media Store 相关 ==========
const mediaStore = useMediaStore();

// ========== 分类筛选相关 ==========
const categories = ref([
  { label: '全部', value: 'all' },
  { label: '电影', value: 'movie' },
  { label: '电视剧', value: 'tv' },
  { label: '动漫', value: 'anime' },
  { label: '综艺', value: 'variety' },
  { label: '其他', value: 'other' }
]);

const selectedCategory = ref('all');
const searchKeyword = ref('');

const filteredVideos = computed(() => {
  let result = mediaStore.videos;
  if (selectedCategory.value !== 'all') {
    result = result.filter(v => v.category === selectedCategory.value);
  }
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase();
    result = result.filter(v => v.title.toLowerCase().includes(kw));
  }
  return result;
});

// ========== 统计相关 ==========
const categoryCount = computed(() => {
  const set = new Set(mediaStore.videos.map(v => v.category));
  return set.size;
});

// ========== 播放相关 ==========
const handlePlay = (video) => {
  ElMessage.info('播放: ' + video.title);
};

// ========== 生命周期 ==========
onMounted(() => {
  mediaStore.fetchVideos();
});
</script>

<template>
  <div class="video-online">
    <!-- 统计卡片 -->
    <div class="video-online__dashboard">
      <div class="video-online__stat-card">
        <div class="video-online__stat-icon">
          <el-icon><Film /></el-icon>
        </div>
        <div class="video-online__stat-info">
          <div class="video-online__stat-value">{{ mediaStore.totalVideos }}</div>
          <div class="video-online__stat-label">视频总数</div>
        </div>
      </div>
      <div class="video-online__stat-card">
        <div class="video-online__stat-icon video-online__stat-icon--category">
          <el-icon><Collection /></el-icon>
        </div>
        <div class="video-online__stat-info">
          <div class="video-online__stat-value">{{ categoryCount }}</div>
          <div class="video-online__stat-label">分类数</div>
        </div>
      </div>
      <div class="video-online__stat-card">
        <div class="video-online__stat-icon video-online__stat-icon--duration">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="video-online__stat-info">
          <div class="video-online__stat-value">{{ mediaStore.totalVideos }}</div>
          <div class="video-online__stat-label">可播放</div>
        </div>
      </div>
    </div>

    <!-- 顶部工具栏 -->
    <div class="video-online__toolbar">
      <div class="video-online__search">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索视频名称..."
          :prefix-icon="Search"
          clearable
        />
      </div>
      <div class="video-online__categories">
        <el-radio-group
          v-model="selectedCategory"
          size="small"
        >
          <el-radio-button
            v-for="cat in categories"
            :key="cat.value"
            :value="cat.value"
          >
            {{ cat.label }}
          </el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 视频卡片网格 -->
    <div class="video-online__grid" v-loading="mediaStore.loading">
      <div
        v-if="filteredVideos.length === 0"
        class="video-online__empty"
      >
        <el-empty description="暂无视频数据" />
      </div>
      <template v-else>
        <div
          v-for="video in filteredVideos"
          :key="video.id"
          class="video-online__card"
        >
          <div class="video-online__card-cover">
            <img
              :src="video.cover || '@/assets/default-video.png'"
              :alt="video.title"
              class="video-online__card-img"
            />
            <div class="video-online__card-overlay">
              <el-button
                type="primary"
                circle
                :icon="VideoPlay"
                @click="handlePlay(video)"
              />
            </div>
            <span class="video-online__card-duration">{{ video.duration || '00:00' }}</span>
          </div>
          <div class="video-online__card-body">
            <h3 class="video-online__card-title" :title="video.title">
              {{ video.title }}
            </h3>
            <span class="video-online__card-meta">{{ video.category }}</span>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped lang="less">
.video-online {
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

    &--category {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
    }

    &--duration {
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

  &__categories {
    margin-left: auto;
  }

  // 视频卡片网格
  &__grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 20px;
    min-height: 300px;
  }

  &__empty {
    grid-column: 1 / -1;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }

  &__card {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 12px;
    overflow: hidden;
    transition: all 0.3s ease;
    cursor: pointer;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.1);
      transform: translateY(-2px);

      .video-online__card-overlay {
        opacity: 1;
      }
    }
  }

  &__card-cover {
    position: relative;
    width: 100%;
    padding-top: 56.25%;
    background: var(--el-fill-color-lighter);
    overflow: hidden;
  }

  &__card-img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  &__card-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(0, 0, 0, 0.4);
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &__card-duration {
    position: absolute;
    bottom: 8px;
    right: 8px;
    padding: 2px 8px;
    background: rgba(0, 0, 0, 0.7);
    color: #fff;
    font-size: 12px;
    border-radius: 4px;
  }

  &__card-body {
    padding: 12px 16px;
  }

  &__card-title {
    margin: 0;
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__card-meta {
    display: block;
    margin-top: 6px;
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
}

// 响应式适配
@media (max-width: 768px) {
  .video-online {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__search {
      max-width: none;
    }

    &__categories {
      margin-left: 0;
    }

    &__dashboard {
      grid-template-columns: repeat(2, 1fr);
    }

    &__grid {
      grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
      gap: 12px;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .video-online {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__card:hover {
      box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.4);
    }

    &__card-overlay {
      background: rgba(0, 0, 0, 0.5);
    }
  }
}
</style>
