<script setup>

import {User} from "@element-plus/icons-vue";
import {get, post} from "@/net/index.js";
import {apiUserList} from "@/net/api/user.js";
import {reactive, watchEffect} from "vue";
import {useStore} from "@/store/index.js";

const userTable = reactive({
  page: 1,
  size: 10,
  total: 0,
  data: []
})

const store = useStore()

watchEffect(() => {
  apiUserList(userTable.page, userTable.size, data => {
    userTable.data = data.list;
    userTable.total = data.total
  })
})

</script>

<template>
  <div class="user-admin">
    <div class="title">
      <el-icon>
        <User/>
      </el-icon>
      <span>用户管理列表</span>
    </div>
    <div class="description">
      <span>用户管理列表,在这里可以对用户进行管理</span>
    </div>
    <el-divider style="margin: 0"/>
    <el-table :data="userTable.data " style="margin-bottom: 10px;">
      <el-table-column prop="id" label="ID" width="40"/>
      <el-table-column label="用户名" width="180">
        <template #default="row">
          <div class="table-username">
          <el-avatar :src="store.avatarUserUrl(row.row.avatar)" size="small"/>
          {{ row.row.username }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="角色" width="100">
        <template #default="row">
          <div class="table-role-tag">
            <el-tag type="danger" v-if="row.row.role === 'admin'">{{ row.row.role }}</el-tag>
            <el-tag type="primary" v-else>{{ row.row.role }}</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="email" label="注册时间" >
        <template #default="row">
          {{ row.row.registerDate }}
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
          background
          layout="total, size, prev, pager, next, jumper"
          v-model:current-page="userTable.page"
          :page-size="userTable.size"
          :total="userTable.total"
      />
    </div>
  </div>
</template>

<style scoped lang="less">
.user-admin {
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

  .table-role-tag {
  }

  .pagination {
    display: flex;
    justify-content: center;
  }
}

</style>