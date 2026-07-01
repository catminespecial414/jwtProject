<script setup>

import {reactive, ref, watchEffect} from "vue";
import {
  apiForumInvisible,
  apiForumLockTopic, apiForumProhibitedList, apiForumProhibitedListSave,
  apiForumTopicAllList,
  apiForumTopicDelete,
  apiForumTopTopic,
  apiForumType
} from "@/net/api/forum.js";
import {Hide, Lock, Message, Search, Top} from "@element-plus/icons-vue";
import {useStore} from "@/store/index.js";
import {ElMessageBox} from "element-plus";

const store = useStore()

const forumTable = reactive({
  page: 1,
  size: 10,
  total: 0,
  data: []
})

const prohibitedWords = ref('')

const type = ref([])

const keywords = ref('')

const searchText = ref('')

const findType = (t) => type.value.find(t1 => t1.id === t)

watchEffect(() => {
  reflushList()
})
apiForumProhibitedList(data => prohibitedWords.value = data.join(','))

const deleteForum = (row) => {
  ElMessageBox.confirm('这将要删除帖子:' + row.title, '删除帖子', {
    callback: value => {
      if (value === 'confirm') {
        apiForumTopicDelete(row.id, () => {
          ElMessage.success("删除成功")
          reflushList()
        })
      }
    }
  })
}

const setTop = (id, status) => {
  apiForumTopTopic({id: id, isTop: status}, () => {
    ElMessage.success("设置成功")
    reflushList()
  })
}

const setLock = (id, status) => {
  apiForumLockTopic({id: id, isLock: status}, () => {
    ElMessage.success("设置成功")
    reflushList()
  })
}

const setInvisible = (id, status) => {
  apiForumInvisible({id: id, isInvisible: status}, () => {
    ElMessage.success("设置成功")
    reflushList()
  })
}

function reflushList() {
  apiForumTopicAllList(forumTable.page, forumTable.size, keywords.value ,(data) => {
    forumTable.data = data.list;
    forumTable.total = data.total
  })
}

function saveProhibitedWords(){
  const list = prohibitedWords.value.split(',')
  apiForumProhibitedListSave(list, () => {
    ElMessage.success("保存成功")
  })
}

apiForumType(data => type.value =  data)
</script>

<template>
  <div class="forum-admin">
    <div class="title">
      <el-icon style="position: relative; top: 2px;">
        <Message/>
      </el-icon>
      <span>帖子管理列表</span>
    </div>
    <div style="display: flex;justify-content: space-between;align-items: center;">
      <div class="description">
        <span>帖子管理列表,在这里可以对帖子进行管理</span>
      </div>
      <div style="display: flex;padding-bottom: 10px">
        <el-input :prefix-icon="Search" v-model="searchText" placeholder="请输入标题关键词" style="width: 200px;" @keydown.enter="keywords = searchText" @clear="keywords = ''" clearable/>
      </div>
    </div>
    <el-divider style="margin: 0"/>
    <el-table :data="forumTable.data " style="margin-bottom: 10px;">
      <el-table-column prop="id" label="ID" width="100" show-overflow-tooltip/>
      <el-table-column prop="title" label="标题" width="170" show-overflow-tooltip>
        <template #default="row">
          <el-link :href="'/index/topic-detail/' + row.row.id">
            <div style="display: inline-block;align-items: center;color: #1772f6;margin-top: 3px">
              <el-icon v-if="row.row.locked"><Lock/></el-icon>
              <el-icon v-if="row.row.invisible"><Hide/></el-icon>
              <el-icon v-if="row.row.top"><Top/></el-icon>
            </div>
            {{row.row.title}}
          </el-link>
        </template>
      </el-table-column>
      <el-table-column prop="time" label="发帖时间" width="100" show-overflow-tooltip>
        <template #default="row">
          {{ new Date(row.row.time).toLocaleTimeString() }}
        </template>
      </el-table-column>
      <el-table-column label="用户名" width="100">
        <template #default="row">
          <div class="table-username">
            <el-avatar :src="store.avatarUserUrl(row.row.avatar)" size="small"/>
            {{ row.row.username }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="主题" width="100">
        <template #default="row">
          <div class="topic-type">
            <div class="type-dot" :style="{backgroundColor: findType(row.row.type)?.color ?? '#bababa'}"></div>
            <div>{{ findType(row.row.type).label ?? '未知' }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column width="250" align="center" fixed="right">
        <template #default="row">
          <div style="display: flex;">
            <el-button type="primary" size="small" @click="setTop(row.row.id, false)" v-if="row.row.top">取消</el-button>
            <el-button type="primary" size="small" plain @click="setTop(row.row.id, true)" v-else>置顶</el-button>
            <el-button type="info" size="small"  @click="setLock(row.row.id, false)" v-if="row.row.locked">取消</el-button>
            <el-button type="info" size="small" plain @click="setLock(row.row.id, true)" v-else>锁定</el-button>
            <el-button type="warning" size="small"  @click="setInvisible(row.row.id, false)" v-if="row.row.invisible">取消</el-button>
            <el-button type="warning" size="small" plain @click="setInvisible(row.row.id, true)" v-else>屏蔽</el-button>
            <el-button type="danger" size="small" plain @click="deleteForum(row.row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
          background
          layout="jumper, total, size, prev, pager, next"
          v-model:current-page="forumTable.page"
          :page-size="forumTable.size"
          :total="forumTable.total"
      />
    </div>
    <el-divider style="margin-top: 20px"/>
    <div class="prohibited-list">
      <div class="title">禁止词列表</div>
      <div class="description">禁止词</div>
      <el-input type="textarea" :rows="5" v-model="prohibitedWords"/>
      <div style="display: flex;justify-content: right;margin-top: 10px">
        <el-button type="primary" @click="saveProhibitedWords">保存</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="less">
.forum-admin {
  padding: 5px;

  .title {
    font-weight: bold;
  }

  .description {
    color: #bababa;
    font-size: 13px;
    margin-bottom: 10px;
  }

  .table-username {
    display: flex;
    align-items: center;
    gap: 10px;
    height: 30px;
    font-size: 13px;
    overflow: hidden;
  }

  .pagination {
    display: flex;
    justify-content: center;
  }
  .topic-type{
    gap: 10px;
    display: flex;
    align-items: center;
    .type-dot{
      width: 10px;
      height: 10px;
      border-radius: 50%;
    }
  }

  :deep(.el-drawer__body) {
    padding: 10px 15px;
  }

  :deep(.el-drawer__header) {
    margin-bottom: 10px;
  }

  .prohibited-list {
    margin-top: 10px;
  }
}
</style>