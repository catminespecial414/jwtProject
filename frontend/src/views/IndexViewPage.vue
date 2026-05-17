<script setup>
import router from "@/router/index.js";
import {get, logout} from "@/net/index.js"
import {useStore} from "@/store/index.js";
import {ref} from "vue";
import {ElMessage} from "element-plus";

const store = useStore()
const loading = ref(true)

get('api/user/info', (data) =>{
  loading.value = false
  console.log("STORE BEFORE:", store.user)
  store.setUser?.(data)
  console.log("STORE AFTER:", store.user)
})
function UserLogout(){
  store.clearUser()
  logout(()=>{ router.push('/') })
  //先占位
  const errorHandler = ()=> true;
}
</script>

<template>
  <div>
    <el-button @click="UserLogout">Logout</el-button>
  </div>
  <div class="main-content" v-loading="loading" element-loading-text="Loading...">
    <el-container style="height: 100vh" v-if="!loading">
      <el-header class="main-content-header">
        <el-image class="logo-image" src="src/assets/1778602022908.jpeg"/>
        <div style="flex:1" class="user-info">
          <div class="profile">
            <div>{{ store.user.username }}</div>
            <div>{{ store.user.email }}</div>
          </div>
          <el-avatar :size="33" src="src/assets/1778602022908.jpeg"></el-avatar>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">Aside</el-aside>
        <el-main>Main</el-main>
      </el-container>
    </el-container>
  </div>
</template>

<style scoped lang="less">
.main-content{
  width: 100vw;
  height: 100vh;
}
.main-content-header{
  border-bottom: solid 1px var(--el-border-color);
  height: 55px;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  .logo-image{
    height: 33px;
  }
  .user-info{
    display: flex;
    justify-content: flex-end;
    align-items: center;
  }
}
.profile{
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
</style>