<script setup lang="js">

import {
  Clock,
  CollectionTag,
  Compass,
  Document,
  Edit,
  Link, Lock,
  Microphone,
  Paperclip,
  Picture
} from "@element-plus/icons-vue";
import {computed, onMounted, reactive, ref, watch} from "vue";
import bilibili from "@/assets/bilibili.png"
import {get, post} from "@/net/index.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
import {useStore} from "@/store/index.js";
import {apiForumWeather} from "@/net/api/forum.js";

const store = useStore()

const topic = reactive({
  topicList: [],
  page: 1,
  type: 0,
  end: false,
  top: [],
  loading: false
})

const today = computed(() => {
  const date = new Date();
  return `${date.getFullYear()}/${date.getMonth() + 1}/${date.getDate()}`
});


function getTopicList() {
  if (topic.end || topic.loading) return
  topic.loading = true
  get(`api/forum/list-topic?page=${topic.page}&type=${topic.type}&filter=time`, (data) => {
    if (data) {
      data.forEach((item) => {

        item.interact = {
          favourite: {
            active: true,
            count: 666
          },
          like: {
            active: item.like > 0,
            count: item.like
          },
          collect: {
            active: item.collect > 0,
            count: item.collect
          }
        }
        topic.topicList.push(item);
      })
      topic.page++
    }
    if (!data || data.length < 10)
      topic.end = true
    topic.loading = false
  })
}

function onTopicCreate() {
  editor.value = false
  resetTopicList()
}

function resetTopicList() {
  topic.topicList = []
  topic.page = 1
  topic.end = false
  topic.loading = false
  getTopicList()
}

get("api/forum/top-list-topic", (data) => {
  topic.top = data
}, {})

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
  return store.forum.types.find(t => t.id === value)?.label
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
  apiForumWeather(latitude, longitude, (data) => {
    Object.assign(weatherMessage, data)
    weatherMessage.success = true;
  }, (msg) => {
    ElMessage.warning("获取天气信息失败: " + msg)
  })
}, () => {
  ElMessage.warning("获取地理位置信息失败!请稍后再试")
}, {
  timeout: 10000,
  enableHighAccuracy: false
})

//editor相关
const editor = ref(false)

//type相关

watch(() => topic.type, () => {
  resetTopicList()
}, {
  immediate: true
})

//我的收藏列表相关
const collect = ref(false)

//获取IP地址
const IP = ref()
onMounted(async () => {
  const res = await fetch('https://api.ipify.org?format=json')
  const data = await res.json()
  IP.value = data.ip
})

</script>

<template>
  <div style="display: flex;margin: 10px auto; gap: 20px;max-width: 1000px;padding-left: 10px;padding-right: 10px;">
    <div style="flex: 1">

      <!--搜索栏-->
      <LightCard class="search-bar">
        <div
            class="search-input"
            @click="currentMode.name === 'edit' ? editor = true : editor = false"
        >
          <el-icon class="search-icon">
            <component :is="currentMode.icon"/>
          </el-icon>

          <span class="placeholder">
      {{ currentMode.description }}
    </span>

          <el-tag
              v-if="topic.type"
              size="small"
              closable
              @close.stop="topic.type = 0"
          >
            {{ getTypeLabel(topic.type) }}
          </el-tag>
        </div>

        <div class="search-toolbar">
          <el-dropdown @command="changeMode">
            <el-icon>
              <Edit/>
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

          <el-icon>
            <Document/>
          </el-icon>
          <el-icon>
            <Compass/>
          </el-icon>
          <el-icon>
            <Picture/>
          </el-icon>
          <el-icon>
            <Microphone/>
          </el-icon>
        </div>
      </LightCard>

      <!--首项帖子-->
      <light-card style="display: flex;flex-direction: column;gap: 10px;margin-top: 10px;padding: 10px 10px">
        <div class="top-topic-card" v-for="item in topic.top" @click="router.push('/index/topic-detail/' + item.id)">
          <el-tag type="info" size="small"> {{ getTypeLabel(item.type) }}</el-tag>
          <div>{{ item.title }}</div>
          <div> {{ new Date(item.time).toLocaleTimeString() }}</div>
        </div>
      </light-card>

      <!--帖子分类-->
      <light-card style="display: flex;margin-top: 10px;grid-gap: 7px">
        <div :class="`select-topic-type ${topic.type === item.id ? 'active' : ''}`"
             v-for="item in store.forum.types"
             :key="item.id"
             @click="topic.type = item.id">
          <color-dot :color="item.color"/>
          <span style="">{{ item.label }}</span>
        </div>
      </light-card>

      <div style="display: flex;flex-direction: column;gap: 10px">
        <!--一般话题-->
        <transition name="el-fade-in" mode="out-in">
          <div v-if="topic.topicList?.length">
            <div v-infinite-scroll="getTopicList">
              <div style="display: flex; margin: 10px 0 0 0;flex-direction: column; gap: 10px">
                <LightCard class="topic-card" v-for="item in topic.topicList"
                           @click="router.push('/index/topic-detail/' + item.id)">
                  <div class="topic-header">
                    <el-avatar :size="30" :src="store.avatarUserUrl(item.avatar)"/>
                    <div style="margin-left: 7px;transform: translateY(1px)">
                      <div style="font-size: 13px;font-weight: bold">{{ item.username }}</div>
                      <div style="font-size: 12px;color: grey">
                        <el-icon>
                          <Clock/>
                        </el-icon>
                        <div style="margin-left: 2px;display: inline-block;transform: translateY(-2px)">
                          {{ new Date(item.time).toLocaleString() }}
                        </div>
                      </div>
                    </div>
                    <div style="display: flex;margin-top: 5px">
                      <TopicTag :type="item.type"/>
                      <el-tag size="small" effect="dark" type="warning" style="align-items: center;margin-left: 10px;" v-if="item.locked">
                        <el-icon>
                          <Lock/>
                        </el-icon>
                        已锁定
                      </el-tag>
                      <span style="font-weight: bold;font-size: 15px; margin-left: 5px">{{ item.title }}</span>
                    </div>
                  </div>
                  <div class="topic-content">{{ item.topicDescription }}</div>
                  <div style="display: grid;grid-template-columns: repeat(3, 1fr);grid-gap: 10px;">
                    <el-image class="topic-image" v-for="img in item.images" :src="img" fit="cover"/>
                  </div>
