<script setup>

import bilibili from "@/assets/bilibili.png";
import {User, Location, ChatDotSquare, Setting, DataAnalysis, Tools} from "@element-plus/icons-vue";
import {ref} from 'vue';
import {Fold, Expand} from '@element-plus/icons-vue'
import {get} from "@/net/index.js";
import {useStore} from "@/store/index.js"

const isCollapse = ref(false);
const loading = ref(true)

const store = useStore()

get('api/user/info', (data) => {
  loading.value = false
  store.setUser?.(data)
})

// 展开/收起图标

const ExpandIcon = Expand
const CollapseIcon = Fold

const adminMenu = [
  {
    title: '仪表盘',
    icon: DataAnalysis,
    index: 'dashboard'
  },
  {
    title: '论坛广场',
    icon: Location,
    index: 'forum',
    sub: [
      {title: '用户管理', icon: User, index: 'user-manage'},
      {title: '帖子管理', icon: ChatDotSquare, index: 'topic-manage'}
    ]
  },
  {
    title: '系统设置',
    icon: Setting,
    index: 'system',
    sub: [
      {title: '基础配置', icon: Tools, index: 'basic-config'},
      {title: '权限管理', icon: User, index: 'permission'}
    ]
  }
]
</script>

<template>
  <div class="admin-content" v-loading="loading" element-loading-text="Loading...">
    <el-container style="height: 100%" v-if="!loading">
      <el-aside :width="isCollapse ? '64px' : '230px'" class="admin-content-aside" style="transition: width 0.3s;">
        <div class="logo-box">
          <el-image v-if="!isCollapse" class="logo-image" :src="bilibili"/>
          <el-icon v-else style="font-size: 24px; color: var(--el-color-primary);">
            <Setting/>
          </el-icon>
        </div>
        <el-scrollbar style="height: calc(100vh - 35px);border: none" class="admin-scrollbar">
          <el-menu
              :collapse="isCollapse"
              :default-active="'1'"
              :default-openeds="['2']"
              unique-opened
              collapse-transition
              style="min-height: calc(100vh - 35px);border: none"
          >
            <!-- 收起展开按钮 -->
            <el-menu-item
                index="toggle"
                @click="isCollapse = !isCollapse"
                style="display:flex; justify-content:center;height: 30px"
            >
              <el-icon>
                <component :is="isCollapse ? ExpandIcon : CollapseIcon"/>
              </el-icon>
            </el-menu-item>
            <!-- 菜单项 -->
            <el-sub-menu :index="(index + 1).toString()"
                         v-for="(menu, index) in adminMenu">
              <template #title>
                <el-icon>
                  <component :is="menu.icon"/>
                </el-icon>
                <span><b>{{ menu.title }}</b></span>
              </template>
              <el-menu-item :index="subMenu.index"
                            @click="addAdminTab(subMenu)"
                            v-for="subMenu in menu.sub">
                <template #title>
                  <el-icon>
                    <component :is="subMenu.icon"/>
                  </el-icon>
                  {{ subMenu.title }}
                </template>
              </el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-scrollbar>
      </el-aside>
      <el-container>
        <el-header class="admin-header">
        <div style="display: flex">
        </div>
          <user-info/>
        </el-header>
        <el-main>Main</el-main>
      </el-container>
    </el-container>
  </div>
</template>


<style scoped lang="less">
.admin-content {
  width: 100vw;
  height: 100vh;
  background-color: var(--el-bg-color);

  .admin-content-aside {
    border-right: 1px solid var(--el-border-color);
    background-color: var(--el-bg-color);
    overflow: hidden;

    .logo-box {
      text-align: center;
      padding: 0 0;
      height: 55px;
      display: flex;
      align-items: center;
      justify-content: center;
      //border-bottom: 1px solid var(--el-border-color-lighter);

      .logo-image {
        height: 32px;
        transition: all 0.3s;
      }

      .admin-scrollbar {
        flex: 1;
        min-height: 0;
      }
    }
  }

  .admin-header {
    border-bottom: solid 1px var(--el-border-color);
    height: 55px;
    display: flex;
    align-items: center;
    position: relative;
  }
}

</style>