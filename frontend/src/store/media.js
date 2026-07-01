import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { get, post } from '@/net/index.js';
import { ElMessage } from 'element-plus';

export const useMediaStore = defineStore('media', () => {
  // ========== 状态定义 ==========

  /** 在线视频列表 */
  const videos = ref([]);

  /** 本地视频列表 */
  const localVideos = ref([]);

  /** 本地视频文件夹树 */
  const folderTree = ref([]);

  /** 音乐列表 */
  const musicList = ref([]);

  /** 歌单列表 */
  const playlists = ref([]);

  /** 最近播放历史 */
  const history = ref([]);

  /** 加载状态 */
  const loading = ref(false);

  // ========== 计算属性 ==========

  /** 视频总数 */
  const totalVideos = computed(() => videos.value.length);

  /** 本地视频总数 */
  const totalLocalVideos = computed(() => localVideos.value.length);

  /** 音乐总数 */
  const totalMusic = computed(() => musicList.value.length);

  /** 歌单总数 */
  const totalPlaylists = computed(() => playlists.value.length);

  /** 历史记录总数 */
  const totalHistory = computed(() => history.value.length);

  // ========== Actions: 在线视频 ==========

  /**
   * 获取在线视频列表
   * @param {Object} params - 筛选参数
   */
  const fetchVideos = (params = {}) => {
    loading.value = true;
    get('/api/media/videos', (data) => {
      videos.value = data || [];
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  // ========== Actions: 本地视频 ==========

  /**
   * 获取本地视频列表
   * @param {string} folder - 文件夹路径
   */
  const fetchLocalVideos = (folder = '') => {
    loading.value = true;
    get('/api/media/local-videos' + (folder ? `?folder=${encodeURIComponent(folder)}` : ''), (data) => {
      localVideos.value = data || [];
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 获取文件夹树
   */
  const fetchFolderTree = () => {
    get('/api/media/folders', (data) => {
      folderTree.value = data || [];
    });
  };

  // ========== Actions: 音乐 ==========

  /**
   * 获取音乐列表
   * @param {Object} params - 筛选参数
   */
  const fetchMusic = (params = {}) => {
    loading.value = true;
    get('/api/media/music', (data) => {
      musicList.value = data || [];
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  // ========== Actions: 歌单 ==========

  /**
   * 获取歌单列表
   */
  const fetchPlaylists = () => {
    loading.value = true;
    get('/api/media/playlists', (data) => {
      playlists.value = data || [];
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 创建歌单
   * @param {Object} data - 歌单数据
   */
  const createPlaylist = (data) => {
    return new Promise((resolve, reject) => {
      post('/api/media/playlists', data, (result) => {
        ElMessage.success('歌单创建成功');
        fetchPlaylists();
        resolve(result);
      }, (msg) => {
        ElMessage.error('创建歌单失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 更新歌单
   * @param {number} id - 歌单ID
   * @param {Object} data - 更新数据
   */
  const updatePlaylist = (id, data) => {
    return new Promise((resolve, reject) => {
      post('/api/media/playlists/' + id, data, (result) => {
        ElMessage.success('歌单更新成功');
        fetchPlaylists();
        resolve(result);
      }, (msg) => {
        ElMessage.error('更新歌单失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  /**
   * 删除歌单
   * @param {number} id - 歌单ID
   */
  const deletePlaylist = (id) => {
    return new Promise((resolve, reject) => {
      get('/api/media/playlists/' + id + '/delete', (result) => {
        ElMessage.success('歌单已删除');
        fetchPlaylists();
        resolve(result);
      }, (msg) => {
        ElMessage.error('删除歌单失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  // ========== Actions: 播放历史 ==========

  /**
   * 获取播放历史
   */
  const fetchHistory = () => {
    loading.value = true;
    get('/api/media/history', (data) => {
      history.value = data || [];
      loading.value = false;
    }, () => {
      loading.value = false;
    });
  };

  /**
   * 添加播放记录
   * @param {Object} data - 播放记录数据
   */
  const addHistory = (data) => {
    return new Promise((resolve, reject) => {
      post('/api/media/history', data, (result) => {
        resolve(result);
      }, (msg) => {
        reject(new Error(msg));
      });
    });
  };

  /**
   * 清空播放历史
   */
  const clearHistory = () => {
    return new Promise((resolve, reject) => {
      get('/api/media/history/clear', (result) => {
        ElMessage.success('播放历史已清空');
        history.value = [];
        resolve(result);
      }, (msg) => {
        ElMessage.error('清空历史失败: ' + msg);
        reject(new Error(msg));
      });
    });
  };

  return {
    // 状态
    videos,
    localVideos,
    folderTree,
    musicList,
    playlists,
    history,
    loading,

    // 计算属性
    totalVideos,
    totalLocalVideos,
    totalMusic,
    totalPlaylists,
    totalHistory,

    // Actions: 在线视频
    fetchVideos,

    // Actions: 本地视频
    fetchLocalVideos,
    fetchFolderTree,

    // Actions: 音乐
    fetchMusic,

    // Actions: 歌单
    fetchPlaylists,
    createPlaylist,
    updatePlaylist,
    deletePlaylist,

    // Actions: 历史
    fetchHistory,
    addHistory,
    clearHistory
  };
});
