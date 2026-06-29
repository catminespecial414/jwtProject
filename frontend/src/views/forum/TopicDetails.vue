<script setup>
import {useRoute} from "vue-router";
import {useStore} from "@/store/index.js";
import {Aim, ChatDotRound, Collection, Female, Lock, Male, Plus, Refresh} from "@element-plus/icons-vue";
import {computed, onMounted, onUnmounted, reactive, ref} from "vue";
import {QuillDeltaToHtmlConverter} from 'quill-delta-to-html'
import {
  apiForumTopic,
  apiForumComments,
  apiForumDeleteComment,
  apiForumInteract,
  apiForumUpdateTopic
} from "@/net/api/forum.js";

const store = useStore();

const route = useRoute();
const tid = route.params.tid;

const topic = reactive({
  data: null,
  comments: null,
  page: 1
})

const comment = reactive({
  show: false,
  text: '',
  quote: null
})

const interactList = reactive({
  like: {
    name: 'like',
    active: false,
    count: 0
  },
  collect: {
    name: 'collect',
    active: false,
    count: 0
  },
  favourite: {
    name: 'favourite',
    active: false,
    count: 0
  },
  commentCount: 0
})

function interact(type, message) {
  const item = interactList[type]
  const state = !item.active
  apiForumInteract(
      tid,
      state,
      () => {
        item.active = !item.active
        if (state) {
          ElMessage.success(`已${message}`)
        } else {
          ElMessage.success(`已取消${message}`)
        }
      },
      () => {
        ElMessage.warning('操作失败')
      }
  )
}


const init = () => apiForumTopic(tid, (data) => {
  store.articles = data
  topic.data = data
  loadComment(0)
  interactList['like'].active = data.interact.like
  interactList['collect'].active = data.interact.collect
})

init()

const content = computed(() => {
  const ops = JSON.parse(topic.data.content).ops
  const converter = new QuillDeltaToHtmlConverter(ops, {inlineStyles: true})
  return converter.convert()
})

//滚动监听
const isSticky = ref(false)

const handleScroll = () => {
  isSticky.value = window.scrollY > 10
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})

//编辑
const edit = ref(false)

function updateTopic(editors) {
  apiForumUpdateTopic({
    id: topic.data.id,
    type: editors.type.id,
    title: editors.title,
    content: editors.text,
  }, () => {
    ElMessage.success("修改成功")
    edit.value = false
    init()
  }, (msg) => {
    ElMessage.error("修改失败: " + msg)
  })
}

//评论
const showComment = ref(false)

function loadComment(page) {
  topic.comments = null
  // page 是从1开始的页码，后端需要的是从0开始的索引
  const pageIndex = (page || 1) - 1
  topic.page = page || 1
  apiForumComments(tid, pageIndex, (data) => {
    topic.comments = data || []
  })
}

function handleReply(quote) {
  showComment.value = true;


}

function onCommentAdd() {
  comment.show = false
  // 重新加载第一页评论
  loadComment(0)
}

