<script setup>

import bilibili from "@/assets/bilibili.png";
import {User, Location, ChatDotSquare, Setting, DataAnalysis, Tools, Message} from "@element-plus/icons-vue";
import {inject, onMounted, ref} from 'vue';
import {Fold, Expand} from '@element-plus/icons-vue'
import UserInfo from "@/components/UserInfo.vue";
import router from "@/router/index.js";
import {useRoute} from "vue-router";

const isCollapse = ref(false);
const loading = inject('userLoading')

// 展开/收起图标

const ExpandIcon = Expand
const CollapseIcon = Fold

const adminMenu = [
  {
    title: '仪表盘',
    icon: DataAnalysis,
  },
  {
    title: '论坛广场',
    icon: Location,
    sub: [
      {title: '用户管理', icon: User, index: '/admin/user'},
      {title: '帖子管理', icon: ChatDotSquare, index: '/admin/forum'},
      {title: '邮件管理', icon: Message, index: '/admin/email'}
    ]
  },
  {
    title: '系统设置',
    icon: Setting,
    sub: [
      {title: '基础配置', icon: Tools, index: 'basic-config'},
      {title: '权限管理', icon: User, index: 'permission'}
    ]
  }
]
//tab页
const route = useRoute()
const pageTabs = ref([])

function addTab(menu) {
  if(!menu.title) return;
  if(pageTabs.value.findIndex((tab) => tab.name === menu.index) < 0) {
    pageTabs.value.push({title: menu.title, name: menu.index})
  }
}

function handleTabChange({props}){
  console.log(props)
  router.push(props.name)
}

function handleTabClose(name) {

  const index = pageTabs.value.findIndex(item => item.name === name)
  console.log(index)
  const isCurrentPage = name === route.fullPath
  pageTabs.value.splice(index, 1)

  if(pageTabs.value.length > 0){
    if(isCurrentPage){
      if (index >= pageTabs.value.length) {
        router.push(pageTabs.value[index - 1].name)
      } else {
        router.push(pageTabs.value[index].name)
      }
    }
  }else {
    router.push("/admin")
  }
}
onMounted(() => {
  const initPage = () =>{
    adminMenu.flatMap(menu => menu.sub)
        .find(sub => sub.index === route.fullPath)
    if(initPage){
      addTab(initPage)
    }
  }
})
</script>

<template>
  <div class="admin-content" v-loading="loading" element-loading-text="Loading...">
    <el-container style="height: 100%" >
      <el-aside :width="isCollapse ? '64px' : '230px'" class="admin-content-aside" style="transition: width 0.3s;">
        <div class="logo-box">
          <el-image v-if="!isCollapse" class="logo-image" :src="bilibili"/>
          <el-icon v-else style="font-size: 24px; color: var(--el-color-primary);">
            <Setting/>
          </el-icon>
        </div>
        <el-scrollbar style="height: calc(100vh - 35px);border: none" class="admin-scrollbar">
          <el-menu
              router
              :collapse="isCollapse"
              :default-active="$route.path"
              :default-openeds="['1','2']"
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
                            @click="addTab(subMenu)"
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
        <div class="tab-bar-container">
          <el-tabs
              type="card"
              closable
              @tab-click="handleTabChange"
              @tab-remove="handleTabClose"
              :model-value="route.fullPath"
              class="browser-tabs"
          >
            <el-tab-pane v-for="tab in pageTabs" :label="tab.title" :name="tab.name" :key="tab.name"></el-tab-pane>
          </el-tabs>
        </div>
          <user-info/>
        </el-header>
        <el-main>
          <router-view v-slot="{Component}">
            <keep-alive>
              <component :is="Component"/>
            </keep-alive>
          </router-view>
        </el-main>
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
    justify-content: space-between;
    position: relative;
    // background-color: var(--el-bg-color-page);
    padding: 0 12px;
  }

  // 浏览器标签页样式
  .tab-bar-container {
    flex: 1;
    overflow: hidden;
    display: flex;
    align-items: flex-end;
    height: 100%;
    padding-bottom: 0;

    .browser-tabs {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: flex-end;

      // 隐藏 Element Plus tabs 的默认下边距
      :deep(.el-tabs__header) {
        margin: 0;
        border-bottom: none;
        display: flex;
        align-items: flex-end;
        height: 100%;
      }

      :deep(.el-tabs__nav-wrap) {
        height: 100%;
        display: flex;
        align-items: flex-end;
      }

      :deep(.el-tabs__nav-scroll) {
        height: 100%;
        display: flex;
        align-items: flex-end;
        overflow-x: auto;
        overflow-y: hidden;

        // 隐藏滚动条但保持可滚动
        scrollbar-width: none;
        -ms-overflow-style: none;
        &::-webkit-scrollbar {
          display: none;
        }
      }

      :deep(.el-tabs__nav) {
        display: flex;
        align-items: flex-end;
        border: none;
        height: 100%;
        float: none;
      }

      // 标签项样式
      :deep(.el-tabs__item) {
        height: 32px;
        line-height: 32px;
        padding: 0 16px;
        margin-right: 2px;
        border: 1px solid var(--el-border-color-light);
        border-bottom: none;
        border-radius: 6px 6px 0 0;
        background-color: var(--el-fill-color-light);
        color: var(--el-text-color-regular);
        font-size: 13px;
        transition: all 0.2s ease;
        position: relative;
        top: 1px;
        flex-shrink: 0;

        &:hover {
          background-color: var(--el-bg-color);
          color: var(--el-color-primary);
        }

        // 激活状态
        &.is-active {
          background-color: var(--el-bg-color);
          color: var(--el-color-primary);
          border-color: var(--el-border-color);
          font-weight: 500;
          box-shadow: 0 -2px 4px rgba(0, 0, 0, 0.04);

          &::after {
            content: '';
            position: absolute;
            bottom: -1px;
            left: 0;
            right: 0;
            height: 1px;
            background-color: var(--el-bg-color);
          }
        }

        // 关闭按钮样式
        .is-icon-close {
          margin-left: 6px;
          font-size: 12px;
          border-radius: 50%;
          transition: all 0.2s;

          &:hover {
            background-color: var(--el-color-danger-light-7);
            color: var(--el-color-danger);
          }
        }
      }
    }
  }
}

</style>