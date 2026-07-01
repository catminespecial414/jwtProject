<script setup>
import { onMounted, computed } from 'vue';
import { ElMessageBox } from 'element-plus';
import { Clock, Edit, Delete, Document } from '@element-plus/icons-vue';
import { useNoteStore } from '@/store/note.js';

// ========== Note Store 相关 ==========
const noteStore = useNoteStore();

// ========== 时间线相关 ==========
/**
 * 按日期分组整理笔记
 * @returns {Array} 按日期分组的笔记数组
 */
const groupedNotes = computed(() => {
  const groups = {};
  const notes = noteStore.recentNotes;

  notes.forEach(note => {
    const date = note.updatedAt
      ? note.updatedAt.substring(0, 10)
      : note.createdAt
        ? note.createdAt.substring(0, 10)
        : '未知日期';

    if (!groups[date]) {
      groups[date] = {
        date,
        items: []
      };
    }
    groups[date].items.push(note);
  });

  // 按日期倒序排列
  return Object.values(groups).sort((a, b) => b.date.localeCompare(a.date));
});

/**
 * 格式化日期显示
 * @param {string} dateStr - 日期字符串
 * @returns {string} 格式化后的日期
 */
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  const now = new Date();
  const diff = now - d;
  const oneDay = 24 * 60 * 60 * 1000;

  if (diff < oneDay) {
    return '今天 ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  } else if (diff < 2 * oneDay) {
    return '昨天 ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  } else {
    return d.toLocaleDateString('zh-CN') + ' ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  }
};

/**
 * 截取摘要
 * @param {string} text - 文本内容
 * @param {number} length - 截取长度
 * @returns {string} 截取后的摘要
 */
const truncateSummary = (text, length = 100) => {
  if (!text) return '暂无内容';
  return text.length > length ? text.substring(0, length) + '...' : text;
};

// ========== 笔记操作方法 ==========
const handleDelete = (id) => {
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
  }).catch(() => {});
};

// ========== 生命周期钩子 ==========
onMounted(() => {
  noteStore.fetchRecentNotes();
});
</script>

<template>
  <div class="note-recent">
    <!-- 页面头部 -->
    <div class="note-recent__header">
      <h2 class="note-recent__title">最近编辑</h2>
      <div class="note-recent__subtitle">
        最近编辑的笔记，按日期分组展示
      </div>
    </div>

    <!-- 时间线列表 -->
    <div class="note-recent__timeline" v-loading="noteStore.loading">
      <div v-if="groupedNotes.length === 0" class="note-recent__empty">
        <el-empty description="暂无最近编辑的笔记" />
      </div>

      <div
        v-for="group in groupedNotes"
        :key="group.date"
        class="note-recent__group"
      >
        <div class="note-recent__date-header">
          <el-icon><Clock /></el-icon>
          <span>{{ group.date }}</span>
          <span class="note-recent__date-count">{{ group.items.length }} 篇</span>
        </div>

        <div class="note-recent__items">
          <div
            v-for="note in group.items"
            :key="note.id"
            class="note-recent__item"
          >
            <div class="note-recent__item-indicator" />
            <div class="note-recent__item-content">
              <div class="note-recent__item-header">
                <span class="note-recent__item-title">{{ note.title }}</span>
                <div class="note-recent__item-actions">
                  <el-tooltip content="编辑" placement="top">
                    <el-button text size="small" :icon="Edit" />
                  </el-tooltip>
                  <el-tooltip content="删除" placement="top">
                    <el-button
                      text
                      size="small"
                      type="danger"
                      :icon="Delete"
                      @click="handleDelete(note.id)"
                    />
                  </el-tooltip>
                </div>
              </div>
              <div class="note-recent__item-summary">
                {{ truncateSummary(note.summary || note.content) }}
              </div>
              <div class="note-recent__item-time">
                <el-icon><Clock /></el-icon>
                <span>{{ formatDate(note.updatedAt || note.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.note-recent {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;

  // 页面头部
  &__header {
    margin-bottom: 24px;
  }

  &__title {
    margin: 0 0 8px;
    font-size: 22px;
    color: var(--el-text-color-primary);
  }

  &__subtitle {
    font-size: 14px;
    color: var(--el-text-color-secondary);
  }

  // 时间线
  &__timeline {
    min-height: 300px;
  }

  &__empty {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
  }

  // 日期分组
  &__group {
    margin-bottom: 24px;
  }

  &__date-header {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    font-size: 15px;
    font-weight: 600;
    color: var(--el-text-color-primary);
    background: var(--el-fill-color-light);
    border-radius: 8px;
    margin-bottom: 12px;
  }

  &__date-count {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    font-weight: 400;
    margin-left: 4px;
  }

  // 笔记条目
  &__items {
    padding-left: 20px;
  }

  &__item {
    display: flex;
    gap: 12px;
    padding: 12px 16px;
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    margin-bottom: 8px;
    background: var(--el-bg-color);
    transition: all 0.3s ease;

    &:hover {
      border-color: var(--el-color-primary-light-5);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    }
  }

  &__item-indicator {
    width: 3px;
    border-radius: 2px;
    background: var(--el-color-primary);
    flex-shrink: 0;
  }

  &__item-content {
    flex: 1;
    min-width: 0;
  }

  &__item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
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

    .note-recent__item:hover & {
      opacity: 1;
    }
  }

  &__item-summary {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    line-height: 1.5;
    margin-bottom: 6px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  &__item-time {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: var(--el-text-color-placeholder);
  }
}

// 响应式适配
@media (max-width: 768px) {
  .note-recent {
    padding: 12px;

    &__items {
      padding-left: 8px;
    }

    &__item-actions {
      opacity: 1;
    }
  }
}

// 暗黑模式适配
:deep(.dark) {
  .note-recent {
    &__item:hover {
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.3);
    }
  }
}
</style>
