import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { get, post } from '@/net/index.js';
import { ElMessage } from 'element-plus';

export const useNoteStore = defineStore('note', () => {
  // ========== 状态定义 ==========

  /** 笔记列表 */
  const notes = ref([]);

  /** 最近编辑的笔记 */
  const recentNotes = ref([]);

  /** 笔记模板列表 */
  const templates = ref([]);

  /** 标签列表 */
  const tags = ref([]);

  /** 知识库条目 */
  const knowledgeItems = ref([]);

  /** 加载状态 */
  const loading = ref(false);

  // ========== 计算属性 ==========

  /** 笔记总数 */
  const noteCount = computed(() => notes.value.length);

  /** 标签总数 */
  const tagCount = computed(() => tags.value.length);

  /** 模板总数 */
  const templateCount = computed(() => templates.value.length);

  // ========== 笔记相关 Actions ==========

  /**
   * 获取所有笔记
   */
  const fetchNotes = () => {
    loading.value = true;
    get('/api/note/list', (data) => {
      notes.value = data || [];
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 获取最近编辑的笔记
   */
  const fetchRecentNotes = () => {
    get('/api/note/recent', (data) => {
      recentNotes.value = data || [];
    });
  };

  /**
   * 创建笔记
   * @param {Object} noteData - 笔记数据
   * @param {string} noteData.title - 标题
   * @param {string} noteData.content - 内容
   */
  const createNote = (noteData) => {
    return new Promise((resolve, reject) => {
      post('/api/note/create', noteData, (data) => {
        ElMessage.success('笔记创建成功');
        fetchNotes();
        resolve(data);
      }, (msg) => {
        ElMessage.error('创建笔记失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 更新笔记
   * @param {Object} noteData - 笔记数据
   */
  const updateNote = (noteData) => {
    return new Promise((resolve, reject) => {
      post('/api/note/update', noteData, (data) => {
        ElMessage.success('笔记更新成功');
        fetchNotes();
        resolve(data);
      }, (msg) => {
        ElMessage.error('更新笔记失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 删除笔记
   * @param {number} id - 笔记ID
   */
  const deleteNote = (id) => {
    return new Promise((resolve, reject) => {
      post('/api/note/delete', { id }, () => {
        ElMessage.success('笔记删除成功');
        fetchNotes();
        resolve();
      }, (msg) => {
        ElMessage.error('删除笔记失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  // ========== 标签相关 Actions ==========

  /**
   * 获取所有标签
   */
  const fetchTags = () => {
    get('/api/note/tags', (data) => {
      tags.value = data || [];
    });
  };

  /**
   * 重命名标签
   * @param {Object} tagData - 标签数据
   * @param {number} tagData.id - 标签ID
   * @param {string} tagData.name - 新标签名
   */
  const renameTag = (tagData) => {
    return new Promise((resolve, reject) => {
      post('/api/note/tag/rename', tagData, () => {
        ElMessage.success('标签重命名成功');
        fetchTags();
        resolve();
      }, (msg) => {
        ElMessage.error('重命名失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 删除标签
   * @param {number} id - 标签ID
   */
  const deleteTag = (id) => {
    return new Promise((resolve, reject) => {
      post('/api/note/tag/delete', { id }, () => {
        ElMessage.success('标签删除成功');
        fetchTags();
        resolve();
      }, (msg) => {
        ElMessage.error('删除标签失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  // ========== 模板相关 Actions ==========

  /**
   * 获取所有模板
   */
  const fetchTemplates = () => {
    get('/api/note/templates', (data) => {
      templates.value = data || [];
    });
  };

  /**
   * 创建模板
   * @param {Object} templateData - 模板数据
   */
  const createTemplate = (templateData) => {
    return new Promise((resolve, reject) => {
      post('/api/note/template/create', templateData, (data) => {
        ElMessage.success('模板创建成功');
        fetchTemplates();
        resolve(data);
      }, (msg) => {
        ElMessage.error('创建模板失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 更新模板
   * @param {Object} templateData - 模板数据
   */
  const updateTemplate = (templateData) => {
    return new Promise((resolve, reject) => {
      post('/api/note/template/update', templateData, () => {
        ElMessage.success('模板更新成功');
        fetchTemplates();
        resolve();
      }, (msg) => {
        ElMessage.error('更新模板失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 删除模板
   * @param {number} id - 模板ID
   */
  const deleteTemplate = (id) => {
    return new Promise((resolve, reject) => {
      post('/api/note/template/delete', { id }, () => {
        ElMessage.success('模板删除成功');
        fetchTemplates();
        resolve();
      }, (msg) => {
        ElMessage.error('删除模板失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  // ========== 知识库相关 Actions ==========

  /**
   * 获取知识库条目
   */
  const fetchKnowledgeItems = () => {
    loading.value = true;
    get('/api/note/knowledge', (data) => {
      knowledgeItems.value = data || [];
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 创建知识库条目
   * @param {Object} item - 条目数据
   */
  const createKnowledgeItem = (item) => {
    return new Promise((resolve, reject) => {
      post('/api/note/knowledge/create', item, (data) => {
        ElMessage.success('条目创建成功');
        fetchKnowledgeItems();
        resolve(data);
      }, (msg) => {
        ElMessage.error('创建条目失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 更新知识库条目
   * @param {Object} item - 条目数据
   */
  const updateKnowledgeItem = (item) => {
    return new Promise((resolve, reject) => {
      post('/api/note/knowledge/update', item, () => {
        ElMessage.success('条目更新成功');
        fetchKnowledgeItems();
        resolve();
      }, (msg) => {
        ElMessage.error('更新条目失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 删除知识库条目
   * @param {number} id - 条目ID
   */
  const deleteKnowledgeItem = (id) => {
    return new Promise((resolve, reject) => {
      post('/api/note/knowledge/delete', { id }, () => {
        ElMessage.success('条目删除成功');
        fetchKnowledgeItems();
        resolve();
      }, (msg) => {
        ElMessage.error('删除条目失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  return {
    // 状态
    notes,
    recentNotes,
    templates,
    tags,
    knowledgeItems,
    loading,

    // 计算属性
    noteCount,
    tagCount,
    templateCount,

    // 笔记 Actions
    fetchNotes,
    fetchRecentNotes,
    createNote,
    updateNote,
    deleteNote,

    // 标签 Actions
    fetchTags,
    renameTag,
    deleteTag,

    // 模板 Actions
    fetchTemplates,
    createTemplate,
    updateTemplate,
    deleteTemplate,

    // 知识库 Actions
    fetchKnowledgeItems,
    createKnowledgeItem,
    updateKnowledgeItem,
    deleteKnowledgeItem
  };
});
