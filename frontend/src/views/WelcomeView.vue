<script setup>
// import { Live2DCubismFramework } from "@/live2d/Framework/src/live2dcubismframework"; // Adjust path as needed
//
//
// // Function to initialize the Live2D model
// const initializeLive2D = () => {
//   const canvas = document.getElementById("live2dCanvas");
//   if (!canvas) {
//     console.error("Canvas element not found!");
//     return;
//   }
//
//   // Set up the Live2D rendering context
//   const gl = canvas.getContext("webgl") || canvas.getContext("experimental-webgl");
//   if (!gl) {
//     console.error("WebGL not supported!");
//     return;
//   }
//
//   // Load the Live2D model (example: Anan model)
//   Live2DCubismFramework.loadModel(
//     "/live2d/Samples/Resources/Anan/Anan.model3.json", // Path to the model JSON file
//     gl,
//     (model) => {
//       // Render the model
//       model.startAnimation();
//     },
//     (error) => {
//       console.error("Failed to load Live2D model:", error);
//     }
//   );
// };
//
// // Initialize the Live2D model when the component is mounted
// onMounted(() => {
//   initializeLive2D();
// });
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