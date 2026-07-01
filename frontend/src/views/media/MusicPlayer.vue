<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';
import {
  VideoPlay,
  VideoPause,
  ArrowLeft,
  ArrowRight,
  Bell,
  List,
  StarFilled,
  Headset
} from '@element-plus/icons-vue';
import { useMediaStore } from '@/store/media.js';

// ========== Media Store 相关 ==========
const mediaStore = useMediaStore();

// ========== 播放状态相关 ==========
const currentPlaylist = ref(null);
const currentIndex = ref(-1);
const isPlaying = ref(false);
const currentTime = ref(0);
const duration = ref(0);
const volume = ref(80);
const isMuted = ref(false);
const showPlaylist = ref(true);

const currentSong = computed(() => {
  if (currentIndex.value < 0 || !currentPlaylist.value) return null;
  const playlist = playlists.value.find(p => p.id === currentPlaylist.value);
  if (!playlist || !playlist.songs) return null;
  return playlist.songs[currentIndex.value] || null;
});

const progressPercent = computed(() => {
  if (duration.value === 0) return 0;
  return (currentTime.value / duration.value) * 100;
});

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00';
  const m = Math.floor(seconds / 60);
  const s = Math.floor(seconds % 60);
  return String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');
};

// ========== 歌单列表相关 ==========
const playlists = computed(() => mediaStore.playlists);

const handleSelectPlaylist = (playlist) => {
  currentPlaylist.value = playlist.id;
  currentIndex.value = 0;
  isPlaying.value = true;
  currentTime.value = 0;
  duration.value = playlist.songs?.[0]?.duration || 0;
};

// ========== 播放控制相关 ==========
const handlePlayPause = () => {
  if (!currentSong.value) {
    if (playlists.value.length > 0) {
      handleSelectPlaylist(playlists.value[0]);
    }
    return;
  }
  isPlaying.value = !isPlaying.value;
};

const handlePrev = () => {
  if (!currentPlaylist.value) return;
  const playlist = playlists.value.find(p => p.id === currentPlaylist.value);
  if (!playlist || !playlist.songs || playlist.songs.length === 0) return;
  currentIndex.value = (currentIndex.value - 1 + playlist.songs.length) % playlist.songs.length;
  currentTime.value = 0;
  isPlaying.value = true;
};

const handleNext = () => {
  if (!currentPlaylist.value) return;
  const playlist = playlists.value.find(p => p.id === currentPlaylist.value);
  if (!playlist || !playlist.songs || playlist.songs.length === 0) return;
  currentIndex.value = (currentIndex.value + 1) % playlist.songs.length;
  currentTime.value = 0;
  isPlaying.value = true;
};

const handleVolumeChange = (val) => {
  volume.value = val;
  isMuted.value = val === 0;
};

const handleToggleMute = () => {
  isMuted.value = !isMuted.value;
};

const handleProgressChange = (val) => {
  currentTime.value = (val / 100) * duration.value;
};

const handlePlaySong = (playlistId, index) => {
  currentPlaylist.value = playlistId;
  currentIndex.value = index;
  isPlaying.value = true;
  currentTime.value = 0;
  const playlist = playlists.value.find(p => p.id === playlistId);
  duration.value = playlist?.songs?.[index]?.duration || 0;
};

// ========== 生命周期 ==========
onMounted(() => {
  mediaStore.fetchMusic();
  mediaStore.fetchPlaylists();
});

onUnmounted(() => {
  isPlaying.value = false;
});
</script>