function deleteComment(id){
  apiForumDeleteComment(id, data => {
    if(data){
      ElMessage.success("删除成功")
      loadComment(topic.page)
    }
  })
}
</script>
<template>
  <div style="display: flex;margin: 10px auto; gap: 10px;max-width: 1000px;padding: 0 10px" v-if="topic.data">
    <div class="content-left">
      <light-card class="topic-header" :class="{ sticky: isSticky }">
        <div style="display: flex">
          <div style="align-items: center;margin-top: 10px">
            <el-tag size="small" effect="dark" type="warning" style="align-items: center;margin-right: 10px;" v-if="topic.data.locked">
              <el-icon>
                <Lock/>
              </el-icon>
              已锁定
            </el-tag>
          </div>
          <h1 class="title">{{ store.articles.title }}</h1></div>
        <div style="display: flex; align-items: center;">
          <div class="tags" style="margin-top: 10px; display: flex; align-items: center;width: 70px">
            <el-icon>
              <Collection/>
            </el-icon>
            <span style="margin-left: 4px;">收录于 ></span>
          </div>
          <topic-tag
              :type="topic.data.type"
              style="margin-left: 8px;margin-top: 10px"
          />
        </div>
        <div class="likes">
          {{ interactList.favourite.count }}人赞同了该文章
        </div>
        <span style="color: grey;font-size: 10px;margin-top: 0">
          发布于: {{ new Date(topic.data.time).toLocaleTimeString() }}
        </span>
      </light-card>

      <light-card class="topic-content">
        <div v-html="content"></div>
      </light-card>

      <light-card class="component">
        <InteractButton
            :interact="interactList"
            @interact="interact"
            :editable="topic.data.user.id"
            @edit="edit = true"
            :commentable="true"
            :tid="tid"
            :quote="comment.quote"
            v-model:showComment="showComment"
            @comment="onCommentAdd"
            @close="comment.show = false"
            :disabled="topic.data.locked"
        />
      </light-card>

      <!--      //TODO:-->
      <light-card class="rewards"></light-card>
      <!--      //TODO:-->
      <transition name="el-fade-in-linear" , mode="in-out">
        <light-card style="padding: 0 10px">
          <!--标题-->
          <div style="margin:10px 0;padding: 0 0 0 10px">
            <h3 style="color: #5e5e5e;font-size: 20px">评论</h3>
          </div>
          <div
              style="box-sizing: border-box;margin: 0;min-width: 0;padding-left: 10px;padding-right: 10px;"
              v-if="topic.comments">
            <div v-for="(item, index) in topic.comments"
                 :key="item.tid"
                 style="overflow: inherit">
              <div style="box-sizing: border-box;display: flex;margin:0;padding: 10px 0">
                <!-- 左侧头像 -->
                <div style="flex: 0 0 auto;box-sizing: border-box;">
                  <el-avatar :src="store.avatarUserUrl(item.user.avatar)" :size="45"
                             style="display: block;position: relative"/>
                </div>
                <!-- 右侧内容 -->
                <div style="width:calc(100% - 75px);margin-left: 10px;flex: 0 0 auto">
                  <div
                      style="box-sizing: border-box;margin: 0px;min-width: 0px;-webkit-box-pack: justify;justify-content: space-between;color: rgb(145, 150, 161);display: flex;">
                    <span style="position: relative;font-size: 15px">
                      {{ item.user.username }}
                    </span>
                    <div></div>
                  </div>
                  <div style="box-sizing: border-box; margin: 4px 0px 0px; min-width: 0px; overflow: hidden; overflow-wrap: break-word; font-size: 15px; line-height: 21px;">
                    <div style="font-size: 13px;color: grey;background-color: rgba(94, 94, 94, 0.2);padding: 4px;margin: 5px 0;border-radius: 3px;min-height: 0;" v-show="item.quote">
                      {{ item.quote ? '回复给: ' + item.quote + ': ' : '' }}
                    </div>{{ item.content }}
                  </div>
                  <div
                      style="box-sizing: border-box;margin: 4px 0px 0px;min-width: 0px;-webkit-box-align: center;align-items: center;display: flex;">
                    <div
                        style="box-sizing: border-box;margin: 0px;min-width: 0px;-webkit-box-align: center;align-items: center;flex: 1 1 auto;font-size: 14px;color: rgb(145, 150, 161);display: flex;">
                      {{ new Date(item.date).toLocaleString() }}
                    </div>
                    <div>
                      <el-button
                          type="text"
                          @click="handleReply(comment.quote = item);"
                          style="color: grey;font-size: 12px;"
                      >
                        回复
                      </el-button>
                      <el-button
                          type="text"
                          @click="handleReply(item.tid);"
                          style="color: grey;font-size: 12px;">
                        点赞
                      </el-button>
                      <el-button
                          type="text"
                          @click="deleteComment(item.id);"
                          v-if="item.user.id === store.user.id"
                          style="color: grey;font-size: 12px;">
                        删除
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
              <el-divider style="margin: 3px 0"/>
            </div>
          </div>
          <div v-else class="no-comments">
            <el-empty description="暂无评论"/>
          </div>
          <el-pagination
              background
              layout="prev, pager, next"
              v-model:current-page="topic.page"
              @current-change="loadComment"
              :total="topic.data.comments"
              :page-size="10"
              hide-on-single-page
              style="margin-top: 10px; display: flex; justify-content: center;margin-bottom: 10px"/>
        </light-card>
      </transition>


    </div>
    <div class="content-right">
      <div style="position: sticky;top: 10px">
        <light-card class="author-card">
          <div style="padding: 5px;font-size: 20px;font-weight: bold">About author</div>
          <el-divider style="margin-bottom: 10px;margin-top: 5px;"/>
          <div class="authorCard-user">
            <el-popover
                :title="`Author: ${topic.data.user.username}`"
                width="200"
            >
              <template #default>
                <div v-if="topic.data.user.description">
                  简介：{{ topic.data.user.description }}
                </div>

                <div v-if="topic.data.user.email">
                  邮箱：{{ topic.data.user.email }}
                </div>

                <div v-if="topic.data.user.phone">
                  电话：{{ topic.data.user.phone }}
                </div>

                <div v-if="topic.data.user.qq">
                  QQ：{{ topic.data.user.qq }}
                </div>

                <div v-if="topic.data.user.wx">
                  微信：{{ topic.data.user.wx }}
                </div>

                <div v-if="topic.data.user.sex !== null">
                  性别：{{ topic.data.user.sex === 1 ? '男' : '女' }}
                </div>
              </template>
              <template #reference>
                <el-avatar style="margin-right: 10px;margin-top: 5px" :src="store.avatarUserUrl(topic.data.user.avatar)"/>
              </template>
            </el-popover>
            <div style="flex: 1;overflow: hidden">
              <div style="font-size: 15px;font-weight: bold;line-height: normal">
                {{ topic.data.user.username }}
                <span style="color: hotpink" v-if="topic.data.user.sex === 1">
                <el-icon><Female/></el-icon>
              </span>
                <span style="color: dodgerblue" v-if="topic.data.user.sex === 0">
                <el-icon><Male/></el-icon>
              </span>
              </div>
              <div style="font-size: 14px;line-height: 20px;color: grey;text-overflow: ellipsis">
                {{ topic.data.user.description }}
              </div>
            </div>
          </div>
          <el-divider style="margin: 10px 0"/>
          <div class="authorCard-counts">
            <div class="NumberBoard">
              <el-link class="NumberBoard-item">
                <div style="line-height: 1.6;text-align: center;">
                  <div style="font-size: 14px;">replay</div>
                  <strong style="font-size: 18px;">1</strong>
                </div>
              </el-link>
              <el-link class="NumberBoard-item">
                <div style="line-height: 1.6;text-align: center;">
                  <div style="font-size: 14px;">replay</div>
                  <strong style="font-size: 18px;">1</strong>
                </div>
              </el-link>
              <el-link class="NumberBoard-item">
                <div style="line-height: 1.6;text-align: center;">
                  <div style="font-size: 14px;">replay</div>
                  <strong style="font-size: 18px;">1</strong>
                </div>
              </el-link>
            </div>
            <div style="display: flex;justify-content: space-between;padding: 0 10px;margin: 10px 0">
              <el-button style="width: 120px;display: flex" color="#1772f6">
                <el-icon style="margin-right: 10px">
                  <Plus/>
                </el-icon>
                关注
              </el-button>
              <el-button style="width: 120px" plain>
                <el-icon style="margin-right: 10px">
                  <ChatDotRound/>
                </el-icon>
                发私信
              </el-button>
            </div>
          </div>
        </light-card>
        <light-card class="hot-search-card">
          <div class="HotSearchCard-header">
            <div>
              <el-icon style="margin-right: 5px">
                <Aim/>
              </el-icon>
              最新热点
            </div>
            <div style="cursor:pointer;">
              <el-icon style="margin-right: 5px">
                <Refresh/>
              </el-icon>
              换一换
            </div>
          </div>
          <div class="HotSearchCard-list">
            <div class="HotSearchCard-listItem" v-for="i in 10">
              <div>
                <color-dot color="#1772f6"/>
                热点新闻100
              </div>
              <el-tag type="danger" style="height: 20px;width: 5px">热</el-tag>
            </div>
          </div>
        </light-card>
      </div>
    </div>
    <!--其他组件-->
    <div>
      <topic-editor :show="edit" @close="edit=false" v-if="topic.data"
                    :types="store.forum.types"

                    :submit="updateTopic"
                    :default-content="{
        defaultTitle: topic.data.title,
        defaultText: topic.data.content,
        defaultType: topic.data.type,
        defaultButton: '立即修改'}"/>
      <div class="add-comment" @click="showComment=!showComment">
        <el-icon>
          <Plus/>
        </el-icon>
      </div>
    </div>
