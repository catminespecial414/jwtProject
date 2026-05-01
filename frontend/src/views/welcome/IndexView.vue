<script setup>
import router from "@/router/index.js";
import {logout} from "@/net/index.js"
import {ElMessage} from "element-plus";
function UserLogout(){
  // ElMessage.info("please waiting...")
  logout(()=>{ router.push('/') })
}
</script>

<template>
  <div>
    <el-button @click="UserLogout">退出登录</el-button>
  </div>
</template>