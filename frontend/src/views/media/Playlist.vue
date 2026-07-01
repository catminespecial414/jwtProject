<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Plus, Edit, Delete, Headset, StarFilled
} from '@element-plus/icons-vue';
import { useMediaStore } from '@/store/media.js';

// ========== Media Store 相关 ==========
const mediaStore = useMediaStore();

// ========== 对话框相关 ==========
const dialogVisible = ref(false);
const isEdit = ref(false);
const editId = ref(null);
const form = ref({
  name: '',
  description: '',
  cover: ''
});

const openCreateDialog = () => {
  isEdit.value = false;
  editId.value = null;
  form.value = { name: '', description: '', cover: '' };
  dialogVisible.value = true;
};

const openEditDialog = (playlist) => {
  isEdit.value = true;
  editId.value = playlist.id;
  form.value = {
    name: playlist.name,
    description: playlist.description || '',
    cover: playlist.cover || ''
  };
  dialogVisible.value = true;
};

const submitForm = () => {
  if (!form.value.name.trim()) {
    ElMessage.warning('请输入歌单名称');
    return;
  }
  if (isEdit.value) {
    mediaStore.updatePlaylist(editId.value, form.value);
  } else {
    mediaStore.createPlaylist(form.value);
  }
  dialogVisible.value = false;
};

// ========== 删除相关 ==========
const handleDelete = (playlist) => {
  ElMessageBox.confirm(
    `确定要删除歌单「${playlist.name}」吗？删除后无法恢复。`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    mediaStore.deletePlaylist(playlist.id);
  }).catch(() => {
    // 用户取消操作
  });
};

// ========== 生命周期 ==========
onMounted(() => {
  mediaStore.fetchPlaylists();
});
</script>

<template>
  <div class="playlist">
    <!-- 统计卡片 -->
    <div class="playlist__dashboard">
      <div class="playlist__stat-card">
        <div class="playlist__stat-icon">
          <el-icon><Headset /></el-icon>
        </div>
        <div class="playlist__stat-info">
          <div class="playlist__stat-value">{{ mediaStore.totalPlaylists }}</div>
          <div class="playlist__stat-label">歌单总数</div>
        </div>
      </div>
      <div class="playlist__stat-card">
        <div class="playlist__stat-icon playlist__stat-icon--songs">
          <el-icon><Headset /></el-icon>
        </div>
        <div class="playlist__stat-info">
          <div class="playlist__stat-value">{{ mediaStore.totalMusic }}</div>
          <div class="playlist__stat-label">音乐总数</div>
        </div>
      </div>
    </div>

    <!-- 顶部工具栏 -->
    <div class="playlist__toolbar">
      <div class="playlist__actions">
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">
          创建歌单
        </el-button>
      </div>
    </div>

    <!-- 歌单卡片网格 -->
    <div class="playlist__grid" v-loading="mediaStore.loading">
      <div
        v-if="mediaStore.playlists.length === 0"
        class="playlist__empty"
      >
        <el-empty description="暂无歌单，点击上方按钮创建" />
      </div>
      <template v-else>
        <div
          v-for="playlist in mediaStore.playlists"
          :key="playlist.id"
          class="playlist__card"
        >
          <div class="playlist__card-cover">
            <img
              :src="playlist.cover || '@/assets/default-music.png'"
              :alt="playlist.name"
              class="playlist__card-img"
            />
            <div class="playlist__card-overlay">
              <span class="playlist__card-song-count">
                {{ playlist.songs?.length || 0 }} 首
              </span>
            </div>
          </div>
          <div class="playlist__card-body">
            <h3 class="playlist__card-title" :title="playlist.name">
              {{ playlist.name }}
            </h3>
            <p class="playlist__card-desc" :title="playlist.description">
              {{ playlist.description || '暂无描述' }}
            </p>
            <div class="playlist__card-actions">
              <el-button
                size="small"
                :icon="Edit"
                circle
                @click="openEditDialog(playlist)"
              />
              <el-button
                size="small"
                type="danger"
                :icon="Delete"
                circle
                @click="handleDelete(playlist)"
              />
            </div>
          </div>
        </div>
      </template>
    </div>

    <!-- 创建/编辑歌单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑歌单' : '创建歌单'"
      width="480px"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="歌单名称">
          <el-input
            v-model="form.name"
            placeholder="请输入歌单名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="歌单描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入歌单描述（可选）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="封面链接">
          <el-input
            v-model="form.cover"
            placeholder="请输入封面图片链接（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">
          {{ isEdit ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.playlist {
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

    &--songs {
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

  &__actions {
    display: flex;
    gap: 12px;
    margin-left: auto;
  }

  // 歌单卡片网格
  &__grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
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

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.1);
      transform: translateY(-2px);
    }
  }

  &__card-cover {
    position: relative;
    width: 100%;
    padding-top: 75%;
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
    bottom: 0;
    left: 0;
    right: 0;
    padding: 8px 12px;
    background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
  }

  &__card-song-count {
    color: #fff;
    font-size: 12px;
  }

  &__card-body {
    padding: 12px 16px;
  }

  &__card-title {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__card-desc {
    margin: 6px 0 0;
    font-size: 12px;
    color: var(--el-text-color-secondary);
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__card-actions {
    display: flex;
    gap: 8px;
    margin-top: 12px;
    justify-content: flex-end;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .playlist {
    padding: 12px;

    &__actions {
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
  .playlist {
    &__stat-card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__card:hover {
      box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.4);
    }
  }
}
</style>
