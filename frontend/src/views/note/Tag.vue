<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Search,
  Edit,
  Delete,
  Document,
  Refresh
} from '@element-plus/icons-vue';
import { useNoteStore } from '@/store/note.js';

// ========== Note Store 相关 ==========
const noteStore = useNoteStore();

// ========== 标签相关 ==========
const selectedTagId = ref(null);
const searchKeyword = ref('');

/**
 * 根据笔记数量计算标签大小
 * @param {number} count - 笔记数量
 * @returns {number} 字体大小
 */
const getTagFontSize = (count) => {
  if (!count) return 14;
  if (count >= 10) return 24;
  if (count >= 5) return 20;
  if (count >= 3) return 17;
  return 14;
};

/**
 * 根据笔记数量生成颜色
 * @param {number} count - 笔记数量
 * @param {number} index - 索引
 * @returns {string} 颜色值
 */
const getTagColor = (count, index) => {
  const colors = [
    'var(--el-color-primary)',
    'var(--el-color-success)',
    'var(--el-color-warning)',
    'var(--el-color-danger)',
    'var(--el-color-info)'
  ];
  if (count >= 10) return colors[0];
  if (count >= 5) return colors[1];
  if (count >= 3) return colors[index % colors.length];
  return colors[(index + 2) % colors.length];
};

/**
 * 搜索过滤后的标签
 */
const filteredTags = computed(() => {
  if (!searchKeyword.value) return noteStore.tags;
  const keyword = searchKeyword.value.toLowerCase();
  return noteStore.tags.filter(t => t.name.toLowerCase().includes(keyword));
});

/**
 * 选中的标签信息
 */
const selectedTag = computed(() => {
  if (!selectedTagId.value) return null;
  return noteStore.tags.find(t => t.id === selectedTagId.value) || null;
});

// ========== 标签相关笔记 ==========
const tagNotes = ref([]);

const fetchTagNotes = (tagId) => {
  // 模拟从store获取对应标签的笔记，实际应调用API
  const tag = noteStore.tags.find(t => t.id === tagId);
  if (tag && tag.notes) {
    tagNotes.value = tag.notes;
  } else {
    tagNotes.value = [];
  }
};

// ========== 对话框相关 ==========
const renameDialogVisible = ref(false);
const renameForm = reactive({
  id: null,
  name: ''
});

// ========== 标签操作方法 ==========
const handleTagClick = (tag) => {
  selectedTagId.value = tag.id;
  fetchTagNotes(tag.id);
};

const openRenameDialog = (tag) => {
  renameForm.id = tag.id;
  renameForm.name = tag.name;
  renameDialogVisible.value = true;
};

const handleRename = () => {
  if (!renameForm.name.trim()) {
    ElMessage.warning('请输入标签名称');
    return;
  }
  noteStore.renameTag({
    id: renameForm.id,
    name: renameForm.name.trim()
  }).then(() => {
    renameDialogVisible.value = false;
  });
};

const handleDeleteTag = (id) => {
  ElMessageBox.confirm(
    '确定要删除这个标签吗？删除后相关笔记的标签将被移除。',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    noteStore.deleteTag(id);
    if (selectedTagId.value === id) {
      selectedTagId.value = null;
      tagNotes.value = [];
    }
  }).catch(() => {});
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  noteStore.fetchTags();
});
</script>

