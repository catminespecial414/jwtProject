<script setup>
import router from "@/router/index.js";
import {get, logout} from "@/net/index.js"
import {useStore} from "@/store/index.js";
import {reactive, ref} from "vue";
import {
  Back, Bell,
  ChatLineRound,
  Comment,
  DataAnalysis,
  Document,
  Download,
  Operation,
  Search,
  Setting,
  ArrowRight,
  Delete
} from "@element-plus/icons-vue";
import bilibili from "@/assets/bilibili.png"

const store = useStore()
const loading = ref(true)

get('api/user/info', (data) => {
  loading.value = false
  store.setUser?.(data)
})

//退出登录
function UserLogout() {
  store.clearUser()
  logout(() => {
    router.push('/')
  })

}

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
  get('api/notification/list', data => notification.value = data)
}

loadNotification()

function confirmNotification(id, url){
  get(`api/notification/delete?id=${id}`, () => {
    loadNotification()
    window.open(url)
  })
}

function deleteAllNotification(){
  get(`api/notification/delete-all`, () => {
    loadNotification()
  })
}

</script>

<template>
  <!--loading界面-->
  <div v-loading="loading" class="main-content" element-loading-text="Loading...">
    <el-container v-if="!loading" style="height: 100vh">
      <el-header class="main-content-header">
        <el-image class="logo-image" :src="bilibili"/>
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
        <div class="user-info" style="text-align: right">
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
                      <Bell />
                    </el-icon>
                    消息
                  </el-tag>
                  <span class="notification-title">{{item.title}}</span>
                  <el-icon class="arrow-icon">
                    <ArrowRight />
                  </el-icon>
                </div>
                <el-divider style="margin: 8px 0"/>
                <div class="notification-content">
                  {{item.content}}
                </div>
              </light-card>
              <div class="notification-actions">
                <el-button 
                  type="danger" 
                  text 
                  @click.stop="deleteAllNotification"
                  v-if="notification.length > 0"
                >
                  <el-icon><Delete /></el-icon>
                  清空全部
                </el-button>
              </div>
            </div>
          </el-popover>
          <div class="profile">
            <div>{{ store.user.username }}</div>
            <div>{{ store.user.email }}</div>
          </div>
          <el-dropdown>
            <el-avatar :size="33" :src="store.avatarUrl" @error="store.user.defaultAvatar"/>
            <template #dropdown>
              <el-dropdown-item @click="router.push('/index/user-settings')">
                <el-icon>
                  <Setting/>
                </el-icon>
                个人设置
              </el-dropdown-item>
              <el-dropdown-item>
                <el-icon>
                  <Comment/>
                </el-icon>
                我的评论
              </el-dropdown-item>
              <el-dropdown-item @click="UserLogout" divided>
                <el-icon>
                  <Back/>
                </el-icon>
                退出
              </el-dropdown-item>
            </template>
          </el-dropdown>
        </div>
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
                @close="handleClose"
                @open="handleOpen"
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
              <!-- 仪表盘 -->
              <el-menu-item index="dashboard">
                <el-icon>
                  <DataAnalysis/>
                </el-icon>
                <template #title>
                  <span>仪表盘</span>
                  <el-tag
                      v-if="!isCollapse"
                      class="menu-tag"
                      effect="plain"
                      size="small"
                      style="margin-left: 8px;"
                  >
                    new
                  </el-tag>
                </template>
              </el-menu-item>

              <!-- 帖子 -->
              <el-sub-menu index="forum">
                <template #title>

                  <el-icon>
                    <ChatLineRound/>
                  </el-icon>
                  <span>论坛广场</span>
                </template>

                <el-menu-item index="/index/">
                  帖子广场
                </el-menu-item>

              </el-sub-menu>


              <!-- 下载中心 -->
              <el-sub-menu index="download">

                <template #title>

                  <el-icon>
                    <Download/>
                  </el-icon>

                  <span>下载中心</span>

                </template>

                <el-menu-item index="/index/bt-manage">
                  BT 下载
                </el-menu-item>

                <el-menu-item index="magnet">
                  Magnet
                </el-menu-item>

                <el-menu-item index="history">
                  下载历史
                </el-menu-item>

                <el-menu-item index="seed">
                  做种任务
                </el-menu-item>

                <el-menu-item index="upload">
                  文件上传
                </el-menu-item>

                <el-menu-item index="localsend">
                  局域网传输
                </el-menu-item>

              </el-sub-menu>


              <!-- 媒体中心 -->
              <el-sub-menu index="media">

                <template #title>

                  <el-icon>
                    <VideoPlay/>
                  </el-icon>

                  <span>媒体中心</span>

                </template>

                <el-menu-item index="video">
                  在线观看
                </el-menu-item>

                <el-menu-item index="video_local">
                  本地视频
                </el-menu-item>

                <el-menu-item index="music">
                  音乐播放
                </el-menu-item>

                <el-menu-item index="playlist">
                  歌单
                </el-menu-item>

                <el-menu-item index="history_music">
                  最近播放
                </el-menu-item>

              </el-sub-menu>


              <!-- 图片中心 -->
              <el-sub-menu index="image">

                <template #title>

                  <el-icon>
                    <Picture/>
                  </el-icon>

                  <span>图片中心</span>

                </template>

                <el-menu-item index="image_local">
                  本地图库
                </el-menu-item>

                <el-menu-item index="image_online">
                  在线图库
                </el-menu-item>

                <el-menu-item index="album">
                  相册
                </el-menu-item>

                <el-menu-item index="favorite_image">
                  收藏
                </el-menu-item>

              </el-sub-menu>


              <!-- 文件 -->
              <el-sub-menu index="file">

                <template #title>

                  <el-icon>
                    <Folder/>
                  </el-icon>

                  <span>文件管理</span>

                </template>

                <el-menu-item index="local_file">
                  本地文件
                </el-menu-item>

                <el-menu-item index="online_file">
                  在线文件
                </el-menu-item>

                <el-menu-item index="webdav">
                  WebDAV
                </el-menu-item>

                <el-menu-item index="ftp">
                  FTP
                </el-menu-item>

                <el-menu-item index="trash">
                  回收站
                </el-menu-item>

              </el-sub-menu>


              <!-- Markdown -->
              <el-sub-menu index="note">

                <template #title>

                  <el-icon>
                    <Document/>
                  </el-icon>

                  <span>Markdown笔记</span>

                </template>

                <el-menu-item index="note_all">
                  我的笔记
                </el-menu-item>

                <el-menu-item index="note_recent">
                  最近编辑
                </el-menu-item>

                <el-menu-item index="template">
                  模板
                </el-menu-item>

                <el-menu-item index="knowledge">
                  知识库
                </el-menu-item>

                <el-menu-item index="tag">
                  标签
                </el-menu-item>

              </el-sub-menu>


              <!-- 设置 -->
              <el-sub-menu index="setting">

                <template #title>

                  <el-icon>
                    <Operation/>
                  </el-icon>

                  <span>设置</span>

                </template>

                <el-menu-item index="/index/user-settings">
                  用户设置
                </el-menu-item>

                <el-menu-item index="/index/privacy-settings">
                  账号安全
                </el-menu-item>

                <el-menu-item index="download_setting">
                  下载设置
                </el-menu-item>

                <el-menu-item index="storage">
                  存储设置
                </el-menu-item>

                <el-menu-item index="system">
                  系统维护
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