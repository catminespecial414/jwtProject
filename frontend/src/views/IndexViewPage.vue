<script setup>
import {inject, reactive, ref} from "vue";
import {
  Bell,
  ChatLineRound,
  DataAnalysis,
  Document,
  Download,
  Search,
  Setting,
  ArrowRight,
  Delete,
  VideoPlay,
  Picture,
  Folder,
  Upload,
  Share,
  Star,
  User,
  Headset,
  List,
  Clock,
  Lock,
  CoffeeCup
} from "@element-plus/icons-vue";
import bilibili from "@/assets/bilibili.png"
import {apiNotificationList, apiNotificationDelete, apiNotificationDeleteAll} from "@/net/api/forum.js";

const loading = inject('userLoading')

//aside相关

const isCollapse = ref(true)

//aside 展开按钮相关
import {Fold, Expand} from '@element-plus/icons-vue'

const ExpandIcon = Expand
const CollapseIcon = Fold

//header相关
const searchInput = reactive({
  type: '1',
  text: ''
})

//消息相关
const notification = ref([]);

const loadNotification = () => {
  apiNotificationList(data => notification.value = data)
}

loadNotification()

function confirmNotification(id, url) {
  apiNotificationDelete(id, () => {
    loadNotification()
    window.open(url)
  })
}

function deleteAllNotification() {
  apiNotificationDeleteAll(() => {
    loadNotification()
  })
}

// 菜单配置
const Menu = [
  {
    title: '仪表盘',
    icon: DataAnalysis,
    index: 'dashboard',
    sub: [
      {title: '仪表盘', icon: DataAnalysis, index: 'dashboard', path: '/index/dashboard'}
    ]
  },
  {
    title: '论坛广场',
    icon: ChatLineRound,
    index: 'forum',
    sub: [
      {title: '帖子广场', icon: ChatLineRound, index: 'topic-list', path: '/index/'},
    ]
  },
  {
    title: '下载中心',
    icon: Download,
    index: 'download',
    sub: [
      {title: 'BT 下载', icon: Download, index: 'bt-manage', path: '/index/bt-manage'},
      {title: 'Magnet', icon: Download, index: 'magnet', path: '/index/magnet'},
      {title: '下载历史', icon: Download, index: 'history', path: '/index/history'},
      {title: '做种任务', icon: Download, index: 'seed', path: '/index/seed'},
      {title: '文件上传', icon: Upload, index: 'upload', path: '/index/upload'},
      {title: '局域网传输', icon: Share, index: 'localsend', path: '/index/localsend'}
    ]
  },
  {
    title: '媒体中心',
    icon: VideoPlay,
    index: 'media',
    sub: [
      {title: '在线观看', icon: VideoPlay, index: 'video', path: '/index/video'},
      {title: '本地视频', icon: VideoPlay, index: 'video-local', path: '/index/video-local'},
      {title: '音乐播放', icon: Headset, index: 'music', path: '/index/music'},
      {title: '歌单', icon: List, index: 'playlist', path: '/index/playlist'},
      {title: '最近播放', icon: Clock, index: 'history-music', path: '/index/history-music'}
    ]
  },
  {
    title: '图片中心',
    icon: Picture,
    index: 'image',
    sub: [
      {title: '本地图库', icon: Picture, index: 'image-local', path: '/index/image-local'},
      {title: '在线图库', icon: Picture, index: 'image-online', path: '/index/image-online'},
      {title: '相册', icon: Picture, index: 'album', path: '/index/album'},
      {title: '收藏', icon: Star, index: 'favorite-image', path: '/index/favorite-image'}
    ]
  },
  {
    title: '文件管理',
    icon: Folder,
    index: 'file',
    sub: [
      {title: '本地文件', icon: Folder, index: 'local-file', path: '/index/local-file'},
      {title: '在线文件', icon: Folder, index: 'online-file', path: '/index/online-file'},
      {title: 'WebDAV', icon: Folder, index: 'webdav', path: '/index/webdav'},
      {title: 'FTP', icon: Folder, index: 'ftp', path: '/index/ftp'},
      {title: '回收站', icon: Delete, index: 'trash', path: '/index/trash'}
    ]
  },
  {
    title: 'Markdown笔记',
    icon: Document,
    index: 'note',
    sub: [
      {title: '我的笔记', icon: Document, index: 'note-all', path: '/index/note-all'},
      {title: '最近编辑', icon: Document, index: 'note-recent', path: '/index/note-recent'},
      {title: '模板', icon: Document, index: 'template', path: '/index/template'},
      {title: '知识库', icon: Document, index: 'knowledge', path: '/index/knowledge'},
      {title: '标签', icon: Document, index: 'tag', path: '/index/tag'}
    ]
  },
  {
    title: '设置',
    icon: Setting,
    index: 'setting',
    sub: [
      {title: '用户设置', icon: User, index: 'user-settings', path: '/index/user-settings'},
      {title: '账号安全', icon: Lock, index: 'privacy-settings', path: '/index/privacy-settings'},
      {title: '帖子设置', icon: CoffeeCup, index: 'forum-settings', path: '/index/forum-settings'},
      {title: '下载设置', icon: Setting, index: 'download-setting', path: '/index/download-setting'},
      {title: '存储设置', icon: Setting, index: 'storage', path: '/index/storage'},
      {title: '系统维护', icon: Setting, index: 'system', path: '/index/system'}
    ]
  }
]

