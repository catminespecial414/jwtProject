<script setup>
import router from "@/router/index.js";
import {get, logout} from "@/net/index.js"
import {useStore} from "@/store/index.js";
import {ref} from "vue";
import {ElMessage} from "element-plus";
import {ChatLineRound, DataAnalysis, Document, Headset, Operation, Picture} from "@element-plus/icons-vue";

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
        <el-aside width="200px">
          <el-radio-group v-model="isCollapse" style="margin-bottom: 10px; margin-top: 10px; margin-left: 10px;">
            <el-radio-button :value="false">expand</el-radio-button>
            <el-radio-button :value="true">collapse</el-radio-button>
          </el-radio-group>
          <el-scrollbar style="min-height: calc(100vh - 55px)">
            <el-menu
                :collapse="isCollapse"
                class="el-menu-vertical"
                default-active="2"
                style="height: calc(100vh - 55px)"
                @close="handleClose"
                @open="handleOpen"
            >
              <el-menu-item-group>
                <el-menu-item>
                  <el-icon>
                    <ChatLineRound/>
                  </el-icon>
                  <template #title><span>帖子广场</span></template>
                </el-menu-item>
              </el-menu-item-group>
              <el-menu-item>
                <el-icon>
                  <Document/>
                </el-icon>
                <template #title><span>资源管理</span></template>
              </el-menu-item>
              <el-menu-item>
                <el-icon>
                  <Picture/>
                </el-icon>
                <template #title><span>图床</span></template>
              </el-menu-item>
              <el-sub-menu>
                <template #title>
                  <el-icon>
                    <Headset/>
                  </el-icon>
                  <span>音乐</span>
                </template>
                <el-menu-item>歌曲</el-menu-item>
                <el-menu-item>专辑</el-menu-item>
              </el-sub-menu>
              <el-menu-item>
                <el-icon>
                  <DataAnalysis/>
                </el-icon>
                <template #title>
                  <span>统计信息</span>
                </template>
                <el-tag v-show="!isCollapse" class="menu-tag" effect="plain" size="small">new</el-tag>
              </el-menu-item>
              <el-menu-item>
                <el-icon>
                  <Operation/>
                </el-icon>
                <template #title><span>设置</span></template>
              </el-menu-item>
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