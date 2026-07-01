<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Plus, Delete, Edit, CopyDocument, Document
} from '@element-plus/icons-vue';
import { useNoteStore } from '@/store/note.js';
import MarkdownEditor from '@/components/MarkdownEditor.vue';

// ========== Note Store 相关 ==========
const noteStore = useNoteStore();

// ========== 模板对话框相关 ==========
const dialogVisible = ref(false);
const isEditing = ref(false);
const editId = ref(null);
const templateForm = reactive({
  name: '',
  content: '',
  description: '',
  category: 'general'
});
const editorData = reactive({
  text: '',
  uploading: false
});

const categoryOptions = [
  { label: '通用', value: 'general' },
  { label: '技术', value: 'tech' },
  { label: '学习', value: 'study' },
  { label: '日记', value: 'diary' },
  { label: '其他', value: 'other' }
];

// ========== 模板操作方法 ==========
const openCreateDialog = () => {
  isEditing.value = false;
  editId.value = null;
  templateForm.name = '';
  templateForm.content = '';
  templateForm.description = '';
  templateForm.category = 'general';
  editorData.text = '';
  dialogVisible.value = true;
};

const openEditDialog = (template) => {
  isEditing.value = true;
  editId.value = template.id;
  templateForm.name = template.name;
  templateForm.content = template.content;
  templateForm.description = template.description || '';
  templateForm.category = template.category || 'general';
  editorData.text = template.content || '';
  dialogVisible.value = true;
};

const handleSave = () => {
  if (!templateForm.name.trim()) {
    ElMessage.warning('请输入模板名称');
    return;
  }
  const data = {
    name: templateForm.name.trim(),
    content: editorData.text,
    description: templateForm.description.trim(),
    category: templateForm.category
  };
  if (isEditing.value && editId.value) {
    data.id = editId.value;
    noteStore.updateTemplate(data).then(() => {
      dialogVisible.value = false;
    });
  } else {
    noteStore.createTemplate(data).then(() => {
      dialogVisible.value = false;
    });
  }
};

const handleDelete = (id) => {
  ElMessageBox.confirm(
    '确定要删除这个模板吗？删除后无法恢复。',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    noteStore.deleteTemplate(id);
  }).catch(() => {});
};

const handleUseTemplate = (template) => {
  // 使用模板创建新笔记（后续可扩展跳转到笔记编辑页）
  ElMessage.success(`已应用模板「${template.name}」`);
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  noteStore.fetchTemplates();
});
</script>

<template>
  <div class="note-template">
    <!-- 顶部工具栏 -->
    <div class="note-template__toolbar">
      <div class="note-template__header">
        <h2 class="note-template__title">笔记模板</h2>
        <span class="note-template__count">共 {{ noteStore.templateCount }} 个模板</span>
      </div>
      <div class="note-template__actions">
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">
          创建模板
        </el-button>
        <el-button :icon="Document" @click="noteStore.fetchTemplates">
          刷新
        </el-button>
      </div>
    </div>

    <!-- 模板卡片网格 -->
    <div class="note-template__grid" v-loading="noteStore.loading">
      <div v-if="noteStore.templates.length === 0" class="note-template__empty">
        <el-empty description="暂无模板" />
      </div>

      <div
        v-for="template in noteStore.templates"
        :key="template.id"
        class="note-template__card"
      >
        <div class="note-template__card-header">
          <div class="note-template__card-category">
            <el-tag size="small" effect="plain">
              {{ categoryOptions.find(c => c.value === template.category)?.label || '通用' }}
            </el-tag>
          </div>
          <div class="note-template__card-actions">
            <el-tooltip content="编辑" placement="top">
              <el-button
                text
                size="small"
                :icon="Edit"
                @click="openEditDialog(template)"
              />
            </el-tooltip>
            <el-tooltip content="复制" placement="top">
              <el-button text size="small" :icon="CopyDocument" />
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button
                text
                size="small"
                type="danger"
                :icon="Delete"
                @click="handleDelete(template.id)"
              />
            </el-tooltip>
          </div>
        </div>

        <div class="note-template__card-body">
          <h3 class="note-template__card-title">{{ template.name }}</h3>
          <p class="note-template__card-desc">
            {{ template.description || '暂无描述' }}
          </p>
        </div>

        <div class="note-template__card-footer">
          <el-button
            type="primary"
            size="small"
            plain
            @click="handleUseTemplate(template)"
          >
            使用模板
          </el-button>
        </div>
      </div>
    </div>

    <!-- 创建/编辑模板对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑模板' : '创建模板'"
      width="700px"
      top="5vh"
    >
      <el-form :model="templateForm" label-width="80px">
        <el-form-item label="模板名称" required>
          <el-input
            v-model="templateForm.name"
            placeholder="请输入模板名称"
            maxlength="50"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="templateForm.category">
            <el-option
              v-for="opt in categoryOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="templateForm.description"
            type="textarea"
            :rows="2"
            placeholder="简要描述模板用途"
            maxlength="200"
          />
        </el-form-item>
        <el-form-item label="内容">
          <div class="note-template__dialog-editor">
            <MarkdownEditor :editors="editorData" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="less">
.note-template {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;

  // 顶部工具栏
  &__toolbar {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 12px;
  }

  &__header {
    display: flex;
    align-items: baseline;
    gap: 12px;
  }

  &__title {
    margin: 0;
    font-size: 22px;
    color: var(--el-text-color-primary);
  }

  &__count {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  &__actions {
    display: flex;
    gap: 12px;
  }

  // 卡片网格
  &__grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
    min-height: 200px;
  }

  &__empty {
    grid-column: 1 / -1;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }

  &__card {
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
    background: var(--el-bg-color);
    display: flex;
    flex-direction: column;
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    }
  }

  &__card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px 0;
  }

  &__card-actions {
    display: flex;
    gap: 2px;
    opacity: 0;
    transition: opacity 0.2s;

    .note-template__card:hover & {
      opacity: 1;
    }
  }

  &__card-body {
    flex: 1;
    padding: 12px 16px;
  }

  &__card-title {
    margin: 0 0 8px;
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__card-desc {
    margin: 0;
    font-size: 13px;
    color: var(--el-text-color-secondary);
    line-height: 1.5;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  &__card-footer {
    padding: 8px 16px 12px;
    border-top: 1px solid var(--el-border-color-lighter);
    display: flex;
    justify-content: flex-end;
  }

  // 对话框编辑器
  &__dialog-editor {
    height: 350px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .note-template {
    padding: 12px;

    &__toolbar {
      flex-direction: column;
    }

    &__actions {
      width: 100%;
      flex-direction: column;
    }

    &__grid {
      grid-template-columns: 1fr;
    }

    &__card-actions {
      opacity: 1;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .note-template {
    &__card:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