</script>

<template>
  <!--loading界面-->
  <div v-loading="loading" class="main-content" element-loading-text="Loading...">
    <el-container v-if="!loading" style="height: 100vh">
      <el-header class="main-content-header">
        <div style="width: 320px">
          <el-image class="logo-image" :src="bilibili"/>
        </div>
        <div class="search-box">
          <el-input v-model="searchInput.text" placeholder="search something..." style="width: 100%; max-width: 300px">
            <template #prefix>
              <el-icon>
                <Search/>
              </el-icon>
            </template>
            <template #append>
              <el-select
                  v-model="searchInput.type"
                  filterable
                  placeholder="Select block"
                  style="width: 120px"
              >
                <el-option label="all" value="0"/>
                <el-option label="dashboard" value="1"/>
                <el-option label="forum" value="2"/>
                <el-option label="download" value="3"/>
                <el-option label="media" value="4"/>
                <el-option label="image" value="5"/>
                <el-option label="file" value="6"/>
                <el-option label="note" value="7"/>
                <el-option label="setting" value="8"/>
              </el-select>
            </template>
          </el-input>
        </div>
        <user-info>
          <el-popover :width="300">
            <template #reference>
              <el-badge is-dot style="margin-right: 10px" :hidden="!notification.length">
                <div class="notification">
                  <el-icon style="">
                    <Bell/>
                  </el-icon>
                  <div>消息</div>
                </div>
              </el-badge>
            </template>
            <el-empty :image-size="50" description="还没有消息哦" v-if="!notification.length"/>
            <div class="notification-list" v-else>
              <light-card
                  v-for="item in notification"
                  :key="item.id"
                  class="notification-item"
                  @click="confirmNotification(item.id, item.url)"
              >
                <div class="notification-header">
                  <el-tag size="small" :type="item.type" effect="light" round>
                    <el-icon style="margin-right: 4px">
                      <Bell/>
                    </el-icon>
                    消息
                  </el-tag>
                  <span class="notification-title">{{ item.title }}</span>
                  <el-icon class="arrow-icon">
                    <ArrowRight/>
                  </el-icon>
                </div>
                <el-divider style="margin: 8px 0"/>
                <div class="notification-content">
                  {{ item.content }}
                </div>
              </light-card>
              <div class="notification-actions">
                <el-button
                    type="danger"
                    text
                    @click.stop="deleteAllNotification"
                    v-if="notification.length > 0"
                >
                  <el-icon>
                    <Delete/>
                  </el-icon>
                  清空全部
                </el-button>
              </div>
            </div>
          </el-popover>
        </user-info>
      </el-header>
      <!--aside和main界面-->
      <el-container>
        <el-aside :width="isCollapse ? '64px' : '230px'" style="transition: width 0.3s;">
          <el-scrollbar style="height: calc(100vh - 55px)">
            <el-menu
                :collapse="isCollapse"
                class="el-menu-vertical"
                :default-active="$route.path"
                :default-openeds="['forum']"
                style="height: calc(100vh - 55px)"
                unique-opened
                router
                collapse-transition
            >
              <!--收起展开按钮-->
              <el-menu-item
                  index="toggle"
                  @click="isCollapse = !isCollapse"
                  style="display:flex; justify-content:center;height: 30px"
              >
                <el-icon>
                  <component :is="isCollapse ? ExpandIcon : CollapseIcon"/>
                </el-icon>
              </el-menu-item>

              <el-sub-menu :index="(index + 1).toString()" v-for="(item, index) in Menu">
                <template #title>

                  <el-icon>
                    <component :is="item.icon"/>
                  </el-icon>
                  <span>{{ item.title }}</span>
                </template>

                <el-menu-item :index="sub.path" v-for="sub in item.sub">
                  <template #title>
                    <el-icon>
                      <component :is="sub.icon"/>
                    </el-icon>
                    <span>{{ sub.title }}</span>
                  </template>
                </el-menu-item>
              </el-sub-menu>
            </el-menu>
          </el-scrollbar>
        </el-aside>
        <el-main style="padding: 0" class="main-content-page">
          <el-scrollbar style="height: calc(100vh - 55px)">
            <router-view v-slot="{ Component }">
              <transition name="el-fade-in-linear" mode="out-in">
                <component :is="Component"></component>
              </transition>
            </router-view>
          </el-scrollbar>
        </el-main>
      </el-container>
      <ai-chat-window/>
    </el-container>
  </div>
