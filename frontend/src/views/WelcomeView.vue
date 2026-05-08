<script setup>
import { startLive2D} from "@/live2d/main.ts";
import {onMounted} from "vue";
onMounted(() => {
  startLive2D()
  console.log("Live2D init called")
})
</script>

<template>
  <div style="width: 100vw; height: 100vh;overflow: hidden;display: flex">
    <div style="flex: 1; background-color: black">
      <!-- Replace the static image with a canvas -->
      <el-image fit="cover" src="src/assets/nekooni.jpg" slot="error" class="el-image"></el-image>
<!--      <canvas id="live2dCanvas" class="live2d-canvas"></canvas>-->
    </div>
    <div class="welcome-title">
      <div id="main-title">by catmine</div>
      <div style="margin-top: 5px">2026</div>
      <div></div>
    </div>
    <div class="right-card">
      <router-view v-slot="{ Component }">
        <transition name="el-fade-in-linear" mode="out-in">
          <component :is="Component"></component>
        </transition>
      </router-view>
    </div>
    <div class="model">
    </div>
  </div>
</template>

<style scoped>
.welcome-title{
  color: white;
  font-family: Avenir,serif;
  position: absolute;
  bottom: 30px;
  left: 30px;
  text-shadow: 0 0 1px wheat;
}
.welcome-title #main-title {
  font-size: large;
  font-weight: bold;
}
.right-card {
  width: 400px;
  z-index: 1;
  background-color: var(--el-bg-color);
}
/* 确保图片完全覆盖左侧区域 */
.el-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: top; /* 确保图片从顶部开始覆盖 */
}
.live2d-canvas {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: top; /* Ensure the model is positioned correctly */
}
</style>