<script setup>
import router from "@/router/index.js";
import {get, logout} from "@/net/index.js"
import {useStore} from "@/store/index.js";
import {ref} from "vue";
import {ElMessage} from "element-plus";
import {ChatLineRound, Document, Headset} from "@element-plus/icons-vue";

const store = useStore()
const loading = ref(true)

get('api/user/info', (data) => {
  loading.value = false
  console.log("STORE BEFORE:", store.user)
  store.setUser?.(data)
  console.log("STORE AFTER:", store.user)
})

function UserLogout() {
  store.clearUser()
  logout(() => {
    router.push('/')
  })
  //先占位
  const errorHandler = () => true;
}

//aside相关

const isCollapse = ref(true)
const handleOpen = (key, keyPath) => {
  console.log(key, keyPath)
}
const handleClose = (key, keyPath) => {
  console.log(key, keyPath)
}

</script>

<template>
  <div>
    <el-button @click="UserLogout">Logout</el-button>
  </div>
  <div v-loading="loading" class="main-content" element-loading-text="Loading...">
    <el-container v-if="!loading" style="height: 100vh">
      <el-header class="main-content-header">
        <el-image class="logo-image" src="src/assets/1778602022908.jpeg"/>
        <div class="user-info" style="flex:1">
          <div class="profile">
            <div>{{ store.user.username }}</div>
            <div>{{ store.user.email }}</div>
          </div>
          <el-avatar :size="33" src="src/assets/1778602022908.jpeg"></el-avatar>
        </div>
      </el-header>
      <el-container>
        <el-aside width="230px">

          <!-- 展开折叠 -->
          <el-radio-group
              v-model="isCollapse"
              style="margin:10px"
          >
            <el-radio-button :value="false">
              Expand
            </el-radio-button>

            <el-radio-button :value="true">
              Collapse
            </el-radio-button>
          </el-radio-group>

          <el-scrollbar
              style="height: calc(100vh - 55px)"
          >

            <el-menu
                class="el-menu-vertical"
                :collapse="isCollapse"
                style="height: calc(100vh - 55px)"
                default-active="dashboard"
                unique-opened
                @open="handleOpen"
                @close="handleClose"
            >

              <!-- 仪表盘 -->
              <el-menu-item index="dashboard">

                <el-icon>
                  <DataAnalysis/>
                </el-icon>

                <template #title>
                  <span>仪表盘</span>
                </template>

                <el-tag
                    v-show="!isCollapse"
                    class="menu-tag"
                    size="small"
                    effect="plain"
                >
                  new
                </el-tag>

              </el-menu-item>


              <!-- 帖子 -->
              <el-menu-item index="forum">

                <el-icon>
                  <ChatLineRound/>
                </el-icon>

                <template #title>
                  <span>帖子广场</span>
                </template>

              </el-menu-item>


              <!-- 下载中心 -->
              <el-sub-menu index="download">

                <template #title>

                  <el-icon>
                    <Download/>
                  </el-icon>

                  <span>下载中心</span>

                </template>

                <el-menu-item index="bt">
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

                <el-menu-item index="user">
                  用户设置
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
        <el-main>Main</el-main>
      </el-container>
    </el-container>
  </div>
</template>

<style lang="less" scoped>
.main-content {
  width: 100vw;
  height: 100vh;
}

.main-content-header {
  border-bottom: solid 1px var(--el-border-color);
  height: 55px;
  display: flex;
  align-items: center;
  box-sizing: border-box;

  .logo-image {
    height: 33px;
  }

  .user-info {
    display: flex;
    justify-content: flex-end;
    align-items: center;
  }
}

.profile {
  text-align: left;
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