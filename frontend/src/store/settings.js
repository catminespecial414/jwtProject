import { defineStore } from 'pinia';
import { ref } from 'vue';
import { get, post } from '@/net/index.js';
import { ElMessage } from 'element-plus';

export const useSettingsStore = defineStore('settings', () => {
  // ========== 状态定义 ==========

  /** 下载设置 */
  const downloadSettings = ref({
    downloadPath: '',
    maxSpeed: 0,
    maxConcurrentDownloads: 3,
    autoDownload: false,
    autoDownloadTime: '',
    autoSeed: false,
    seedRatio: 2.0,
    notifications: true
  });

  /** 存储设置 */
  const storageSettings = ref({
    usedSpace: 0,
    totalSpace: 0,
    cacheSize: 0,
    backupPath: '',
    autoBackup: false,
    backupInterval: 'daily',
    maxVersions: 5
  });

  /** 系统信息 */
  const systemInfo = ref({
    version: '',
    os: '',
    javaVersion: '',
    uptime: '',
    memoryUsage: 0,
    cpuLoad: 0,
    diskUsage: 0
  });

  /** 加载状态 */
  const loading = ref(false);

  // ========== 下载设置 Actions ==========

  /**
   * 获取下载设置
   */
  const fetchDownloadSettings = () => {
    loading.value = true;
    get('/api/settings/download', (data) => {
      if (data) {
        downloadSettings.value = { ...downloadSettings.value, ...data };
      }
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 保存下载设置
   */
  const saveDownloadSettings = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      post('/api/settings/download/save', downloadSettings.value, () => {
        ElMessage.success('下载设置保存成功');
        loading.value = false;
        resolve();
      }, (msg) => {
        ElMessage.error('保存失败: ' + msg);
        loading.value = false;
        reject(new Error(msg));
      });
    });
  };

  // ========== 存储设置 Actions ==========

  /**
   * 获取存储设置
   */
  const fetchStorageSettings = () => {
    loading.value = true;
    get('/api/settings/storage', (data) => {
      if (data) {
        storageSettings.value = { ...storageSettings.value, ...data };
      }
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 保存存储设置
   */
  const saveStorageSettings = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      post('/api/settings/storage/save', storageSettings.value, () => {
        ElMessage.success('存储设置保存成功');
        loading.value = false;
        resolve();
      }, (msg) => {
        ElMessage.error('保存失败: ' + msg);
        loading.value = false;
        reject(new Error(msg));
      });
    });
  };

  /**
   * 清理缓存
   */
  const clearCache = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      post('/api/settings/cache/clear', {}, () => {
        ElMessage.success('缓存清理成功');
        fetchStorageSettings();
        loading.value = false;
        resolve();
      }, (msg) => {
        ElMessage.error('清理缓存失败: ' + msg);
        loading.value = false;
        reject(new Error(msg));
      });
    });
  };

  // ========== 系统信息 Actions ==========

  /**
   * 获取系统信息
   */
  const fetchSystemInfo = () => {
    loading.value = true;
    get('/api/settings/system', (data) => {
      if (data) {
        systemInfo.value = { ...systemInfo.value, ...data };
      }
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 数据备份
   */
  const backupData = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      post('/api/settings/backup', {}, () => {
        ElMessage.success('数据备份成功');
        loading.value = false;
        resolve();
      }, (msg) => {
        ElMessage.error('备份失败: ' + msg);
        loading.value = false;
        reject(new Error(msg));
      });
    });
  };

  return {
    // 状态
    downloadSettings,
    storageSettings,
    systemInfo,
    loading,

    // 下载设置 Actions
    fetchDownloadSettings,
    saveDownloadSettings,

    // 存储设置 Actions
    fetchStorageSettings,
    saveStorageSettings,
    clearCache,

    // 系统信息 Actions
    fetchSystemInfo,
    backupData
  };
});
