<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Plus,
  Delete,
  Edit,
  Folder,
  Document,
  FolderOpened,
  FolderAdd
} from '@element-plus/icons-vue';
import { useNoteStore } from '@/store/note.js';

// ========== Note Store 相关 ==========
const noteStore = useNoteStore();

// ========== 目录树相关 ==========
const selectedItemId = ref(null);

/**
 * 构建树形结构数据
 */
const treeData = computed(() => {
  const items = noteStore.knowledgeItems;
  const map = {};
  const roots = [];

  // 先按id建立映射
  items.forEach(item => {
    map[item.id] = {
      ...item,
      children: []
    };
  });

  // 构建树
  items.forEach(item => {
    if (item.parentId && map[item.parentId]) {
      map[item.parentId].children.push(map[item.id]);
    } else {
      roots.push(map[item.id]);
    }
  });

  return roots;
});

/**
 * 获取选中的条目
 */
const selectedItem = computed(() => {
  if (!selectedItemId.value) return null;
  return noteStore.knowledgeItems.find(i => i.id === selectedItemId.value) || null;
});

/**
 * 默认展开所有节点
 */
const defaultExpandedKeys = computed(() => {
  return noteStore.knowledgeItems.map(i => i.id);
});

// ========== 对话框相关 ==========
const dialogVisible = ref(false);
const isEditing = ref(false);
const itemForm = reactive({
  title: '',
  content: '',
  parentId: null
});

// ========== 知识库操作方法 ==========
const handleNodeClick = (data) => {
  selectedItemId.value = data.id;
};

const openCreateDialog = (parentId = null) => {
  isEditing.value = false;
  itemForm.title = '';
  itemForm.content = '';
  itemForm.parentId = parentId;
  dialogVisible.value = true;
};

const openEditDialog = () => {
  if (!selectedItem.value) {
    ElMessage.warning('请先选择一个条目');
    return;
  }
  isEditing.value = true;
  const item = selectedItem.value;
  itemForm.title = item.title;
  itemForm.content = item.content || '';
  itemForm.parentId = item.parentId;
  dialogVisible.value = true;
};

const handleSave = () => {
  if (!itemForm.title.trim()) {
    ElMessage.warning('请输入标题');
    return;
  }
  const data = {
    title: itemForm.title.trim(),
    content: itemForm.content,
    parentId: itemForm.parentId
  };
  if (isEditing.value && selectedItemId.value) {
    data.id = selectedItemId.value;
    noteStore.updateKnowledgeItem(data).then(() => {
      dialogVisible.value = false;
    });
  } else {
    noteStore.createKnowledgeItem(data).then(() => {
      dialogVisible.value = false;
    });
  }
};

const handleDelete = (id) => {
  ElMessageBox.confirm(
    '确定要删除这个条目吗？其子条目也将被一并删除。',
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    noteStore.deleteKnowledgeItem(id);
    if (selectedItemId.value === id) {
      selectedItemId.value = null;
    }
  }).catch(() => {});
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  noteStore.fetchKnowledgeItems();
});
</script>

