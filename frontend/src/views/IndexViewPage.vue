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
  <div class="common-layout">
    <el-container>
      <el-header>Header</el-header>
      <el-container>
        <el-aside width="200px">Aside</el-aside>
        <el-main>Main</el-main>
      </el-container>
    </el-container>
  </div>
</template>