<template>
  <div class="music-player">
    <!-- 统计卡片 -->
    <div class="music-player__dashboard">
      <div class="music-player__stat-card">
        <div class="music-player__stat-icon">
          <el-icon><Headset /></el-icon>
        </div>
        <div class="music-player__stat-info">
          <div class="music-player__stat-value">{{ mediaStore.totalMusic }}</div>
          <div class="music-player__stat-label">音乐总数</div>
        </div>
      </div>
      <div class="music-player__stat-card">
        <div class="music-player__stat-icon music-player__stat-icon--playlist">
          <el-icon><List /></el-icon>
        </div>
        <div class="music-player__stat-info">
          <div class="music-player__stat-value">{{ mediaStore.totalPlaylists }}</div>
          <div class="music-player__stat-label">歌单数</div>
        </div>
      </div>
      <div class="music-player__stat-card">
        <div class="music-player__stat-icon music-player__stat-icon--favorite">
          <el-icon><Heart /></el-icon>
        </div>
        <div class="music-player__stat-info">
          <div class="music-player__stat-value">{{ currentSong ? 1 : 0 }}</div>
          <div class="music-player__stat-label">正在播放</div>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="music-player__content">
      <!-- 左侧歌单列表 -->
      <div
        class="music-player__sidebar"
        :class="{ 'music-player__sidebar--hidden': !showPlaylist }"
      >
        <div class="music-player__sidebar-header">
          <span class="music-player__sidebar-title">歌单列表</span>
          <el-button
            size="small"
            text
            :icon="showPlaylist ? 'ArrowLeft' : 'ArrowRight'"
            @click="showPlaylist = !showPlaylist"
          />
        </div>
        <div class="music-player__playlist">
          <div
            v-for="playlist in playlists"
            :key="playlist.id"
            class="music-player__playlist-item"
            :class="{ 'music-player__playlist-item--active': currentPlaylist === playlist.id }"
            @click="handleSelectPlaylist(playlist)"
          >
            <img
              :src="playlist.cover || '@/assets/default-music.png'"
              :alt="playlist.name"
              class="music-player__playlist-cover"
            />
            <div class="music-player__playlist-info">
              <span class="music-player__playlist-name">{{ playlist.name }}</span>
              <span class="music-player__playlist-count">{{ playlist.songs?.length || 0 }} 首</span>
            </div>
          </div>
          <el-empty
            v-if="playlists.length === 0"
            description="暂无歌单"
            :image-size="80"
          />
        </div>
      </div>

      <!-- 右侧播放器 -->
      <div class="music-player__main">
        <template v-if="currentSong">
          <!-- 歌曲封面和信息 -->
          <div class="music-player__display">
            <div class="music-player__cover-wrap">
              <img
                :src="currentSong.cover || '@/assets/default-music.png'"
                :alt="currentSong.title"
                class="music-player__cover"
                :class="{ 'music-player__cover--playing': isPlaying }"
              />
            </div>
            <div class="music-player__song-info">
              <h2 class="music-player__song-title">{{ currentSong.title }}</h2>
              <p class="music-player__song-artist">{{ currentSong.artist || '未知歌手' }}</p>
            </div>
          </div>

          <!-- 进度条 -->
          <div class="music-player__progress">
            <span class="music-player__time">{{ formatTime(currentTime) }}</span>
            <el-slider
              :model-value="progressPercent"
              :max="100"
              :step="0.1"
              size="small"
              @update:model-value="handleProgressChange"
            />
            <span class="music-player__time">{{ formatTime(duration) }}</span>
          </div>

          <!-- 播放控制 -->
          <div class="music-player__controls">
            <el-button
              circle
              :icon="ArrowLeft"
              @click="handlePrev"
            />
            <el-button
              type="primary"
              circle
              :icon="isPlaying ? VideoPause : VideoPlay"
              size="large"
              @click="handlePlayPause"
            />
            <el-button
              circle
              :icon="SkipFprFardd"
              @click="handleNext"
            />
          </div>

          <!-- 音量控制 -->
          <div class="music-player__volume">
            <el-button
              circle
              size="small"
              :icon="Bell"
              @click="handleToggleMute"
            />
            <el-slider
              :model-value="isMuted ? 0 : volume"
              :max="100"
              size="small"
              class="music-player__volume-slider"
              @update:model-value="handleVolumeChange"
            />
          </div>

          <!-- 当前歌单歌曲列表 -->
          <div class="music-player__song-list">
            <div class="music-player__song-list-header">
              <span>当前歌单</span>
            </div>
            <div
              v-for="(song, index) in (playlists.find(p => p.id === currentPlaylist)?.songs || [])"
              :key="song.id"
              class="music-player__song-list-item"
              :class="{ 'music-player__song-list-item--active': currentIndex === index }"
              @click="handlePlaySong(currentPlaylist, index)"
            >
              <span class="music-player__song-list-index">{{ index + 1 }}</span>
              <div class="music-player__song-list-info">
                <span class="music-player__song-list-title">{{ song.title }}</span>
                <span class="music-player__song-list-artist">{{ song.artist || '未知歌手' }}</span>
              </div>
              <span class="music-player__song-list-duration">{{ formatTime(song.duration) }}</span>
            </div>
          </div>
        </template>

        <!-- 空状态 -->
        <div v-else class="music-player__empty">
          <el-empty description="请选择一个歌单开始播放" />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.music-player {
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

    &--playlist {
      background: var(--el-color-success-light-9);
      color: var(--el-color-success);
    }

    &--favorite {
      background: var(--el-color-danger-light-9);
      color: var(--el-color-danger);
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

  // 主内容区
  &__content {
    display: flex;
    gap: 16px;
    min-height: 600px;
  }

  // 侧边栏
  &__sidebar {
    width: 280px;
    flex-shrink: 0;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    overflow: hidden;
    transition: width 0.3s ease;

    &--hidden {
      width: 0;
      border: none;
      overflow: hidden;
    }
  }

  &__sidebar-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  &__sidebar-title {
    font-size: 14px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__playlist {
    max-height: 600px;
    overflow-y: auto;
    padding: 8px;
  }

  &__playlist-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: var(--el-fill-color-light);
    }

    &--active {
      background: var(--el-color-primary-light-9);
      border: 1px solid var(--el-color-primary-light-5);
    }
  }

  &__playlist-cover {
    width: 48px;
    height: 48px;
    border-radius: 8px;
    object-fit: cover;
    background: var(--el-fill-color-lighter);
  }

  &__playlist-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
    min-width: 0;
  }

  &__playlist-name {
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__playlist-count {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  // 主播放区域
  &__main {
    flex: 1;
    min-width: 0;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    padding: 24px;
  }

  &__display {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16px;
    margin-bottom: 24px;
  }

  &__cover-wrap {
    width: 200px;
    height: 200px;
    border-radius: 16px;
    overflow: hidden;
    box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.12);
  }

  &__cover {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s ease;

    &--playing {
      animation: music-rotate 30s linear infinite;
    }
  }

  @keyframes music-rotate {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  &__song-info {
    text-align: center;
  }

  &__song-title {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__song-artist {
    margin: 6px 0 0;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  // 进度条
  &__progress {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
  }

  &__time {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    min-width: 40px;
    text-align: center;
  }

  // 播放控制
  &__controls {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 20px;
    margin-bottom: 20px;
  }

  // 音量控制
  &__volume {
    display: flex;
    align-items: center;
    gap: 12px;
    justify-content: center;
    margin-bottom: 24px;
  }

  &__volume-slider {
    width: 120px;
  }

  // 歌曲列表
  &__song-list {
    border-top: 1px solid var(--el-border-color-lighter);
    padding-top: 12px;
  }

  &__song-list-header {
    font-size: 14px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin-bottom: 8px;
  }

  &__song-list-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 8px 12px;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: var(--el-fill-color-light);
    }

    &--active {
      background: var(--el-color-primary-light-9);
      color: var(--el-color-primary);
    }
  }

  &__song-list-index {
    width: 24px;
    font-size: 12px;
    color: var(--el-text-color-secondary);
    text-align: center;
  }

  &__song-list-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;
    min-width: 0;
  }

  &__song-list-title {
    font-size: 13px;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__song-list-artist {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  &__song-list-duration {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  // 空状态
  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 500px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .music-player {
    padding: 12px;

    &__sidebar {
      display: none;
    }

    &__dashboard {
      grid-template-columns: repeat(2, 1fr);
    }

    &__main {
      padding: 16px;
    }

    &__cover-wrap {
      width: 150px;
      height: 150px;
    }

    &__volume-slider {
      width: 80px;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .music-player {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__cover-wrap {
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.3);
    }

    &__playlist-item--active {
      background: var(--el-color-primary-light-9);
    }
  }
}
</style>