<template>
  <div class="note-knowledge">
    <!-- 顶部工具栏 -->
    <div class="note-knowledge__toolbar">
      <h2 class="note-knowledge__title">知识库</h2>
      <div class="note-knowledge__actions">
        <el-button type="primary" :icon="Plus" @click="openCreateDialog(null)">
          新建根条目
        </el-button>
        <el-button :icon="Document" @click="noteStore.fetchKnowledgeItems">
          刷新
        </el-button>
      </div>
    </div>

    <div class="note-knowledge__container">
      <!-- 左侧目录树 -->
      <div class="note-knowledge__sidebar" v-loading="noteStore.loading">
        <div v-if="treeData.length === 0" class="note-knowledge__empty">
          <el-empty description="暂无条目" />
        </div>
        <el-tree
          v-else
          :data="treeData"
          :props="{ label: 'title', children: 'children' }"
          node-key="id"
          :default-expanded-keys="defaultExpandedKeys"
          :highlight-current="true"
          @node-click="handleNodeClick"
          class="note-knowledge__tree"
        >
          <template #default="{ node, data }">
            <div class="note-knowledge__tree-node">
              <el-icon>
                <component :is="data.children && data.children.length ? FolderOpened : Document" />
              </el-icon>
              <span class="note-knowledge__tree-label">{{ node.label }}</span>
              <div class="note-knowledge__tree-actions">
                <el-tooltip content="添加子条目" placement="top">
                  <el-button
                    text
                    size="small"
                    :icon="FolderAdd"
                    @click.stop="openCreateDialog(data.id)"
                  />
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button
                    text
                    size="small"
                    type="danger"
                    :icon="Delete"
                    @click.stop="handleDelete(data.id)"
                  />
                </el-tooltip>
              </div>
            </div>
          </template>
        </el-tree>
      </div>

      <!-- 右侧内容区 -->
      <div class="note-knowledge__content">
        <div v-if="!selectedItem" class="note-knowledge__placeholder">
          <el-empty description="请从左侧选择一个条目" />
        </div>
        <div v-else class="note-knowledge__detail">
          <div class="note-knowledge__detail-header">
            <h3 class="note-knowledge__detail-title">{{ selectedItem.title }}</h3>
            <div class="note-knowledge__detail-actions">
              <el-button :icon="Edit" size="small" @click="openEditDialog">
                编辑
              </el-button>
              <el-button
                :icon="Delete"
                size="small"
                type="danger"
                @click="handleDelete(selectedItem.id)"
              >
                删除
              </el-button>
            </div>
          </div>
          <el-divider />
          <div class="note-knowledge__detail-body">
            <div v-if="selectedItem.content" class="note-knowledge__markdown">
              {{ selectedItem.content }}
            </div>
            <div v-else class="note-knowledge__no-content">
              <el-empty description="暂无内容" :image-size="80" />
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 创建/编辑条目对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑条目' : '新建条目'"
      width="600px"
    >
      <el-form :model="itemForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input
            v-model="itemForm.title"
            placeholder="请输入条目标题"
            maxlength="100"
          />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="itemForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入条目内容（支持 Markdown 格式）"
          />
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
.note-knowledge {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;

  // 顶部工具栏
  &__toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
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
    gap: 12px;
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
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    padding: 8px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 200px;
  }

  &__tree {
    background: transparent;
  }

  &__tree-node {
    display: flex;
    align-items: center;
    gap: 6px;
    flex: 1;
    min-width: 0;
  }

  &__tree-label {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-size: 14px;
  }

  &__tree-actions {
    display: flex;
    gap: 2px;
    opacity: 0;
    transition: opacity 0.2s;

    .note-knowledge__tree-node:hover & {
      opacity: 1;
    }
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

  &__detail {
    padding: 20px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
  }

  &__detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__detail-title {
    margin: 0;
    font-size: 18px;
    color: var(--el-text-color-primary);
  }

  &__detail-actions {
    display: flex;
    gap: 8px;
  }

  &__detail-body {
    min-height: 200px;
  }

  &__markdown {
    font-size: 15px;
    line-height: 1.8;
    color: var(--el-text-color-primary);
    white-space: pre-wrap;
  }

  &__no-content {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 200px;
  }
}

// 响应式适配
@media (max-width: 768px) {
  .note-knowledge {
    padding: 12px;
    height: auto;

    &__toolbar {
      flex-direction: column;
      align-items: stretch;
    }

    &__actions {
      flex-direction: column;
    }

    &__container {
      flex-direction: column;
    }

    &__sidebar {
      width: 100%;
      max-height: 300px;
    }

    &__tree-actions {
      opacity: 1;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .note-knowledge {
    &__sidebar {
      border-color: var(--el-border-color-darker);
    }
  }

  // Tree 暗黑适配
  .el-tree {
    --el-tree-node-hover-bg-color: var(--el-fill-color-light);
  }
}
</style>
