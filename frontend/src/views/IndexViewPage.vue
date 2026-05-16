<script setup>
import router from "@/router/index.js";
import {logout} from "@/net/index.js"
import {ElMessage} from "element-plus";
function UserLogout(){
  // ElMessage.info("please waiting...")
  logout(()=>{ router.push('/') })
  //先占位
  const errorHandler = ()=> true;
}
</script>

<template>
  <div class="main-content">
    <el-container>
      <el-header class="main-content-header">
        <el-image class="logo-image" src="src/assets/1778602022908.jpeg"/>
        <div style="flex:1" class="user-info">
          <div class="profile">
            <div>username</div>
            <div>email</div>
          </div>
          <el-avatar :size="33" src="src/assets/1778602022908.jpeg" @error="errorHandler"></el-avatar>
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