<!--                  <div style="margin: 10px 0 0 0 ">-->
<!--                    <interact-button :interact="item.interact" aria-readonly="true" style="pointer-events: none"-->
<!--                                     :commentable="false"></interact-button>-->
<!--                  </div>-->
                </LightCard>
              </div>
            </div>
          </div>
        </transition>
      </div>
    </div>
    <div style="width: 280px">
      <div style="position:sticky; top: 10px;">
        <div @click="collect = true" class="collect-list-button">

          <light-card style="width: calc(100%); padding-bottom:10px">
            <el-icon style="transform: translateY(3px)">
              <CollectionTag/>
            </el-icon>
            查看我的收藏
          </light-card>
        </div>
        <LightCard style="margin-top: 10px">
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
            <div>{{IP}}</div>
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
      <topic-editor :show="editor" :types="store.forum.types" @close="editor = false" @success="onTopicCreate"/>
      <TopicCollect :show="collect" @close="collect = false"/>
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
  padding: 14px;
  border-radius: 5px;
  transition: all .25s ease;

  &:hover {
    transform: translateY(-2px);
  }
}

.search-input {
  height: 48px;
  display: flex;
  align-items: center;
  gap: 10px;

  font-size: 15px;

  color: var(--el-text-color-secondary);

  cursor: pointer;

  .search-icon {
    font-size: 18px;
    opacity: .8;
  }

  .placeholder {
    flex: 1;
    opacity: .8;
  }
}

.search-toolbar {
  margin-top: 10px;

  display: flex;
  align-items: center;
  gap: 18px;

  color: var(--el-text-color-secondary);

  .el-icon {
    font-size: 18px;
    cursor: pointer;
    transition: all .2s;

    &:hover {
      color: var(--el-color-primary);
      transform: translateY(-1px);
    }
  }
}

.top-topic-card {
  display: flex;
  align-items: center;
  gap: 10px;

  div:nth-child(2) {
    flex: 1;
    font-weight: 600;
  }

  div:last-child {
    color: gray;
    font-size: 13px;
  }
}

.topic-card {
  padding: 14px;
  border-radius: 5px;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 30px rgba(0, 0, 0, .08);
  }

  .topic-content {
    font-size: 15px;
    color: gray;
    margin: 5px 0;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    //-webkit-line-clamp: 3;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.topic-header {

}

.topic-image {
  border-radius: 5px;
  max-height: 80px;
  overflow: hidden;
}

.select-topic-type {
  margin: 5px 0;
  background-color: #f5f5f5;
  padding: 2px 7px;
  font-size: 14px;
  border-radius: 3px;
  box-sizing: border-box;
  transition: background-color .3s;

  &.active {
    border: 1px #ead4c4 solid;
  }

  &:hover {
    background-color: #dadada;
    cursor: pointer;
  }
}

.dark {
  .select-topic-type {
    background-color: #282828;
  }

  &.active {
    border: solid 1px #64594b;
  }

  &:hover {
    background-color: #5e5e5e;
  }
}

.collect-list-button {
  display: flex;
  font-size: 14px;
  justify-content: space-between;
  transition: .2s;

  &:hover {
    cursor: pointer;
    opacity: 0.8;
  }
}
</style>