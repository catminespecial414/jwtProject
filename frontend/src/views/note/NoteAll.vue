<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Search,
  Plus,
  Delete,
  Edit,
  Document,
  View,
  Clock,
  Star
} from '@element-plus/icons-vue';
import { useNoteStore } from '@/store/note.js';
import MarkdownEditor from '@/components/MarkdownEditor.vue';

// ========== Note Store 相关 ==========
const noteStore = useNoteStore();

// ========== 笔记列表相关 ==========
const searchKeyword = ref('');
const selectedNoteId = ref(null);
const previewMode = ref(true);

const selectedNote = computed(() => {
  return noteStore.notes.find(n => n.id === selectedNoteId.value) || null;
});

const filteredNotes = computed(() => {
  if (!searchKeyword.value) return noteStore.notes;
  const keyword = searchKeyword.value.toLowerCase();
  return noteStore.notes.filter(n =>
    n.title.toLowerCase().includes(keyword) ||
    (n.summary && n.summary.toLowerCase().includes(keyword))
  );
});

// ========== 编辑器相关 ==========
const editorRef = ref(null);
const editorData = reactive({
  text: '',
  uploading: false
});
const editDialogVisible = ref(false);
const editTitle = ref('');
const isEditing = ref(false);

// ========== 笔记操作方法 ==========
const handleSelectNote = (note) => {
  selectedNoteId.value = note.id;
};

const handleCreateNote = () => {
  isEditing.value = false;
  editTitle.value = '';
  editorData.text = '';
  editDialogVisible.value = true;
};

const handleEditNote = (note) => {
  isEditing.value = true;
  selectedNoteId.value = note.id;
  editTitle.value = note.title;
  editorData.text = note.content || '';
  editDialogVisible.value = true;
};

const handleSaveNote = () => {
  if (!editTitle.value.trim()) {
    ElMessage.warning('请输入笔记标题');
    return;
  }
  const noteData = {
    title: editTitle.value.trim(),
    content: editorData.text
  };
  if (isEditing.value && selectedNoteId.value) {
    noteData.id = selectedNoteId.value;
    noteStore.updateNote(noteData).then(() => {
      editDialogVisible.value = false;
    });
  } else {
    noteStore.createNote(noteData).then(() => {
      editDialogVisible.value = false;
    });
  }
};

const handleDeleteNote = (id) => {
  ElMessageBox.confirm(
    '确定要删除这篇笔记吗？删除后无法恢复。',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    noteStore.deleteNote(id);
    if (selectedNoteId.value === id) {
      selectedNoteId.value = null;
    }
  }).catch(() => {});
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  noteStore.fetchNotes();
});
</script>

