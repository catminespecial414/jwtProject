<script setup>
import {useDark} from "@vueuse/core";
import {useDelayedToggle} from "element-plus";
import {onMounted, ref} from "vue";
import {isUnauthorized} from "@/net/index.js";
import {apiUserInfo} from "@/net/api/user.js";
import {provide} from "vue";
import zhCn from "element-plus/es/locale/lang/zh-cn";

const loading = ref(false)

useDark({
  selector: 'html',
  attribute: 'class',
  valueLight: 'light',
  valueDark: 'dark',
})

useDark(
    {
      onChanged(dark) {
        useDelayedToggle(dark)
      }
    }
)
provide('userLoading', loading)

onMounted(() => {
  if(!isUnauthorized()){
    apiUserInfo(loading)
  }
})

</script>

<template>
  <el-config-provider :locale="zhCn">
    <div>
      <router-view/>
    </div>
  </el-config-provider>
</template>

<style scoped>

</style>
