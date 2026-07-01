/**
 * 图片中心状态管理模块
 * @module store/image
 * @description 使用 Pinia 管理图片中心相关的全局状态
 */
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { get, post } from '@/net/index.js';
import { ElMessage } from 'element-plus';

export const useImageStore = defineStore('image', () => {
  // ========== 状态定义 ==========

  /** 本地图片列表 */
  const localImages = ref([]);

  /** 在线图片列表 */
  const onlineImages = ref([]);

  /** 相册列表 */
  const albums = ref([]);

  /** 收藏图片列表 */
  const favorites = ref([]);

  /** 文件夹树列表 */
  const folders = ref([]);

  /** 当前选中的文件夹ID */
  const currentFolderId = ref(null);

  /** 加载状态 */
  const loading = ref(false);

  /** 在线图片搜索关键词 */
  const searchKeyword = ref('');

  /** 在线图片分页页码 */
  const onlinePage = ref(1);

  /** 在线图片是否还有更多 */
  const onlineHasMore = ref(true);

  // ========== 计算属性 ==========

  /**
   * 当前文件夹下的本地图片
   * @returns {Array} 本地图片列表
   */
  const currentLocalImages = computed(() => {
    if (!currentFolderId.value) return localImages.value;
    return localImages.value.filter(img => img.folderId === currentFolderId.value);
  });

  /**
   * 收藏总数
   * @returns {number} 收藏的图片数量
   */
  const favoriteCount = computed(() => favorites.value.length);

  // ========== Actions - 本地图片 ==========

  /**
   * 获取文件夹列表
   * @description 从后端获取图片文件夹树
   * @returns {Promise<void>}
   */
  const fetchFolders = () => {
    return new Promise((resolve, reject) => {
      get(
        '/api/image/folders',
        (data) => {
          folders.value = data || [];
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取文件夹列表失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 获取本地图片列表
   * @description 从后端获取指定文件夹下的图片列表
   * @param {string|number} [folderId] - 文件夹ID，不传则获取所有
   * @returns {Promise<void>}
   */
  const fetchLocalImages = (folderId) => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      const url = folderId
        ? `/api/image/local?folderId=${folderId}`
        : '/api/image/local';
      get(
        url,
        (data) => {
          localImages.value = data || [];
          loading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取本地图片失败: ' + msg);
          loading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除本地图片
   * @param {string|number} id - 图片ID
   * @returns {Promise<void>}
   */
  const deleteLocalImage = (id) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/image/local/delete',
        { id },
        () => {
          ElMessage.success('图片已删除');
          fetchLocalImages(currentFolderId.value);
          resolve();
        },
        (msg) => {
          ElMessage.error('删除图片失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 切换当前文件夹
   * @param {string|number} folderId - 文件夹ID
   */
  const switchFolder = (folderId) => {
    currentFolderId.value = folderId;
    fetchLocalImages(folderId);
  };

  // ========== Actions - 在线图片 ==========

  /**
   * 搜索在线图片
   * @description 根据关键词搜索在线图片
   * @param {string} keyword - 搜索关键词
   * @param {boolean} [reset=false] - 是否重置分页
   * @returns {Promise<void>}
   */
  const fetchOnlineImages = (keyword, reset = false) => {
    return new Promise((resolve, reject) => {
      if (reset) {
        onlinePage.value = 1;
        onlineHasMore.value = true;
        onlineImages.value = [];
      }
      if (!keyword && !searchKeyword.value) {
        onlineImages.value = [];
        resolve([]);
        return;
      }
      loading.value = true;
      const kw = keyword || searchKeyword.value;
      get(
        `/api/image/online?keyword=${encodeURIComponent(kw)}&page=${onlinePage.value}`,
        (data) => {
          const list = data?.list || data || [];
          if (reset) {
            onlineImages.value = list;
          } else {
            onlineImages.value = [...onlineImages.value, ...list];
          }
          onlineHasMore.value = data?.hasMore !== false && list.length > 0;
          onlinePage.value += 1;
          loading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('搜索在线图片失败: ' + msg);
          loading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 设置搜索关键词
   * @param {string} keyword - 搜索关键词
   */
  const setSearchKeyword = (keyword) => {
    searchKeyword.value = keyword;
  };

  // ========== Actions - 相册 ==========

  /**
   * 获取相册列表
   * @returns {Promise<void>}
   */
  const fetchAlbums = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      get(
        '/api/image/albums',
        (data) => {
          albums.value = data || [];
          loading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取相册列表失败: ' + msg);
          loading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 创建相册
   * @param {Object} data - 相册数据
   * @param {string} data.name - 相册名称
   * @param {string} [data.description] - 相册描述
   * @returns {Promise<void>}
   */
  const createAlbum = (data) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/image/album/create',
        data,
        (result) => {
          ElMessage.success('相册创建成功');
          fetchAlbums();
          resolve(result);
        },
        (msg) => {
          ElMessage.error('创建相册失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 删除相册
   * @param {string|number} id - 相册ID
   * @returns {Promise<void>}
   */
  const deleteAlbum = (id) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/image/album/delete',
        { id },
        () => {
          ElMessage.success('相册已删除');
          fetchAlbums();
          resolve();
        },
        (msg) => {
          ElMessage.error('删除相册失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 添加图片到相册
   * @param {string|number} albumId - 相册ID
   * @param {string|number} imageId - 图片ID
   * @returns {Promise<void>}
   */
  const addImageToAlbum = (albumId, imageId) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/image/album/add-image',
        { albumId, imageId },
        () => {
          ElMessage.success('图片已添加到相册');
          resolve();
        },
        (msg) => {
          ElMessage.error('添加图片到相册失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  // ========== Actions - 收藏 ==========

  /**
   * 获取收藏图片列表
   * @returns {Promise<void>}
   */
  const fetchFavorites = () => {
    return new Promise((resolve, reject) => {
      loading.value = true;
      get(
        '/api/image/favorites',
        (data) => {
          favorites.value = data || [];
          loading.value = false;
          resolve(data);
        },
        (msg) => {
          ElMessage.error('获取收藏图片失败: ' + msg);
          loading.value = false;
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 收藏图片
   * @param {string|number} imageId - 图片ID
   * @returns {Promise<void>}
   */
  const addFavorite = (imageId) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/image/favorite/add',
        { imageId },
        () => {
          ElMessage.success('图片已收藏');
          resolve();
        },
        (msg) => {
          ElMessage.error('收藏失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  /**
   * 取消收藏图片
   * @param {string|number} imageId - 图片ID
   * @returns {Promise<void>}
   */
  const removeFavorite = (imageId) => {
    return new Promise((resolve, reject) => {
      post(
        '/api/image/favorite/remove',
        { imageId },
        () => {
          ElMessage.success('已取消收藏');
          fetchFavorites();
          resolve();
        },
        (msg) => {
          ElMessage.error('取消收藏失败: ' + msg);
          reject(new Error(msg));
        }
      );
    });
  };

  return {
    // 状态
    localImages,
    onlineImages,
    albums,
    favorites,
    folders,
    currentFolderId,
    loading,
    searchKeyword,
    onlinePage,
    onlineHasMore,

    // 计算属性
    currentLocalImages,
    favoriteCount,

    // Actions - 本地图片
    fetchFolders,
    fetchLocalImages,
    deleteLocalImage,
    switchFolder,

    // Actions - 在线图片
    fetchOnlineImages,
    setSearchKeyword,

    // Actions - 相册
    fetchAlbums,
    createAlbum,
    deleteAlbum,
    addImageToAlbum,

    // Actions - 收藏
    fetchFavorites,
    addFavorite,
    removeFavorite
  };
});
