<script setup>
import {useStore} from "@/store/index.js";
import {apiForumType} from "@/net/api/forum.js";

const store = useStore()
apiForumType((data) => {
  const array = []
  array.push({
    label: '全部',
    value: 'all',
    id: 0,
    color: 'linear-gradient(45deg, white, red, blue, gold, green, orange)'
  })
  data.forEach((item) => {
    array.push(item)
  })
  store.forum.types = array
}, () => {})
</script>

<template>
  <router-view v-slot="{ Component }">
    <transition name="el-fade-in-linear" mode="out-in">
      <keep-alive include="TopicList">
        <component :is="Component"></component>
      </keep-alive>
    </transition>
  </router-view>
  <el-backtop target=".main-content-page .el-scrollbar__wrap" :right="20" :bottom="70"/>
</template>
