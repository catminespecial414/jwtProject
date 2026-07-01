<script setup>

import {Back, Comment, Setting} from "@element-plus/icons-vue";
import {useStore} from "@/store/index.js";
import router from "@/router/index.js";
import {isRoleAdmin, logout} from "@/net/index.js";
import {computed} from "vue";
import {useRoute} from "vue-router";
const store = useStore()
const route = useRoute()
const isAdminPage = computed(() => {return route.path.startsWith('/admin')})

//退出登录
function UserLogout() {
  store.clearUser()
  logout(() => {
    router.push('/')
  })
}

</script>

<template>
  <div class="user-info">
    <slot/>
    <div style="margin-right: 10px" v-if="isRoleAdmin ()">
      <el-button type="primary" size="small" v-if="isAdminPage" @click="router.push('/index')">
        前往客户端
      </el-button>
      <el-button type="danger" size="small" v-else @click="router.push('/admin')">
        前往管理端
      </el-button>
    </div>
    <div class="profile">
      <div>{{store.user.username}}</div>
      <div>{{store.user.email}}</div>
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
<!--        <el-dropdown-item>-->
<!--          <el-icon>-->
<!--            <Comment/>-->
<!--          </el-icon>-->
<!--          我的评论-->
<!--        </el-dropdown-item>-->
        <div v-if="isRoleAdmin()">
          <el-dropdown-item v-if="isAdminPage" @click="router.push('/index')">
            <el-icon>
              <Setting/>
            </el-icon>
            前往客户端
          </el-dropdown-item>
          <el-dropdown-item v-else @click="router.push('/admin')">
            <el-icon>
              <Setting/>
            </el-icon>
            前往管理端
          </el-dropdown-item>
        </div>
        <el-dropdown-item @click="UserLogout" divided>
          <el-icon>
            <Back/>
          </el-icon>
          退出
        </el-dropdown-item>
      </template>
    </el-dropdown>
  </div>
</template>

<style scoped>
.user-info {
  width: 320px;
  margin-left: auto;

  display: flex;
  justify-content: flex-end;
  align-items: center;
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
</style>