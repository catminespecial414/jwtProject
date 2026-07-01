/**
 * 下载中心状态管理模块
 * @module store/download
 * @description 使用 Pinia 管理下载中心相关的全局状态
 */
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { get, post } from '@/net/index.js';
import { ElMessage } from 'element-plus';

export const useDownloadStore = defineStore('download', () => {
  // ========== 状态定义 ==========

  /** Magnet链接列表 */
  const magnetLinks = ref([]);

  /** 下载历史记录 */
  const history = ref([]);

  /** 做种任务列表 */
  const seedTasks = ref([]);

  /** 上传队列 */
  const uploadQueue = ref([]);

  /** 局域网设备列表 */
  const localDevices = ref([]);

  /** 局域网传输任务列表 */
  const localTransfers = ref([]);

  /** 加载状态标识 */
  const loading = ref(false);

  /** 上传进度 */
  const uploadProgress = ref(0);

  /** 当前上传文件名 */
  const currentUploadFile = ref('');

  /** 当前传输中的文件 */
  const currentTransferFile = ref('');

  /** 传输进度 */
  const transferProgress = ref(0);

  // ========== 计算属性 ==========

  /**
   * 已完成的下载历史
   * @returns {Array} 状态为 completed 的历史记录
   */
  const completedHistory = computed(() =>
    history.value.filter(item => item.status === 'completed')
  );

  /**
   * 失败的下载历史
   * @returns {Array} 状态为 failed 的历史记录
   */
  const failedHistory = computed(() =>
    history.value.filter(item => item.status === 'failed')
  );

  /**
   * 做种统计信息
   * @returns {{ seedingCount: number, uploadTotal: string, shareRatio: number }}
   */
  const seedStats = computed(() => {
    const seedingCount = seedTasks.value.filter(t => t.status === 'seeding').length;
    const uploadTotal = seedTasks.value.reduce((sum, t) => sum + (t.uploaded || 0), 0);
    const downloadTotal = seedTasks.value.reduce((sum, t) => sum + (t.downloaded || 0), 0);
    const shareRatio = downloadTotal > 0 ? (uploadTotal / downloadTotal) : 0;
    return {
      seedingCount,
      uploadTotal: formatSize(uploadTotal),
      shareRatio: Math.round(shareRatio * 100) / 100
    };
  });

  // ========== 工具函数 ==========

  /**
   * 格式化文件大小
   * @param {number} bytes - 字节数
   * @returns {string} 格式化后的大小字符串
   */
  const formatSize = (bytes) => {
    if (!bytes) return '0 B';
    const units = ['B', 'KB', 'MB', 'GB', 'TB'];
    let i = 0;
    let size = bytes;
    while (size >= 1024 && i < units.length - 1) {
      size /= 1024;
      i++;
    }
    return size.toFixed(2) + ' ' + units[i];
  };

  // ========== Actions - Magnet链接 ==========

  /**
   * 获取Magnet链接列表
   * @returns {Promise<void>}
   */
  const fetchMagnetLinks = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      get('/api/download/magnets',
        (data) => {
          magnetLinks.value = data || [];
          loading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取Magnet列表失败: ' + msg);
          loading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 解析Magnet链接
   * @param {string} magnetUri - Magnet链接
   * @returns {Promise<Object>} 解析后的种子信息
   */
  const parseMagnet = (magnetUri) => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      post('/api/download/parse-magnet', { magnetUri },
        (data) => {
          loading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('解析Magnet链接失败: ' + msg);
          loading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 添加Magnet下载
   * @param {Object} data - 下载任务数据
   * @returns {Promise<void>}
   */
  const addMagnetDownload = (data) => {
    return new Promise((resolve, reject) => {
      post('/api/download/add-magnet', data,
        () => {
          ElMessage.success('添加下载任务成功');
          fetchMagnetLinks();
          resolve();
        },
        (msg) => {
          ElMessage.error('添加下载任务失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除Magnet链接
   * @param {string} hash - Magnet哈希值
   * @returns {Promise<void>}
   */
  const deleteMagnet = (hash) => {
    return new Promise((resolve, reject) => {
      post('/api/download/delete-magnet', { hash },
        () => {
          ElMessage.success('删除成功');
          fetchMagnetLinks();
          resolve();
        },
        (msg) => {
          ElMessage.error('删除失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== Actions - 下载历史 ==========

  /**
   * 获取下载历史
   * @param {Object} params - 筛选参数
   * @returns {Promise<void>}
   */
  const fetchHistory = (params = {}) => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      get('/api/download/history', (data) => {
        history.value = data || [];
        loading.value = false;
        resolve(data);
      },
      (msg) => {
        ElMessage.error('获取下载历史失败: ' + msg);
        loading.value = false;
        reject(new Error(msg));
      }, params);
    });
  };

  /**
   * 删除历史记录
   * @param {number|string} id - 历史记录ID
   * @returns {Promise<void>}
   */
  const deleteHistory = (id) => {
    return new Promise((resolve, reject) => {
      post('/api/download/delete-history', { id },
        () => {
          ElMessage.success('删除记录成功');
          fetchHistory();
          resolve();
        },
        (msg) => {
          ElMessage.error('删除记录失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 清空历史记录
   * @returns {Promise<void>}
   */
  const clearHistory = () => {
    return new Promise((resolve, reject) => {
      post('/api/download/clear-history', {},
        () => {
          ElMessage.success('历史记录已清空');
          history.value = [];
          resolve();
        },
        (msg) => {
          ElMessage.error('清空历史记录失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== Actions - 做种任务 ==========

  /**
   * 获取做种任务列表
   * @returns {Promise<void>}
   */
  const fetchSeedTasks = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      get('/api/download/seed-tasks', (data) => {
        seedTasks.value = data || [];
        loading.value = false;
        resolve(data);
      },
      (msg) => {
        ElMessage.error('获取做种任务失败: ' + msg);
        loading.value = false;
        reject(new Error(msg));
      });
    });
  };

  /**
   * 暂停做种
   * @param {string} hash - 种子哈希值
   * @returns {Promise<void>}
   */
  const pauseSeed = (hash) => {
    return new Promise((resolve, reject) => {
      post('/api/download/pause-seed', { hash },
        () => {
          ElMessage.success('已暂停做种');
          fetchSeedTasks();
          resolve();
        },
        (msg) => {
          ElMessage.error('暂停做种失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 恢复做种
   * @param {string} hash - 种子哈希值
   * @returns {Promise<void>}
   */
  const resumeSeed = (hash) => {
    return new Promise((resolve, reject) => {
      post('/api/download/resume-seed', { hash },
        () => {
          ElMessage.success('已恢复做种');
          fetchSeedTasks();
          resolve();
        },
        (msg) => {
          ElMessage.error('恢复做种失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除做种任务
   * @param {string} hash - 种子哈希值
   * @returns {Promise<void>}
   */
  const deleteSeedTask = (hash) => {
    return new Promise((resolve, reject) => {
      post('/api/download/delete-seed', { hash },
        () => {
          ElMessage.success('做种任务已删除');
          fetchSeedTasks();
          resolve();
        },
        (msg) => {
          ElMessage.error('删除做种任务失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== Actions - 文件上传 ==========

  /**
   * 添加上传任务
   * @param {Object} file - 文件对象
   * @returns {Promise<void>}
   */
  const addUpload = (file) => {
    return new Promise((resolve, reject) => {
      const formData = new FormData();
      formData.append('file', file);
      uploadQueue.value.push({
        name: file.name,
        size: file.size,
        progress: 0,
        status: 'pending'
      });
      currentUploadFile.value = file.name;
      uploadProgress.value = 0;

      // 使用 XMLHttpRequest 监控上传进度
      const xhr = new XMLHttpRequest();
      xhr.upload.onprogress = (e) => {
        if (e.total > 0) {
          const percent = Math.round((e.loaded / e.total) * 100);
          uploadProgress.value = percent;
          const item = uploadQueue.value.find(item => item.name === file.name);
          if (item) item.progress = percent;
        }
      };
      xhr.onload = () => {
        if (xhr.status === 200) {
          const item = uploadQueue.value.find(item => item.name === file.name);
          if (item) item.status = 'completed';
          ElMessage.success('文件上传成功: ' + file.name);
          resolve();
        } else {
          const item = uploadQueue.value.find(item => item.name === file.name);
          if (item) item.status = 'failed';
          ElMessage.error('文件上传失败');
          reject(new Error('Upload failed'));
        }
      };
      xhr.onerror = () => {
        const item = uploadQueue.value.find(item => item.name === file.name);
        if (item) item.status = 'failed';
        ElMessage.error('文件上传失败');
        reject(new Error('Upload error'));
      };
      xhr.open('POST', '/api/download/upload');
      xhr.send(formData);
    });
  };

  /**
   * 移除上传队列中的文件
   * @param {string} fileName - 文件名
   */
  const removeFromUploadQueue = (fileName) => {
    uploadQueue.value = uploadQueue.value.filter(item => item.name !== fileName);
  };

  /**
   * 清空上传队列
   */
  const clearUploadQueue = () => {
    uploadQueue.value = [];
    uploadProgress.value = 0;
    currentUploadFile.value = '';
  };

  // ========== Actions - 局域网传输 ==========

  /**
   * 扫描局域网设备
   * @returns {Promise<void>}
   */
  const scanLocalDevices = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      get('/api/download/local-devices', (data) => {
        localDevices.value = data || [];
        loading.value = false;
        resolve(data);
      },
      (msg) => {
        ElMessage.error('扫描局域网设备失败: ' + msg);
        loading.value = false;
        reject(new Error(msg));
      });
    });
  };

  /**
   * 发送文件到局域网设备
   * @param {Object} device - 目标设备
   * @param {File} file - 要发送的文件
   * @returns {Promise<void>}
   */
  const sendToDevice = (device, file) => {
    return new Promise((resolve, reject) => {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('deviceId', device.id);
      currentTransferFile.value = file.name;
      transferProgress.value = 0;
      localTransfers.value.push({
        deviceName: device.name,
        fileName: file.name,
        progress: 0,
        status: 'sending',
        type: 'send'
      });

      const xhr = new XMLHttpRequest();
      xhr.upload.onprogress = (e) => {
        if (e.total > 0) {
          const percent = Math.round((e.loaded / e.total) * 100);
          transferProgress.value = percent;
          const item = localTransfers.value.find(
            t => t.fileName === file.name && t.type === 'send'
          );
          if (item) item.progress = percent;
        }
      };
      xhr.onload = () => {
        if (xhr.status === 200) {
          const item = localTransfers.value.find(
            t => t.fileName === file.name && t.type === 'send'
          );
          if (item) item.status = 'completed';
          ElMessage.success('文件已发送到 ' + device.name);
          resolve();
        } else {
          const item = localTransfers.value.find(
            t => t.fileName === file.name && t.type === 'send'
          );
          if (item) item.status = 'failed';
          ElMessage.error('文件发送失败');
          reject(new Error('Send failed'));
        }
      };
      xhr.onerror = () => {
        const item = localTransfers.value.find(
          t => t.fileName === file.name && t.type === 'send'
        );
        if (item) item.status = 'failed';
        ElMessage.error('文件发送失败');
        reject(new Error('Send error'));
      };
      xhr.open('POST', '/api/download/send-to-device');
      xhr.send(formData);
    });
  };

  /**
   * 清除传输记录
   */
  const clearTransfers = () => {
    localTransfers.value = [];
    transferProgress.value = 0;
    currentTransferFile.value = '';
  };

  return {
    // 状态
    magnetLinks,
    history,
    seedTasks,
    uploadQueue,
    localDevices,
    localTransfers,
    loading,
    uploadProgress,
    currentUploadFile,
    currentTransferFile,
    transferProgress,

    // 计算属性
    completedHistory,
    failedHistory,
    seedStats,

    // Actions - Magnet
    fetchMagnetLinks,
    parseMagnet,
    addMagnetDownload,
    deleteMagnet,

    // Actions - 历史
    fetchHistory,
    deleteHistory,
    clearHistory,

    // Actions - 做种
    fetchSeedTasks,
    pauseSeed,
    resumeSeed,
    deleteSeedTask,

    // Actions - 上传
    addUpload,
    removeFromUploadQueue,
    clearUploadQueue,

    // Actions - 局域网
    scanLocalDevices,
    sendToDevice,
    clearTransfers
  };
});