</template>

<style lang="less" scoped>
.main-content {
  width: 100vw;
  height: 100vh;
}

.notification {
  font-size: 14px;
  line-height: 14px;
  color: grey;
  text-align: center;
  transition: .3s;

  &:hover {
    color: var(--el-color-primary);
  }
}

.notification-list {
  max-height: 400px;
  width: 100%;
  overflow-y: auto;
}

.notification-item {
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 6px;
  border: 1px solid var(--el-border-color-lighter);
  background: var(--el-bg-color);
  padding: 8px;

  &:hover {
    transform: translateX(2px);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    border-color: var(--el-color-primary-light-7);

    .notification-title {
      color: var(--el-color-primary);
    }

    .arrow-icon {
      opacity: 1;
      transform: translateX(0);
    }
  }

  .notification-header {
    display: flex;
    align-items: center;
    gap: 6px;

    .notification-title {
      flex: 1;
      font-weight: 600;
      font-size: 13px;
      color: var(--el-text-color-primary);
      transition: color 0.3s;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .arrow-icon {
      font-size: 12px;
      color: var(--el-text-color-secondary);
      opacity: 0;
      transform: translateX(-4px);
      transition: all 0.3s;
    }
  }

  .notification-content {
    font-size: 12px;
    color: var(--el-text-color-regular);
    line-height: 1.5;
    padding: 4px 0;
    word-break: break-word;
  }
}

.notification-actions {
  display: flex;
  justify-content: center;
  padding: 8px 0;
  border-top: 1px solid var(--el-border-color-lighter);
  margin-top: 8px;
}

.main-content-header {
  border-bottom: solid 1px var(--el-border-color);
  height: 55px;
  display: flex;
  align-items: center;
  position: relative;

  .logo-image {
    height: 33px;
  }

  .user-info {
    margin-left: auto;

    display: flex;
    justify-content: flex-end;
    align-items: center;
  }

  .el-avatar:hover {
    cursor: pointer;
  }

  .search-box {
    left: 50%;
    padding: 0 15px;
    transform: translateX(-50%);
    max-width: 700px;
    position: absolute;
  }

  .profile {
    text-align: right;
    margin-right: 20px;

    :first-child {
      font-size: 15px;
      font-weight: bold;
    }

    :last-child {
      font-size: 13px;
      font-weight: bold;
      color: var(--el-color-info);
    }
  }

}

.main-content-page {
  padding: 0;
  background-color: #f7f8fa;
}

.dark .main-content-page {
  padding: 0;
  background-color: #1f1f21;
}

//el的aside模板样式

.el-menu-vertical {
  overflow: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.menu-tag {
  margin-right: 8px;
  color: aqua;
  transform: scale(0.8);
}

</style>