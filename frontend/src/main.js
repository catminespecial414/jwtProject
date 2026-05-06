import { createApp } from 'vue'
import App from './App.vue'
import router from "./router/index.js";
//引入icon
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
//引入黑暗模式
import 'element-plus/theme-chalk/dark/css-vars.css'
// 引入 Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// //引入Live2d
// import { LAppDelegate}  from "@/live2d/Samples/TypeScript/Demo/src/lappdelegate.ts";
import axios from "axios";

axios.defaults.baseURL = "http://localhost:8080"

const app = createApp(App)
app.use(router)

// 注册 Element Plus
app.use(ElementPlus)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}
//
// // 原main.ts代码
// /**
//  * ブラウザロード後の処理
//  */
// window.addEventListener(
//     'load',
//     () => {
//         // Initialize WebGL and create the application instance
//         if (!LAppDelegate.getInstance().initialize()) {
//             return;
//         }
//
//         LAppDelegate.getInstance().run();
//     },
//     { passive: true }
// );
//
// /**
//  * 終了時の処理
//  */
// window.addEventListener(
//     'beforeunload',
//     () => LAppDelegate.releaseInstance(),
//     { passive: true }
// );

app.mount('#app')