<template>
  <div class="note-tag">
    <!-- 顶部工具栏 -->
    <div class="note-tag__toolbar">
      <h2 class="note-tag__title">标签管理</h2>
      <div class="note-tag__actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索标签..."
          :prefix-icon="Search"
          clearable
          class="note-tag__search"
        />
        <el-button :icon="Refresh" @click="noteStore.fetchTags">
          刷新
        </el-button>
      </div>
    </div>

    <div class="note-tag__container">
      <!-- 标签云 -->
      <div class="note-tag__cloud">
        <div v-if="filteredTags.length === 0" class="note-tag__empty">
          <el-empty description="暂无标签" />
        </div>
        <div v-else class="note-tag__cloud-content">
          <div
            v-for="(tag, index) in filteredTags"
            :key="tag.id"
            class="note-tag__cloud-item"
            :class="{ 'note-tag__cloud-item--active': selectedTagId === tag.id }"
            :style="{
              fontSize: getTagFontSize(tag.count) + 'px',
              color: getTagColor(tag.count, index)
            }"
            @click="handleTagClick(tag)"
          >
            <span class="note-tag__cloud-name">{{ tag.name }}</span>
            <span class="note-tag__cloud-count">{{ tag.count || 0 }}</span>
            <div class="note-tag__cloud-actions">
              <el-tooltip content="重命名" placement="top">
                <el-button
                  text
                  size="small"
                  :icon="Edit"
                  @click.stop="openRenameDialog(tag)"
                />
              </el-tooltip>
              <el-tooltip content="删除" placement="top">
                <el-button
                  text
                  size="small"
                  type="danger"
                  :icon="Delete"
                  @click.stop="handleDeleteTag(tag.id)"
                />
              </el-tooltip>
            </div>
          </div>
        </div>
      </div>

      <!-- 标签对应笔记列表 -->
      <div class="note-tag__notes" v-if="selectedTag">
        <div class="note-tag__notes-header">
          <h3 class="note-tag__notes-title">
            标签「{{ selectedTag.name }}」下的笔记
          </h3>
          <span class="note-tag__notes-count">{{ tagNotes.length }} 篇</span>
        </div>
        <el-divider />
        <div v-if="tagNotes.length === 0" class="note-tag__notes-empty">
          <el-empty description="该标签下暂无笔记" :image-size="80" />
        </div>
        <div v-else class="note-tag__notes-list">
          <div
            v-for="note in tagNotes"
            :key="note.id"
            class="note-tag__note-item"
          >
            <el-icon><Document /></el-icon>
            <div class="note-tag__note-info">
              <div class="note-tag__note-title">{{ note.title }}</div>
              <div class="note-tag__note-summary">{{ note.summary || '暂无摘要' }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 重命名对话框 -->
    <el-dialog
      v-model="renameDialogVisible"
      title="重命名标签"
      width="400px"
    >
      <el-form :model="renameForm" label-width="80px">
        <el-form-item label="标签名称" required>
          <el-input
            v-model="renameForm.name"
            placeholder="请输入新标签名称"
            maxlength="20"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRename">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.note-tag {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;

  // 顶部工具栏
  &__toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    flex-wrap: wrap;
    gap: 12px;
  }

  &__title {
    margin: 0;
    font-size: 22px;
    color: var(--el-text-color-primary);
  }

  &__actions {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  &__search {
    width: 220px;
  }

  // 标签云
  &__container {
    display: flex;
    flex-direction: column;
    gap: 24px;
  }

  &__cloud {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
    padding: 24px;
    min-height: 100px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100px;
  }

  &__cloud-content {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    align-items: center;
    justify-content: center;
  }

  &__cloud-item {
    position: relative;
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 6px 12px;
    border: 1px solid transparent;
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-weight: 500;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      background: var(--el-color-primary-light-9);
    }

    &--active {
      border-color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
      box-shadow: 0 0 0 2px var(--el-color-primary-light-7);
    }
  }

  &__cloud-name {
    max-width: 120px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__cloud-count {
    font-size: 12px;
    opacity: 0.7;
    background: var(--el-fill-color);
    padding: 1px 6px;
    border-radius: 10px;
  }

  &__cloud-actions {
    display: none;
    margin-left: 4px;

    .note-tag__cloud-item:hover & {
      display: inline-flex;
    }
  }

  // 标签下笔记列表
  &__notes {
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
    padding: 20px;
  }

  &__notes-header {
    display: flex;
    align-items: baseline;
    gap: 8px;
  }

  &__notes-title {
    margin: 0;
    font-size: 16px;
    color: var(--el-text-color-primary);
  }

  &__notes-count {
    font-size: 13px;
    color: var(--el-text-color-secondary);
  }

  &__notes-empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 150px;
  }

  &__notes-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  &__note-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 12px;
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    transition: all 0.3s ease;
    cursor: pointer;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      background: var(--el-color-primary-light-9);
    }
  }

  &__note-info {
    flex: 1;
    min-width: 0;
  }

  &__note-title {
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-primary);
    margin-bottom: 2px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__note-summary {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .note-tag {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__search {
      width: 100%;
    }

    &__cloud-actions {
      display: inline-flex;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .note-tag {
    &__cloud-item:hover {
      background: var(--el-color-primary-light-9);
    }

    &__note-item:hover {
      background: var(--el-color-primary-light-9);
    }
  }
}
</style>
