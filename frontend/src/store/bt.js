/**
 * BT种子管理状态管理模块
 * @module store/bt
 * @description 使用 Pinia 管理 BT 种子相关的全局状态
 */
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import {
  apiBtList,
  apiBtAdd,
  apiBtDelete,
  apiBtPause,
  apiBtResume,
  apiBtBatchDelete,
  apiBtBatchPause,
  apiBtBatchResume,
  apiBtStatus
} from '@/net/api/bt.js';
import { ElMessage } from 'element-plus';

export const useBtStore = defineStore('bt', () => {
  // ========== 状态定义 ==========
  
  /** 种子列表数据 */
  const torrents = ref([]);
  
  /** 加载状态标识 */
  const loading = ref(false);
  
  /** 搜索关键词 */
  const searchKeyword = ref('');
  
  /** 当前选中的分类 */
  const selectedCategory = ref('all');
  
  /** 当前筛选的状态 */
  const filterState = ref('all');
  
  /** 轮询定时器ID */
  const pollTimer = ref(null);
  
  /** 轮询间隔时间（毫秒） */
  const pollInterval = ref(30000);
  
  /** BT服务器连接状态 */
  const btServerConnected = ref(true);
  
  /** 最后一次连接检查时间 */
  const lastStatusCheck = ref(0);

  // ========== 计算属性 ==========
  
  /**
   * 根据搜索关键词、分类和状态筛选后的种子列表
   * @returns {Array} 筛选后的种子列表
   */
  const filteredTorrents = computed(() => {
    let result = torrents.value;
    
    // 按状态筛选
    if (filterState.value !== 'all') {
      result = result.filter(t => t.state === filterState.value);
    }
    
    // 按分类筛选
    if (selectedCategory.value !== 'all') {
      result = result.filter(t => t.category === selectedCategory.value);
    }
    
    // 按关键词搜索
    if (searchKeyword.value) {
      const keyword = searchKeyword.value.toLowerCase();
      result = result.filter(t => 
        t.name.toLowerCase().includes(keyword)
      );
    }
    
    return result;
  });
  
  /**
   * 统计信息：总种子数
   * @returns {number} 总种子数
   */
  const totalCount = computed(() => torrents.value.length);
  
  /**
   * 统计信息：下载中的种子数
   * @returns {number} 下载中的种子数
   */
  const downloadingCount = computed(() => 
    torrents.value.filter(t => t.state === 'downloading').length
  );
  
  /**
   * 统计信息：已完成的种子数
   * @returns {number} 已完成的种子数
   */
  const completedCount = computed(() => 
    torrents.value.filter(t => t.state === 'completed').length
  );
  
  /**
   * 统计信息：暂停的种子数
   * @returns {number} 暂停的种子数
   */
  const pausedCount = computed(() => 
    torrents.value.filter(t => t.state === 'paused').length
  );

  // ========== Actions ==========
  
  /**
   * 检查BT服务器连接状态
   * @description 检查BT服务器是否可连接
   * @returns {Promise<boolean>} 连接状态
   */
  const checkBtServer = () => {
    const now = Date.now();
    if (now - lastStatusCheck.value < 5000) {
      return Promise.resolve(btServerConnected.value);
    }
    
    return new Promise((resolve) => {
      apiBtStatus(
        (connected) => {
          btServerConnected.value = connected;
          lastStatusCheck.value = now;
          resolve(connected);
          if (!connected) {
            ElMessage.warning('BT服务器连接失败，请检查服务是否正常运行');
          }
        },
        () => {
          btServerConnected.value = false;
          lastStatusCheck.value = now;
          resolve(false);
          ElMessage.error('无法连接到BT服务器');
        }
      );
    });
  };
  
  /**
   * 获取种子列表
   * @description 从后端 API 获取最新的种子列表数据
   * @returns {Promise<void>}
   */
  const fetchTorrents = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      apiBtList(
        (data) => {
          torrents.value = data || [];
          btServerConnected.value = true;
          loading.value = false;
          resolve(data);
        },
        (msg) => {
          btServerConnected.value = false;
          loading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 添加种子
   * @description 添加新的 BT 种子到下载列表
   * @param {Object} data - 种子数据
   * @param {string} data.name - 种子名称
   * @param {string} data.magnetUri - 磁力链接
   * @returns {Promise<void>}
   */
  const addTorrent = (data) => {
    if (!btServerConnected.value) {
      return Promise.reject(new Error('BT服务器未连接'));
    }
    
    return new Promise((resolve, reject) => {
      apiBtAdd(
        data,
        (result) => {
          ElMessage.success('种子添加成功');
          fetchTorrents();
          resolve(result);
        },
        (msg) => {
          if (msg.includes('连接失败')) {
            btServerConnected.value = false;
          }
          ElMessage.error('添加种子失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 删除种子
   * @description 从下载列表中删除指定的种子
   * @param {string} hash - 种子的唯一哈希值
   * @returns {Promise<void>}
   */
  const deleteTorrent = (hash) => {
    if (!btServerConnected.value) {
      return Promise.reject(new Error('BT服务器未连接'));
    }
    
    return new Promise((resolve, reject) => {
      apiBtDelete(
        hash,
        () => {
          ElMessage.success('种子删除成功');
          fetchTorrents();
          resolve();
        },
        (msg) => {
          if (msg.includes('连接失败')) {
            btServerConnected.value = false;
          }
          ElMessage.error('删除种子失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 暂停种子
   * @description 暂停指定种子的下载
   * @param {string} hash - 种子的唯一哈希值
   * @returns {Promise<void>}
   */
  const pauseTorrent = (hash) => {
    if (!btServerConnected.value) {
      return Promise.reject(new Error('BT服务器未连接'));
    }
    
    return new Promise((resolve, reject) => {
      apiBtPause(
        hash,
        () => {
          ElMessage.success('种子已暂停');
          fetchTorrents();
          resolve();
        },
        (msg) => {
          if (msg.includes('连接失败')) {
            btServerConnected.value = false;
          }
          ElMessage.error('暂停种子失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 恢复种子
   * @description 恢复指定种子的下载
   * @param {string} hash - 种子的唯一哈希值
   * @returns {Promise<void>}
   */
  const resumeTorrent = (hash) => {
    if (!btServerConnected.value) {
      return Promise.reject(new Error('BT服务器未连接'));
    }
    
    return new Promise((resolve, reject) => {
      apiBtResume(
        hash,
        () => {
          ElMessage.success('种子已恢复');
          fetchTorrents();
          resolve();
        },
        (msg) => {
          if (msg.includes('连接失败')) {
            btServerConnected.value = false;
          }
          ElMessage.error('恢复种子失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 批量删除种子
   * @description 批量删除多个种子
   * @param {string[]} hashes - 种子哈希值数组
   * @returns {Promise<void>}
   */
  const batchDeleteTorrents = (hashes) => {
    if (!btServerConnected.value) {
      return Promise.reject(new Error('BT服务器未连接'));
    }
    
    return new Promise((resolve, reject) => {
      apiBtBatchDelete(
        hashes,
        () => {
          ElMessage.success(`成功删除 ${hashes.length} 个种子`);
          fetchTorrents();
          resolve();
        },
        (msg) => {
          if (msg.includes('连接失败')) {
            btServerConnected.value = false;
          }
          ElMessage.error('批量删除失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 批量暂停种子
   * @description 批量暂停多个种子
   * @param {string[]} hashes - 种子哈希值数组
   * @returns {Promise<void>}
   */
  const batchPauseTorrents = (hashes) => {
    if (!btServerConnected.value) {
      return Promise.reject(new Error('BT服务器未连接'));
    }
    
    return new Promise((resolve, reject) => {
      apiBtBatchPause(
        hashes,
        () => {
          ElMessage.success(`成功暂停 ${hashes.length} 个种子`);
          fetchTorrents();
          resolve();
        },
        (msg) => {
          if (msg.includes('连接失败')) {
            btServerConnected.value = false;
          }
          ElMessage.error('批量暂停失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 批量恢复种子
   * @description 批量恢复多个种子
   * @param {string[]} hashes - 种子哈希值数组
   * @returns {Promise<void>}
   */
  const batchResumeTorrents = (hashes) => {
    if (!btServerConnected.value) {
      return Promise.reject(new Error('BT服务器未连接'));
    }
    
    return new Promise((resolve, reject) => {
      apiBtBatchResume(
        hashes,
        () => {
          ElMessage.success(`成功恢复 ${hashes.length} 个种子`);
          fetchTorrents();
          resolve();
        },
        (msg) => {
          if (msg.includes('连接失败')) {
            btServerConnected.value = false;
          }
          ElMessage.error('批量恢复失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };
  
  /**
   * 设置搜索关键词
   * @description 更新搜索关键词，触发列表重新筛选
   * @param {string} keyword - 搜索关键词
   */
  const setSearchKeyword = (keyword) => {
    searchKeyword.value = keyword;
  };
  
  /**
   * 设置分类筛选
   * @description 更新当前选中的分类
   * @param {string} category - 分类名称
   */
  const setSelectedCategory = (category) => {
    selectedCategory.value = category;
  };
  
  /**
   * 设置状态筛选
   * @description 更新当前筛选的状态
   * @param {string} state - 状态名称
   */
  const setFilterState = (state) => {
    filterState.value = state;
  };
  
  /**
   * 启动轮询
   * @description 启动定时轮询，定期更新种子列表
   */
  const startPolling = () => {
    if (pollTimer.value) {
      clearInterval(pollTimer.value);
    }
    pollTimer.value = setInterval(() => {
      fetchTorrents();
    }, pollInterval.value);
  };
  
  /**
   * 停止轮询
   * @description 停止定时轮询
   */
  const stopPolling = () => {
    if (pollTimer.value) {
      clearInterval(pollTimer.value);
      pollTimer.value = null;
    }
  };
  
  /**
   * 重置所有筛选条件
   * @description 清空搜索关键词、分类和状态筛选
   */
  const resetFilters = () => {
    searchKeyword.value = '';
    selectedCategory.value = 'all';
    filterState.value = 'all';
  };
  
  /**
   * 手动重新连接BT服务器
   * @description 主动检查并尝试重新连接BT服务器
   * @returns {Promise<boolean>} 连接状态
   */
  const reconnectBtServer = () => {
    return checkBtServer();
  };

  return {
    // 状态
    torrents,
    loading,
    searchKeyword,
    selectedCategory,
    filterState,
    pollTimer,
    pollInterval,
    btServerConnected,
    
    // 计算属性
    filteredTorrents,
    totalCount,
    downloadingCount,
    completedCount,
    pausedCount,
    
    // Actions
    fetchTorrents,
    addTorrent,
    deleteTorrent,
    pauseTorrent,
    resumeTorrent,
    batchDeleteTorrents,
    batchPauseTorrents,
    batchResumeTorrents,
    setSearchKeyword,
    setSelectedCategory,
    setFilterState,
    startPolling,
    stopPolling,
    resetFilters,
    checkBtServer,
    reconnectBtServer
  };
});