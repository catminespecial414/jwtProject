<script setup>
/**
 * 相册管理页面
 * @description 相册卡片网格展示，支持创建相册、添加图片到相册、删除相册
 */
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Plus,
  Delete,
  FolderOpened,
  Picture,
  Edit
} from '@element-plus/icons-vue';
import { useImageStore } from '@/store/image.js';

// ========== Image Store 相关 ==========
const imageStore = useImageStore();

// ========== 创建相册对话框相关 ==========
/** 创建相册对话框是否可见 */
const createDialogVisible = ref(false);

/** 创建相册表单 */
const createForm = ref({
  name: '',
  description: ''
});

/** 表单校验 */
const createFormRules = {
  name: [
    { required: true, message: '请输入相册名称', trigger: 'blur' },
    { min: 1, max: 50, message: '相册名称长度在 1 到 50 个字符', trigger: 'blur' }
  ]
};

/** 表单引用 */
const createFormRef = ref(null);

// ========== 添加图片对话框相关 ==========
/** 添加图片对话框是否可见 */
const addImageDialogVisible = ref(false);

/** 当前操作的目标相册 */
const targetAlbum = ref(null);

/** 可选的图片列表 */
const availableImages = ref([]);

/** 选中的图片ID列表 */
const selectedImageIds = ref([]);

// ========== 计算属性 ==========
/** 相册总数 */
const albumCount = computed(() => imageStore.albums.length);

/** 图片总数 */
const totalImagesCount = computed(() => {
  return imageStore.albums.reduce((sum, album) => sum + (album.imageCount || 0), 0);
});

// ========== 生命周期钩子 ==========
onMounted(() => {
  imageStore.fetchAlbums();
});

// ========== 相册操作方法 ==========
/**
 * 打开创建相册对话框
 */
const openCreateDialog = () => {
  createForm.value = { name: '', description: '' };
  createDialogVisible.value = true;
};

/**
 * 提交创建相册
 */
const submitCreateAlbum = () => {
  createFormRef.value.validate((valid) => {
    if (!valid) return;
    imageStore.createAlbum({
      name: createForm.value.name.trim(),
      description: createForm.value.description.trim()
    }).then(() => {
      createDialogVisible.value = false;
    });
  });
};

/**
 * 删除相册
 * @param {Object} album - 相册对象
 */
const handleDeleteAlbum = (album) => {
  ElMessageBox.confirm(
    `确定要删除相册「${album.name}」吗？删除后相册内的图片不会被删除，但相册关系将丢失。`,
    '确认删除相册',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    imageStore.deleteAlbum(album.id);
  }).catch(() => {
    // 用户取消操作
  });
};

/**
 * 打开添加图片对话框
 * @param {Object} album - 目标相册
 */
const openAddImageDialog = (album) => {
  targetAlbum.value = album;
  selectedImageIds.value = [];
  // 获取可用图片列表
  imageStore.fetchLocalImages().then(() => {
    availableImages.value = imageStore.localImages.filter(
      img => !(album.imageIds || []).includes(img.id)
    );
  });
  addImageDialogVisible.value = true;
};

/**
 * 提交添加图片到相册
 */
const submitAddImages = () => {
  if (selectedImageIds.value.length === 0) {
    ElMessage.warning('请选择要添加的图片');
    return;
  }

  const promises = selectedImageIds.value.map(imageId =>
    imageStore.addImageToAlbum(targetAlbum.value.id, imageId)
  );

  Promise.all(promises).then(() => {
    ElMessage.success(`成功添加 ${selectedImageIds.value.length} 张图片到相册「${targetAlbum.value.name}」`);
    addImageDialogVisible.value = false;
    imageStore.fetchAlbums();
  });
};

/**
 * 格式化日期
 * @param {string|number|Date} date - 日期
 * @returns {string} 格式化后的日期字符串
 */
const formatDate = (date) => {
  if (!date) return '未知';
  const d = new Date(date);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
};
</script>