<!--    <div>-->
<!--      <el-drawer>-->
<!--        <comments-bar :quote="" :tid="tid"/>-->
<!--      </el-drawer>-->
<!--    </div>-->
  </div>

</template>
<style scoped lang="less">
.content-left {
  max-width: 600px;
  flex: 1;
  gap: 10px;
  flex-direction: column;
  display: flex;

  .topic-header {

    position: sticky;
    top: 0;
    z-index: 1000;

    .extra {
      opacity: 1;
      max-height: 100px;
      transition: all .3s;
    }

    &.sticky {
      .extra {
        opacity: 0;
        max-height: 0;
        overflow: hidden;
        margin: 0;
      }
    }

    .title {
      word-wrap: break-word;
      font-size: 24px;
      font-weight: 600;
      line-height: 1.22;
      margin-bottom: 0;
      margin-top: 8px;
    }

    .tags {
      background-color: #1772f6AA;
      flex-wrap: wrap;
      padding: 3px 0 3px 10px;
      border-radius: 25px;
      width: 90px;
      border: 1px solid #ddd;
      font-size: 10px;
      font-weight: bold;
    }

    .likes {
      box-sizing: border-box;
      margin: 10px 0 0 0;
      min-width: 0;
      font-size: 12px;
      font-weight: normal;
      color: rgb(132, 145, 165);
      display: -webkit-box;
      text-overflow: ellipsis;
      overflow: hidden;
      -webkit-box-orient: vertical;
    }
  }

  .topic-content {
    overflow: visible;
    padding: 10px 20px;
    font-size: 15px;
    line-height: 22px;
    opacity: 0.8;

    :deep(img) {
      max-width: calc(100% - 80px);
    }
  }

  .component {
    padding: 6px;
  }
}

