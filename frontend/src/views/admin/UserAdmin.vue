<script setup>

import {Search, User} from "@element-plus/icons-vue";
import {apiUserList, apiUserModifyPassword} from "@/net/api/user.js";
import {reactive, ref, watchEffect} from "vue";
import {useStore} from "@/store/index.js";
import {ElMessage, ElMessageBox} from "element-plus";

const userTable = reactive({
  page: 1,
  size: 10,
  total: 0,
  data: []
})

const editorRef = ref()

const store = useStore()

const keywords = ref('')

const searchText = ref('')

watchEffect(() => {
  apiUserList(userTable.page, userTable.size, keywords.value, data => {
    userTable.data = data.list;
    userTable.total = data.total
  })
})

function userState(user) {
  if (user.mute && user.banned) {
    return "封禁 + 禁言"
  } else if (user.mute) {
    return "禁言"
  } else if (user.banned) {
    return "封禁"
  }
  return "正常"
}

//修改密码
function changePassword({id, name, password}) {
  ElMessageBox.prompt(`修改用户${name}的密码`, '密码弹窗', {
    confirmButtonText: 'OK',
    cancelButtonText: 'Cancel',
    inputPattern: /^.{6,20}$/,
    inputErrorMessage: 'Invalid Password',
  })
      .then(({value}) => {
        apiUserModifyPassword({id, password: value}, () => {
          ElMessage({
            type: 'success',
            message: `new password is:${value}`,
          })
        })
      })
      .catch(() => {
        ElMessage({
          type: 'info',
          message: 'Input canceled',
        })
      })
}
</script>

<template>
  <div class="user-admin">
    <div class="title">
      <el-icon>
        <User/>
      </el-icon>
      <span>用户管理列表</span>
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
    <el-table :data="userTable.data " style="margin-bottom: 10px;">
      <el-table-column prop="id" label="ID" width="40"/>
      <el-table-column label="用户名" width="100">
        <template #default="row">
          <div class="table-username">
            <el-avatar :src="store.avatarUserUrl(row.row.avatar)" size="small"/>
            {{ row.row.username }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="角色" width="100" align="center">
        <template #default="row">
          <div class="table-role-tag">
            <el-tag type="danger" v-if="row.row.role === 'admin'">{{ row.row.role }}</el-tag>
            <el-tag type="primary" v-else>{{ row.row.role }}</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="email" label="注册时间">
        <template #default="row">
          {{ row.row.registerDate }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="row">
          <div>
            <el-tag type="danger" v-if="userState(row.row) === '封禁 + 禁言'">封禁 + 禁言</el-tag>
            <el-tag type="danger" v-else-if="userState(row.row) === '封禁'">封禁</el-tag>
            <el-tag type="warning" v-else-if="userState(row.row) === '禁言'">禁言</el-tag>
            <el-tag type="success" v-else>正常</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="编辑" width="200" align="center">
        <template #default="row">
          <el-button type="warning" size="small" plain @click="changePassword({id: row.row.id, name: row.row.username})" :disabled="row.row.role==='admin'">
            修改密码
          </el-button>
          <el-button type="primary" size="small" plain @click="editorRef.openUserEditor(row.row)">
            编辑
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
          background
          layout="jumper, total, size, prev, pager, next"
          v-model:current-page="userTable.page"
          :page-size="userTable.size"
          :total="userTable.total"
      />
    </div>
    <user-editor :userTable="userTable" ref="editorRef"/>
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

  .pagination {
    display: flex;
    justify-content: center;
  }

  :deep(.el-drawer__body){
    padding: 10px 15px;
  }

  :deep(.el-drawer__header){
    margin-bottom: 10px;
  }
}
</style>