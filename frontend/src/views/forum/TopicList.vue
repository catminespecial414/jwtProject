<script setup lang="js">

import {Clock, Link, Paperclip, Search} from "@element-plus/icons-vue";
import {computed, reactive, ref} from "vue";
import bilibili from "@/assets/bilibili.png"
import {get, post} from "@/net/index.js";
import {ElMessage} from "element-plus";
import {useStore} from "@/store/index.js";

const type = ref('')

// const types = reactive([])
const store = useStore()

const keyword = ref('')

const topicList = ref(null)

const today = computed(() => {
  const date = new Date();
  return `${date.getFullYear()}/${date.getMonth() + 1}/${date.getDate()}`
});

post("api/forum/type", () => {
}, (data) => store.forum.types = data)

function getTopicList() {
  get("api/forum/list-topic?page=1&type=0&filter=time", (data) => {
    topicList.value = data
  })
}

getTopicList()

const mode = [{
  name: 'search',
  description: '搜索帖子内容',
  icon: 'Search'
}, {
  name: 'edit',
  description: '点击编辑帖子',
  icon: 'Edit'
}]

const currentMode = ref(mode[0])

const changeMode = (item) => {
  currentMode.value = item
}

const getTypeLabel = (value) => {
  return store.forum.types.find(t => t.value === value)?.label
}

//天气相关

const weatherMessage = reactive({
  location: {},
  now: {},
  recents: {},
  success: false
})
navigator.geolocation.getCurrentPosition(currentPosition => {
  const longitude = currentPosition.coords.longitude;
  const latitude = currentPosition.coords.latitude;
  post("/api/forum/weather?latitude=" + latitude + "&longitude=" + longitude, (data) => {

  }, (data) => {
    Object.assign(weatherMessage, data)
    weatherMessage.success = true;
  })
}, (error) => {
  ElMessage.warning("获取地理位置信息失败!请稍后再试")
}, {
  timeout: 3000,
  enableHighAccuracy: true
})

//editor相关
const editor = ref(false)

//type相关

</script>

