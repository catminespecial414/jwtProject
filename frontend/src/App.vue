<script setup>
import {useDark} from "@vueuse/core";
import {useDelayedToggle} from "element-plus";
import {onMounted, ref} from "vue";
import {isUnauthorized} from "@/net/index.js";
import {getUserInfo} from "@/net/api/user.js";
import {provide} from "vue";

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
    getUserInfo(loading)
  }
})

</script>

<template>
  <div>
    <router-view/>
  </div>
</template>

<style scoped>

</style>
