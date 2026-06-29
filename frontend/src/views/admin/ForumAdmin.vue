<script setup>

import {reactive, ref, watchEffect} from "vue";
import {apiForumTopicAllList, apiForumType} from "@/net/api/forum.js";
import {Message} from "@element-plus/icons-vue";
import {useStore} from "@/store/index.js";

const store = useStore()

const forumTable = reactive({
  page: 1,
  size: 10,
  total: 0,
  data: []
})

const type = ref([])

const findType = (t) => type.value.find(t1 => t1.id === t)

watchEffect(
    apiForumTopicAllList(forumTable.page, forumTable.size, (data) => {
      forumTable.data = data.list;
      forumTable.total = data.total
    })
)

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
    <div class="description">
      <span>帖子管理列表,在这里可以对帖子进行管理</span>
    </div>
    <el-divider style="margin: 0"/>
    <el-table :data="forumTable.data " style="margin-bottom: 10px;">
      <el-table-column prop="id" label="ID" width="100" show-overflow-tooltip/>
      <el-table-column prop="title" label="标题" width="170" show-overflow-tooltip/>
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
      <el-table-column width="200" align="center" fixed="right">
        <template #default="row">
          <div style="display: flex;">
            <el-button type="info" size="small" plain @click="">屏蔽</el-button>
            <el-button type="warning" size="small" plain @click="">锁定</el-button>
            <el-button type="danger" size="small" plain @click="">删除</el-button>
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
}
</style>