.content-right {
  width: 280px;

  .author-card {

    .authorCard-user {
      display: flex;
      padding: 0 10px;
      position: relative;
    }

    .authorCard-counts {
      font-size: 14px;
      text-align: center;

      .NumberBoard {
        display: -webkit-box;
        display: -ms-flexbox;
        display: flex;
      }

      .NumberBoard-item {
        -webkit-box-flex: 1;
        -ms-flex: 1 1;
        flex: 1 1;
      }

    }
  }

  .hot-search-card {
    margin-top: 10px;

    .HotSearchCard-header {
      font-size: 10px;
      color: grey;
      padding: 8px 8px 0;
      justify-content: space-between;
      display: flex;
      align-items: center;
    }

    .HotSearchCard-list {
      padding: 5px 7px;
    }

    .HotSearchCard-listItem {
      justify-content: space-between;
      -webkit-box-align: center;
      -ms-flex-align: center;
      align-items: center;
      cursor: pointer;
      display: -webkit-box;
      display: -ms-flexbox;
      display: flex;
      margin: 7px 0;
      overflow: hidden;
      -webkit-transition: opacity .2s ease;
      transition: opacity .2s ease;
    }
  }
}

.add-comment {
  position: fixed;
  bottom: 20px;
  right: 20px;
  height: 40px;
  width: 40px;
  border-radius: 50%;
  text-align: center;
  line-height: 45px;
  background: var(--el-bg-color);
  box-shadow: var(--el-box-shadow-lighter);

  &:hover {
    background: var(--el-bg-hover);
    cursor: pointer;
  }
}
</style>