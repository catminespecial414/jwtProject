<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import {
  DataAnalysis, Download, VideoPlay, Picture, Folder, Document, Setting,
  ArrowRight, Refresh
} from '@element-plus/icons-vue';
import Card from '@/components/Card.vue';
import { get } from '@/net/index.js';

const router = useRouter();

const stats = ref([
  { icon: Download, label: '下载中心', value: 0, color: '#409EFF', path: '/index/bt-manage' },
  { icon: VideoPlay, label: '媒体中心', value: 0, color: '#67C23A', path: '/index/video' },
  { icon: Picture, label: '图片中心', value: 0, color: '#E6A23C', path: '/index/image-local' },
  { icon: Folder, label: '文件管理', value: 0, color: '#909399', path: '/index/local-file' },
  { icon: Document, label: 'Markdown笔记', value: 0, color: '#F56C6C', path: '/index/note-all' },
  { icon: Setting, label: '系统设置', value: 0, color: '#B37FEB', path: '/index/user-settings' }
]);

const systemInfo = ref({
  storageUsed: 0,
  storageTotal: 100,
  memoryUsage: 0,
  cpuLoad: 0
});

const loading = ref(true);

const fetchDashboardData = () => {
  get('/api/dashboard/summary', (data) => {
    if (data) {
      stats.value.forEach(s => {
        if (data[s.label]) s.value = data[s.label];
      });
      if (data.systemInfo) systemInfo.value = { ...systemInfo.value, ...data.systemInfo };
    }
    loading.value = false;
  }, () => {
    loading.value = false;
  });
};

const navigateTo = (path) => {
  router.push(path);
};

onMounted(() => {
  fetchDashboardData();
});
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <!-- 欢迎横幅 -->
    <div class="dashboard__banner">
      <div class="dashboard__banner-content">
        <h2 class="dashboard__banner-title">欢迎回来</h2>
        <p class="dashboard__banner-desc">这是您的个人控制台，快速访问各功能模块</p>
      </div>
      <el-button :icon="Refresh" circle @click="fetchDashboardData" />
    </div>

    <!-- 统计卡片网格 -->
    <div class="dashboard__stats">
      <div
        v-for="stat in stats"
        :key="stat.label"
        class="dashboard__stat-card"
        :style="{ '--stat-color': stat.color }"
        @click="navigateTo(stat.path)"
      >
        <div class="dashboard__stat-icon">
          <el-icon :size="28"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="dashboard__stat-info">
          <div class="dashboard__stat-value">{{ stat.value }}</div>
          <div class="dashboard__stat-label">{{ stat.label }}</div>
        </div>
        <el-icon class="dashboard__stat-arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 快捷入口 -->
    <Card icon="DataAnalysis" title="快捷入口" introduce="快速访问常用功能">
      <div class="dashboard__quick-links">
        <el-button @click="navigateTo('/index/bt-manage')" :icon="Download" size="large">BT下载</el-button>
        <el-button @click="navigateTo('/index/video')" :icon="VideoPlay" size="large">在线视频</el-button>
        <el-button @click="navigateTo('/index/music')" :icon="Headset" size="large">音乐播放</el-button>
        <el-button @click="navigateTo('/index/note-all')" :icon="Document" size="large">我的笔记</el-button>
        <el-button @click="navigateTo('/index/image-local')" :icon="Picture" size="large">本地图库</el-button>
        <el-button @click="navigateTo('/index/local-file')" :icon="Folder" size="large">文件管理</el-button>
      </div>
    </Card>
  </div>
</template>

<style scoped lang="less">
.dashboard {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 欢迎横幅
  &__banner {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 24px 32px;
    margin-bottom: 24px;
    background: linear-gradient(135deg, var(--el-color-primary-light-9), var(--el-color-success-light-9));
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 12px;
  }

  &__banner-title {
    margin: 0 0 8px 0;
    font-size: 24px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__banner-desc {
    margin: 0;
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  // 统计卡片网格
  &__stats {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 16px;
    margin-bottom: 24px;
  }

  &__stat-card {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 20px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.3s ease;
    position: relative;
    overflow: hidden;

    &:hover {
      border-color: var(--stat-color);
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
      transform: translateY(-2px);

      .dashboard__stat-arrow {
        opacity: 1;
        transform: translateX(0);
      }
    }

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 0;
      width: 4px;
      height: 100%;
      background: var(--stat-color);
      border-radius: 2px;
    }
  }

  &__stat-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    border-radius: 12px;
    background: color-mix(in srgb, var(--stat-color) 12%, transparent);
    color: var(--stat-color);
    flex-shrink: 0;
  }

  &__stat-info {
    flex: 1;
  }

  &__stat-value {
    font-size: 26px;
    font-weight: 700;
    color: var(--el-text-color-primary);
    line-height: 1.2;
  }

  &__stat-label {
    font-size: 14px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }

  &__stat-arrow {
    opacity: 0;
    transform: translateX(-4px);
    transition: all 0.3s ease;
    color: var(--el-text-color-secondary);
    font-size: 16px;
  }

  // 快捷入口
  &__quick-links {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    padding: 8px 0;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .dashboard {
    padding: 12px;

    &__banner {
      padding: 16px 20px;
      flex-direction: column;
      align-items: flex-start;
      gap: 12px;
    }

    &__banner-title {
      font-size: 20px;
    }

    &__stats {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .dashboard {
    &__banner {
      background: linear-gradient(135deg,
        color-mix(in srgb, var(--el-color-primary) 15%, transparent),
        color-mix(in srgb, var(--el-color-success) 15%, transparent));
    }

    &__stat-card:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