<template>
  <div class="album-manage">
    <!-- 顶部工具栏 -->
    <div class="album-manage__toolbar">
      <div class="album-manage__toolbar-left">
        <span class="album-manage__title">相册管理</span>
        <span class="album-manage__count">
          共 {{ albumCount }} 个相册，{{ totalImagesCount }} 张图片
        </span>
      </div>
      <div class="album-manage__toolbar-actions">
        <el-button
          type="primary"
          :icon="Plus"
          @click="openCreateDialog"
        >
          创建相册
        </el-button>
        <el-button
          :icon="Picture"
          @click="imageStore.fetchAlbums()"
        >
          刷新
        </el-button>
      </div>
    </div>

    <!-- 相册统计 -->
    <div class="album-manage__stats">
      <div class="album-manage__stat-card">
        <div class="album-manage__stat-icon">
          <el-icon><FolderOpened /></el-icon>
        </div>
        <div class="album-manage__stat-info">
          <div class="album-manage__stat-value">{{ albumCount }}</div>
          <div class="album-manage__stat-label">相册总数</div>
        </div>
      </div>
      <div class="album-manage__stat-card">
        <div class="album-manage__stat-icon album-manage__stat-icon--images">
          <el-icon><Picture /></el-icon>
        </div>
        <div class="album-manage__stat-info">
          <div class="album-manage__stat-value">{{ totalImagesCount }}</div>
          <div class="album-manage__stat-label">图片总数</div>
        </div>
      </div>
    </div>

    <!-- 相册列表 -->
    <div class="album-manage__content" v-loading="imageStore.loading">
      <div
        v-if="imageStore.albums.length === 0 && !imageStore.loading"
        class="album-manage__empty"
      >
        <el-empty description="暂无相册，点击上方按钮创建" />
      </div>

      <div v-else class="album-manage__grid">
        <div
          v-for="album in imageStore.albums"
          :key="album.id"
          class="album-manage__card"
        >
          <div class="album-manage__card-cover">
            <el-image
              :src="album.coverUrl || ''"
              fit="cover"
            >
              <template #error>
                <div class="album-manage__cover-placeholder">
                  <el-icon :size="48"><FolderOpened /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <div class="album-manage__card-body">
            <h3 class="album-manage__card-title" :title="album.name">
              {{ album.name }}
            </h3>
            <p class="album-manage__card-desc" v-if="album.description">
              {{ album.description }}
            </p>
            <div class="album-manage__card-meta">
              <span class="album-manage__card-count">
                <el-icon><Picture /></el-icon>
                {{ album.imageCount || 0 }} 张
              </span>
              <span class="album-manage__card-date">
                {{ formatDate(album.createdAt || album.createTime) }}
              </span>
            </div>
          </div>
          <div class="album-manage__card-actions">
            <el-button
              :icon="Plus"
              size="small"
              @click="openAddImageDialog(album)"
            >
              添加图片
            </el-button>
            <el-button
              :icon="Delete"
              size="small"
              type="danger"
              @click="handleDeleteAlbum(album)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 创建相册对话框 -->
    <el-dialog
      v-model="createDialogVisible"
      title="创建相册"
      width="500px"
    >
      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createFormRules"
        label-width="100px"
      >
        <el-form-item label="相册名称" prop="name">
          <el-input
            v-model="createForm.name"
            placeholder="请输入相册名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="相册描述">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入相册描述（可选）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreateAlbum">确定创建</el-button>
      </template>
    </el-dialog>

    <!-- 添加图片到相册对话框 -->
    <el-dialog
      v-model="addImageDialogVisible"
      :title="`添加图片到「${targetAlbum?.name || ''}」`"
      width="600px"
    >
      <div class="album-manage__add-images">
        <div
          v-if="availableImages.length === 0"
          class="album-manage__add-empty"
        >
          <el-empty description="没有可添加的图片" />
        </div>
        <div v-else class="album-manage__image-select-grid">
          <div
            v-for="img in availableImages"
            :key="img.id"
            class="album-manage__image-select-item"
            :class="{ 'is-selected': selectedImageIds.includes(img.id) }"
            @click="() => {
              const idx = selectedImageIds.indexOf(img.id);
              if (idx >= 0) {
                selectedImageIds.splice(idx, 1);
              } else {
                selectedImageIds.push(img.id);
              }
            }"
          >
            <el-image
              :src="img.thumbnailUrl || img.url"
              fit="cover"
            >
              <template #error>
                <div class="album-manage__img-error">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="album-manage__image-select-check" v-if="selectedImageIds.includes(img.id)">
              <el-icon><Plus /></el-icon>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="addImageDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          @click="submitAddImages"
          :disabled="selectedImageIds.length === 0"
        >
          添加（{{ selectedImageIds.length }}）
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.album-manage {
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

  // 统计卡片
  &__stats {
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

    &--images {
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

  // 相册卡片网格
  &__grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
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
    }
  }

  &__card-cover {
    width: 100%;
    height: 160px;
    overflow: hidden;
    background: var(--el-fill-color-light);

    .el-image {
      width: 100%;
      height: 100%;
    }
  }

  &__cover-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    color: var(--el-text-color-placeholder);
  }

  &__card-body {
    padding: 16px;
  }

  &__card-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    margin: 0 0 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__card-desc {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    margin: 0 0 12px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  &__card-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }

  &__card-count {
    display: flex;
    align-items: center;
    gap: 4px;
  }

  &__card-actions {
    display: flex;
    gap: 8px;
    padding: 12px 16px;
    border-top: 1px solid var(--el-border-color-lighter);
  }

  // 添加图片对话框
  &__add-images {
    max-height: 400px;
    overflow-y: auto;
  }

  &__add-empty {
    display: flex;
    justify-content: center;
    padding: 40px 0;
  }

  &__image-select-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 12px;
  }

  &__image-select-item {
    position: relative;
    aspect-ratio: 1;
    border: 2px solid var(--el-border-color-lighter);
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.2s ease;

    .el-image {
      width: 100%;
      height: 100%;
    }

    &:hover {
      border-color: var(--el-color-primary-light-5);
    }

    &.is-selected {
      border-color: var(--el-color-primary);
    }
  }

  &__image-select-check {
    position: absolute;
    top: 4px;
    right: 4px;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    background: var(--el-color-primary);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    transform: rotate(45deg);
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
}

// 响应式适配
@media (max-width: 768px) {
  .album-manage {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__grid {
      grid-template-columns: 1fr;
    }

    &__stats {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .album-manage {
    &__stat-card:hover,
    &__card:hover {
      box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