<template>
  <div class="note-all">
    <!-- 顶部工具栏 -->
    <div class="note-all__toolbar">
      <div class="note-all__search">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索笔记标题或摘要..."
          :prefix-icon="Search"
          clearable
        />
      </div>
      <div class="note-all__actions">
        <el-button type="primary" :icon="Plus" @click="handleCreateNote">
          新建笔记
        </el-button>
        <el-button @click="noteStore.fetchNotes" :icon="Document">
          刷新
        </el-button>
      </div>
    </div>

    <div class="note-all__container">
      <!-- 左侧笔记列表 -->
      <div class="note-all__sidebar">
        <div class="note-all__list" v-loading="noteStore.loading">
          <div v-if="filteredNotes.length === 0" class="note-all__empty">
            <el-empty description="暂无笔记" />
          </div>
          <div
            v-for="note in filteredNotes"
            :key="note.id"
            class="note-all__item"
            :class="{ 'note-all__item--active': selectedNoteId === note.id }"
            @click="handleSelectNote(note)"
          >
            <div class="note-all__item-header">
              <span class="note-all__item-title">{{ note.title }}</span>
              <div class="note-all__item-actions">
                <el-tooltip content="编辑" placement="top">
                  <el-button
                    text
                    size="small"
                    :icon="Edit"
                    @click.stop="handleEditNote(note)"
                  />
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button
                    text
                    size="small"
                    type="danger"
                    :icon="Delete"
                    @click.stop="handleDeleteNote(note.id)"
                  />
                </el-tooltip>
              </div>
            </div>
            <div class="note-all__item-summary">{{ note.summary || '暂无摘要' }}</div>
            <div class="note-all__item-meta">
              <el-icon><Clock /></el-icon>
              <span>{{ note.updatedAt || note.createdAt }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧预览区 -->
      <div class="note-all__content">
        <div v-if="!selectedNote" class="note-all__placeholder">
          <el-empty description="请从左侧选择一篇笔记" />
        </div>
        <div v-else class="note-all__preview">
          <div class="note-all__preview-header">
            <h2 class="note-all__preview-title">{{ selectedNote.title }}</h2>
            <div class="note-all__preview-actions">
              <el-button :icon="View" @click="previewMode = !previewMode">
                {{ previewMode ? '编辑' : '预览' }}
              </el-button>
              <el-button :icon="Edit" @click="handleEditNote(selectedNote)">
                编辑
              </el-button>
            </div>
          </div>
          <el-divider />
          <div class="note-all__preview-body">
            <div v-if="previewMode" class="note-all__markdown">
              {{ selectedNote.content || '暂无内容' }}
            </div>
            <div v-else class="note-all__editor">
              <MarkdownEditor :editors="{ text: selectedNote.content, uploading: false }" />
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建/编辑笔记对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      :title="isEditing ? '编辑笔记' : '新建笔记'"
      width="800px"
      top="5vh"
    >
      <el-form :model="{ title: editTitle }" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="editTitle" placeholder="请输入笔记标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="内容">
          <div class="note-all__dialog-editor">
            <MarkdownEditor :editors="editorData" ref="editorRef" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveNote">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.note-all {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;

  // 顶部工具栏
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

  // 主容器
  &__container {
    display: flex;
    gap: 16px;
    flex: 1;
    min-height: 0;
  }

  // 左侧边栏
  &__sidebar {
    width: 320px;
    flex-shrink: 0;
    overflow-y: auto;
  }

  &__list {
    min-height: 200px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 200px;
  }

  &__item {
    padding: 12px 16px;
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    margin-bottom: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    background: var(--el-bg-color);

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    }

    &--active {
      border-color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }
  }

  &__item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
  }

  &__item-title {
    font-size: 15px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__item-actions {
    display: flex;
    gap: 2px;
    opacity: 0;
    transition: opacity 0.2s;

    .note-all__item:hover & {
      opacity: 1;
    }
  }

  &__item-summary {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    margin-bottom: 4px;
  }

  &__item-meta {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: var(--el-text-color-placeholder);
  }

  // 右侧内容区
  &__content {
    flex: 1;
    min-width: 0;
    overflow-y: auto;
  }

  &__placeholder {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 400px;
  }

  &__preview {
    padding: 20px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
  }

  &__preview-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__preview-title {
    margin: 0;
    font-size: 20px;
    color: var(--el-text-color-primary);
  }

  &__preview-actions {
    display: flex;
    gap: 8px;
  }

  &__preview-body {
    min-height: 300px;
  }

  &__markdown {
    font-size: 15px;
    line-height: 1.8;
    color: var(--el-text-color-primary);
    white-space: pre-wrap;
  }

  &__editor {
    height: 400px;
  }

  // 对话框编辑器
  &__dialog-editor {
    height: 400px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .note-all {
    padding: 12px;
    height: auto;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__search {
      max-width: none;
    }

    &__actions {
      margin-left: 0;
      flex-direction: column;
    }

    &__container {
      flex-direction: column;
    }

    &__sidebar {
      width: 100%;
      max-height: 300px;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .note-all {
    &__item:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }

    &__item--active {
      background: var(--el-color-primary-light-9);
    }
  }
}
</style>
