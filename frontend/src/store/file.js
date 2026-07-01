/**
 * 文件管理模块状态管理
 * @module store/file
 * @description 使用 Pinia 管理文件相关的全局状态
 */
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { get, post } from '@/net/index.js';
import { ElMessage, ElMessageBox } from 'element-plus';

export const useFileStore = defineStore('file', () => {
  // ========== 本地文件相关状态 ==========

  /** 本地文件/文件夹列表 */
  const localFiles = ref([]);

  /** 当前本地目录路径 */
  const currentLocalPath = ref('/');

  /** 本地文件加载状态 */
  const localLoading = ref(false);

  // ========== 在线文件相关状态 ==========

  /** 在线文件/文件夹列表 */
  const onlineFiles = ref([]);

  /** 当前在线目录路径 */
  const currentOnlinePath = ref('/');

  /** 在线文件加载状态 */
  const onlineLoading = ref(false);

  // ========== WebDAV 相关状态 ==========

  /** WebDAV 已保存连接列表 */
  const webdavConnections = ref([]);

  /** WebDAV 连接加载状态 */
  const webdavLoading = ref(false);

  /** WebDAV 远程文件列表 */
  const webdavFiles = ref([]);

  /** 当前 WebDAV 远程路径 */
  const currentWebdavPath = ref('/');

  /** 当前连接的 WebDAV ID */
  const activeWebdavId = ref(null);

  // ========== FTP 相关状态 ==========

  /** FTP 已保存连接列表 */
  const ftpConnections = ref([]);

  /** FTP 连接加载状态 */
  const ftpLoading = ref(false);

  /** FTP 远程文件列表 */
  const ftpFiles = ref([]);

  /** 当前 FTP 远程路径 */
  const currentFtpPath = ref('/');

  /** 当前连接的 FTP ID */
  const activeFtpId = ref(null);

  // ========== 回收站相关状态 ==========

  /** 回收站文件列表 */
  const trash = ref([]);

  /** 回收站加载状态 */
  const trashLoading = ref(false);

  // ========== 本地文件操作方法 ==========

  /**
   * 获取本地文件/文件夹列表
   * @param {string} [path='/'] - 目录路径
   * @returns {Promise<void>}
   */
  const fetchLocalFiles = (path = '/') => {
    return new Promise((resolve, reject) => {
      localLoading.value = true;
      currentLocalPath.value = path;
      get(
        '/api/file/local?path=' + encodeURIComponent(path),
        (data) => {
          localFiles.value = data || [];
          localLoading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取本地文件列表失败: ' + msg);
          localLoading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 复制文件/文件夹
   * @param {string} source - 源路径
   * @param {string} destination - 目标路径
   * @returns {Promise<void>}
   */
  const copyFile = (source, destination) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/local/copy',
        { source, destination },
        () => {
          ElMessage.success('复制成功');
          fetchLocalFiles(currentLocalPath.value);
          resolve();
        },
        (msg) => {
          ElMessage.error('复制失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 移动文件/文件夹
   * @param {string} source - 源路径
   * @param {string} destination - 目标路径
   * @returns {Promise<void>}
   */
  const moveFile = (source, destination) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/local/move',
        { source, destination },
        () => {
          ElMessage.success('移动成功');
          fetchLocalFiles(currentLocalPath.value);
          resolve();
        },
        (msg) => {
          ElMessage.error('移动失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除文件/文件夹（移入回收站）
   * @param {string} path - 文件路径
   * @returns {Promise<void>}
   */
  const deleteLocalFile = (path) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/local/delete',
        { path },
        () => {
          ElMessage.success('已移入回收站');
          fetchLocalFiles(currentLocalPath.value);
          resolve();
        },
        (msg) => {
          ElMessage.error('删除失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 重命名文件/文件夹
   * @param {string} path - 文件路径
   * @param {string} newName - 新名称
   * @returns {Promise<void>}
   */
  const renameFile = (path, newName) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/local/rename',
        { path, newName },
        () => {
          ElMessage.success('重命名成功');
          fetchLocalFiles(currentLocalPath.value);
          resolve();
        },
        (msg) => {
          ElMessage.error('重命名失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== 在线文件操作方法 ==========

  /**
   * 获取在线文件列表
   * @param {string} [path='/'] - 目录路径
   * @returns {Promise<void>}
   */
  const fetchOnlineFiles = (path = '/') => {
    return new Promise((resolve, reject) => {
      onlineLoading.value = true;
      currentOnlinePath.value = path;
      get(
        '/api/file/online?path=' + encodeURIComponent(path),
        (data) => {
          onlineFiles.value = data || [];
          onlineLoading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取在线文件列表失败: ' + msg);
          onlineLoading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 上传文件到在线存储
   * @param {FormData} formData - 包含文件数据的 FormData
   * @returns {Promise<void>}
   */
  const uploadFile = (formData) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/online/upload',
        formData,
        () => {
          ElMessage.success('上传成功');
          fetchOnlineFiles(currentOnlinePath.value);
          resolve();
        },
        (msg) => {
          ElMessage.error('上传失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 下载文件
   * @param {string} path - 文件路径
   * @returns {Promise<void>}
   */
  const downloadFile = (path) => {
    return new Promise((resolve, reject) => {
      get(
        '/api/file/online/download?path=' + encodeURIComponent(path),
        (data) => {
          ElMessage.success('下载请求已提交');
          resolve(data);
        },
        (msg) => {
          ElMessage.error('下载失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除在线文件
   * @param {string} path - 文件路径
   * @returns {Promise<void>}
   */
  const deleteOnlineFile = (path) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/online/delete',
        { path },
        () => {
          ElMessage.success('删除成功');
          fetchOnlineFiles(currentOnlinePath.value);
          resolve();
        },
        (msg) => {
          ElMessage.error('删除失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== WebDAV 操作方法 ==========

  /**
   * 获取已保存的 WebDAV 连接列表
   * @returns {Promise<void>}
   */
  const fetchWebdavConnections = () => {
    return new Promise((resolve, reject) => {
      webdavLoading.value = true;
      get(
        '/api/file/webdav/list',
        (data) => {
          webdavConnections.value = data || [];
          webdavLoading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取 WebDAV 连接列表失败: ' + msg);
          webdavLoading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 创建 WebDAV 连接
   * @param {Object} connection - 连接配置
   * @param {string} connection.name - 连接名称
   * @param {string} connection.url - WebDAV 服务地址
   * @param {string} connection.username - 用户名
   * @param {string} connection.password - 密码
   * @returns {Promise<void>}
   */
  const createWebdavConnection = (connection) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/webdav/create',
        connection,
        () => {
          ElMessage.success('WebDAV 连接创建成功');
          fetchWebdavConnections();
          resolve();
        },
        (msg) => {
          ElMessage.error('创建 WebDAV 连接失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 更新 WebDAV 连接
   * @param {Object} connection - 连接配置（含 id）
   * @returns {Promise<void>}
   */
  const updateWebdavConnection = (connection) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/webdav/update',
        connection,
        () => {
          ElMessage.success('WebDAV 连接更新成功');
          fetchWebdavConnections();
          resolve();
        },
        (msg) => {
          ElMessage.error('更新 WebDAV 连接失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除 WebDAV 连接
   * @param {number} id - 连接 ID
   * @returns {Promise<void>}
   */
  const deleteWebdavConnection = (id) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/webdav/delete',
        { id },
        () => {
          ElMessage.success('WebDAV 连接已删除');
          fetchWebdavConnections();
          resolve();
        },
        (msg) => {
          ElMessage.error('删除 WebDAV 连接失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 连接 WebDAV 服务并浏览文件
   * @param {number} id - 连接 ID
   * @param {string} [path='/'] - 远程路径
   * @returns {Promise<void>}
   */
  const connectWebdav = (id, path = '/') => {
    return new Promise((resolve, reject) => {
      activeWebdavId.value = id;
      currentWebdavPath.value = path;
      get(
        '/api/file/webdav/browse?id=' + id + '&path=' + encodeURIComponent(path),
        (data) => {
          webdavFiles.value = data || [];
          resolve(data);
        },
        (msg) => {
          ElMessage.error('连接 WebDAV 失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== FTP 操作方法 ==========

  /**
   * 获取已保存的 FTP 连接列表
   * @returns {Promise<void>}
   */
  const fetchFtpConnections = () => {
    return new Promise((resolve, reject) => {
      ftpLoading.value = true;
      get(
        '/api/file/ftp/list',
        (data) => {
          ftpConnections.value = data || [];
          ftpLoading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取 FTP 连接列表失败: ' + msg);
          ftpLoading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 创建 FTP 连接
   * @param {Object} connection - 连接配置
   * @param {string} connection.name - 连接名称
   * @param {string} connection.host - 主机地址
   * @param {number} connection.port - 端口
   * @param {string} connection.username - 用户名
   * @param {string} connection.password - 密码
   * @returns {Promise<void>}
   */
  const createFtpConnection = (connection) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/ftp/create',
        connection,
        () => {
          ElMessage.success('FTP 连接创建成功');
          fetchFtpConnections();
          resolve();
        },
        (msg) => {
          ElMessage.error('创建 FTP 连接失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 更新 FTP 连接
   * @param {Object} connection - 连接配置（含 id）
   * @returns {Promise<void>}
   */
  const updateFtpConnection = (connection) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/ftp/update',
        connection,
        () => {
          ElMessage.success('FTP 连接更新成功');
          fetchFtpConnections();
          resolve();
        },
        (msg) => {
          ElMessage.error('更新 FTP 连接失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除 FTP 连接
   * @param {number} id - 连接 ID
   * @returns {Promise<void>}
   */
  const deleteFtpConnection = (id) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/ftp/delete',
        { id },
        () => {
          ElMessage.success('FTP 连接已删除');
          fetchFtpConnections();
          resolve();
        },
        (msg) => {
          ElMessage.error('删除 FTP 连接失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 连接 FTP 服务并浏览文件
   * @param {number} id - 连接 ID
   * @param {string} [path='/'] - 远程路径
   * @returns {Promise<void>}
   */
  const connectFtp = (id, path = '/') => {
    return new Promise((resolve, reject) => {
      activeFtpId.value = id;
      currentFtpPath.value = path;
      get(
        '/api/file/ftp/browse?id=' + id + '&path=' + encodeURIComponent(path),
        (data) => {
          ftpFiles.value = data || [];
          resolve(data);
        },
        (msg) => {
          ElMessage.error('连接 FTP 失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== 回收站操作方法 ==========

  /**
   * 获取回收站文件列表
   * @returns {Promise<void>}
   */
  const fetchTrash = () => {
    return new Promise((resolve, reject) => {
      trashLoading.value = true;
      get(
        '/api/file/trash/list',
        (data) => {
          trash.value = data || [];
          trashLoading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取回收站列表失败: ' + msg);
          trashLoading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 从回收站恢复文件
   * @param {number} id - 文件 ID
   * @returns {Promise<void>}
   */
  const restoreFile = (id) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/trash/restore',
        { id },
        () => {
          ElMessage.success('文件已恢复');
          fetchTrash();
          resolve();
        },
        (msg) => {
          ElMessage.error('恢复文件失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 永久删除文件
   * @param {number} id - 文件 ID
   * @returns {Promise<void>}
   */
  const permanentlyDelete = (id) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/trash/permanently-delete',
        { id },
        () => {
          ElMessage.success('文件已永久删除');
          fetchTrash();
          resolve();
        },
        (msg) => {
          ElMessage.error('永久删除失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 批量恢复文件
   * @param {number[]} ids - 文件 ID 数组
   * @returns {Promise<void>}
   */
  const batchRestoreFiles = (ids) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/trash/batch-restore',
        { ids },
        () => {
          ElMessage.success('批量恢复成功');
          fetchTrash();
          resolve();
        },
        (msg) => {
          ElMessage.error('批量恢复失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 批量永久删除文件
   * @param {number[]} ids - 文件 ID 数组
   * @returns {Promise<void>}
   */
  const batchPermanentlyDelete = (ids) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/file/trash/batch-permanently-delete',
        { ids },
        () => {
          ElMessage.success('批量删除成功');
          fetchTrash();
          resolve();
        },
        (msg) => {
          ElMessage.error('批量删除失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 清空回收站
   * @returns {Promise<void>}
   */
  const emptyTrash = () => {
    return new Promise((resolve, reject) => {
      ElMessageBox.confirm(
        '确定要清空回收站吗？此操作不可恢复。',
        '确认清空',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        post(
          '/api/file/trash/empty',
          {},
          () => {
            ElMessage.success('回收站已清空');
            fetchTrash();
            resolve();
          },
          (msg) => {
            ElMessage.error('清空回收站失败: ' + msg);
            reject(new Error(msg));
          }
        );
      }).catch(() => {});
    });
  };

  return {
    // 本地文件
    localFiles,
    currentLocalPath,
    localLoading,
    fetchLocalFiles,
    copyFile,
    moveFile,
    deleteLocalFile,
    renameFile,

    // 在线文件
    onlineFiles,
    currentOnlinePath,
    onlineLoading,
    fetchOnlineFiles,
    uploadFile,
    downloadFile,
    deleteOnlineFile,

    // WebDAV
    webdavConnections,
    webdavLoading,
    webdavFiles,
    currentWebdavPath,
    activeWebdavId,
    fetchWebdavConnections,
    createWebdavConnection,
    updateWebdavConnection,
    deleteWebdavConnection,
    connectWebdav,

    // FTP
    ftpConnections,
    ftpLoading,
    ftpFiles,
    currentFtpPath,
    activeFtpId,
    fetchFtpConnections,
    createFtpConnection,
    updateFtpConnection,
    deleteFtpConnection,
    connectFtp,

    // 回收站
    trash,
    trashLoading,
    fetchTrash,
    restoreFile,
    permanentlyDelete,
    batchRestoreFiles,
    batchPermanentlyDelete,
    emptyTrash
  };
});
