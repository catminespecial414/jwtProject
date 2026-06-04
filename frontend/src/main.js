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
import {createPinia} from "pinia";

// //引入Live2d
// import { LAppDelegate}  from "@/live2d/Samples/TypeScript/Demo/src/lappdelegate.ts";
import axios from "axios";

axios.defaults.baseURL = "http://localhost:8080"
// axios.defaults.baseURL = "http://127.0.0.1:8080"

//引入quill
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css';

const app = createApp(App)

app.mount('QuillEditor', QuillEditor)

const pinia = createPinia()
app.use(pinia)
// 注册 Element Plus
app.use(ElementPlus)
app.use(router)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

app.mount('#app')
