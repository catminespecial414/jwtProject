<script setup>
import {apiForumType, apiForumUserTopicDelete, apiForumUserTopicList} from "@/net/api/forum.js";
import {ref} from "vue";
import Card from "@/components/Card.vue";
import {Hide, Lock, Top, Unlock, View} from "@element-plus/icons-vue";
import {useStore} from "@/store/index.js";
import {ElMessageBox} from "element-plus";

const list = ref([])

const store = useStore()

reflushList()

apiForumType(data => {
  store.forum.types = data
})

function deleteTopic(id) {
  ElMessageBox.confirm('确定要删除此帖子吗？', '提示', {
    callback: value => {
      if (value === 'confirm') {
        apiForumUserTopicDelete(id, () => {
          ElMessage.success("删除成功")
          reflushList()
        })
      }}
  })
}

function reflushList() {
  apiForumUserTopicList(data => {
    list.value = data
  })
}

</script>

<template>
  <div style="margin: auto;max-width: 700px">
    <div class="topic-list">
      <Card v-for="item in list" :key="item.id">
        <div class="topic-title">
          <div style="display: flex;gap: 10px;align-items: center;">
            <el-tooltip
                content="已首项"
                placement="top-start"
                effect="dark"
                v-if="item.top"
            >
              <el-icon>
                <Top/>
              </el-icon>
            </el-tooltip>
            <el-tooltip
                :content="item.lock? '已锁定' : '未锁定'"
                placement="top-start"
                effect="dark"
            >
              <el-icon>
                <component :is="item.lock ? Lock : Unlock"/>
              </el-icon>
            </el-tooltip>
            <el-tooltip
                content="已隐藏"
                placement="top-start"
                effect="dark"
                v-if="item.invisible"
            >
              <el-icon>
                <Hide/>
              </el-icon>
            </el-tooltip>
            <topic-tag :type="item.type"/>
            <el-link :href="`topic-detail/${item.id}`" style="font-size: 20px">{{ item.title }}</el-link>
          </div>

        </div>
        <div class="content">
          {{ item.time }}
          <el-button type="danger" size="small" plain @click="deleteTopic(item.id)">删除帖子</el-button>
        </div>

      </Card>
    </div>
  </div>
</template>

<style scoped lang="less">
.topic-list {
  margin: 20px 0;
  display: flex;
  flex-direction: column;
  gap: 10px;

  .topic-title {
    display: flex;
    flex-wrap: wrap;

  }

  .content {
    font-size: 14px;
    color: grey;
    margin-top: 10px;
    align-items: center;
    display: flex;
    justify-content: space-between;
  }
}
</style>