<template>
  <div style="display: flex;margin: 10px auto; gap: 20px;max-width: 1000px;padding-left: 10px;padding-right: 10px;">
    <div style="flex: 1">
      <LightCard class="search-bar">
        <el-input
            v-model="keyword"
            :placeholder=currentMode.description
            size="large"
            style="flex:1"
            @click="currentMode.name === 'edit' ? editor = true : editor = false"
        >
          <template #prepend>
            <el-dropdown @command="changeMode">
              <el-icon>
                <component :is="currentMode.icon"/>
              </el-icon>

              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                      v-for="i in mode"
                      :key="i.name"
                      :command="i"
                  >
                    {{ i.name.toUpperCase() }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <template #prefix>
            <el-tag
                v-if="type"
                size="small"
                closable
                @close="type=''"
                plain
            >
              {{ getTypeLabel(type) }}
            </el-tag>
          </template>
        </el-input>

        <el-select
            v-model="type"
            style="width:80px"
            size="large"
        >
          <el-option
              :disabled="store.forum.types.length === 0"
              v-for="item in store.forum.types"
              :key="item.value"
              :value="item.value"
              :label="item.label"
              >
            <div>
              <color-dot :color="item.color"/>
              {{ item.label }}
            </div>
          </el-option>
        </el-select>

        <el-button type="primary" size="large" plain style="width: 90px">
          {{ currentMode.name.toUpperCase() }}
        </el-button>
        <!--首项话题-->
      </LightCard>
      <div style="margin-top: 10px;display: flex;flex-direction: column;gap: 10px">
        <light-card class="topic-card" v-for="item in 1"></light-card>

        <!--一般话题-->
        <LightCard class="topic-card" v-for="item in topicList">
          <div style="display: flex; margin: 10px 0 0 0">
            <div>
              <el-avatar :size="30" :src="store.avatarUserUrl(item.avatar)"/>
            </div>
            <div style="margin-left: 7px;transform: translateY(1px)">
              <div style="font-size: 13px;font-weight: bold">{{item.username}}</div>
              <div style="font-size: 12px;color: grey">
                <el-icon><Clock/></el-icon>
                <div style="margin-left: 2px;display: inline-block;transform: translateY(-2px)">
                  {{new Date(item.time).toLocaleString()}}
                </div>
              </div>
            </div>
          </div>
          <div style="display: flex;margin-top: 5px">
            <div class="topic-type" :style="{color: store.parseIdToTypeColor(item.type) + 'AA',
             borderColor: store.parseIdToTypeColor(item.type) + 'FF ',
             backgroundColor: store.parseIdToTypeColor(item.type) + '11',}">
              {{ store.parseIdToType(item.type) }}
            </div>
            <span style="font-weight: bold;font-size: 15px; margin-left: 5px">{{ item.title }}</span>
          </div>
          <div class="topic-content">{{ item.topicDescription }}</div>
          <div style="display: grid;grid-template-columns: repeat(3, 1fr);grid-gap: 10px;">
            <el-image class="topic-image" v-for="img in item.images" :src="img" fit="cover"/>
          </div>
        </LightCard>
      </div>
    </div>
    <div style="width: 280px">
      <div style="position:sticky; top: 10px;">
        <LightCard>
          <div style="margin: 10px 0;">
            <el-icon style="margin-right: 3px; translate:0 10%">
              <Paperclip/>
            </el-icon>
            论坛公告
          </div>
          <el-divider style="margin: 10px 0;"/>
          <div style="margin: 10px;font-size: 14px;color: gray">
            balabala;
          </div>
        </LightCard>
        <light-card style="margin-top: 10px;">
          <div style="margin: 10px 0;">
            <el-icon style="margin-right: 3px; translate:0 10%">
              <Paperclip/>
            </el-icon>
            天气
          </div>
          <el-divider style="margin: 10px 0;"/>
          <weather :data="weatherMessage"/>
        </light-card>
        <light-card style="margin-top: 10px;padding: 10px">
          <div class="info_text">
            <div>当前日期:</div>
            <div>{{ today }}</div>
          </div>
          <div class="info_text">
            <div>当前IP地址:</div>
            <div>"127.0.0.1"</div>
          </div>
        </light-card>
        <light-card style="margin-top: 10px;background-color: var(--el-datepicker-bg-color)">
          <div style="margin: 10px 0;">
            <el-icon style="margin-right: 3px; translate:0 10%">
              <Link/>
            </el-icon>
            友情连接
          </div>
          <el-divider style="margin: 10px 0;"/>
          <div
              style="display: grid;grid-template-columns: repeat(2,1fr);grid-gap: 10px;margin-top: 10px;padding-bottom: 20px">
            <div class="friend-link">
              <a
                  href="https://www.bilibili.com"
                  target="_blank">
                <el-image style="max-height: 30px;height: 100%" fit="contain"
                          :src="bilibili"/>
              </a>
            </div>
            <div class="friend_link">
              <a
                  href="https://element-plus.org/zh-CN/"
                  target="_blank">
                <el-image style="max-height: 30px;height: 100%" fit="contain"
                          src="https://element-plus.org/images/element-plus-logo.svg"/>
              </a>
            </div>
          </div>
        </light-card>
      </div>

    </div>
    <div>
      <topic-editor :show="editor" :types="store.forum.types" @close="editor = false" @sucess="editor = false; getTopicList()"/>
    </div>
  </div>
</template>

<style scoped lang="less">
.info_text {
  display: flex;
  justify-content: space-between;
  color: gray;
  font-size: 14px;
}

.friend-link {
  text-align: center;
  border-radius: 5px;
  overflow: hidden;
}

.search-bar {
  display: flex;
  gap: 12px;
  padding: 15px;
  align-items: center;

  &:hover {
    cursor: pointer;
  }
}

.search-bar .el-input {
  flex: 1;
}

.topic-card {
  padding: 10px;
  transition: all .2s ease;

  &:hover {
    transform: translateY(-2px) scale(1.015);
    cursor: pointer;
  }

  .topic-content {
    font-size: 15px;
    color: gray;
    margin: 5px 0;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 3;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.topic-type {
  padding: 0 10px;
  display: inline-block;
  border-radius: 10px;
  border: 0.5px solid grey;
  font-size: 10px;
}

.topic-image{
  border-radius: 5px;
  max-height: 80px;
  overflow: hidden;
}
</style>