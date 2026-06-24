<script setup>

import {EditPen, User} from "@element-plus/icons-vue";
import {get, post} from "@/net/index.js";
import {apiUserDataSave, apiUserDetailsSave, apiUserDetailTotal, apiUserList} from "@/net/api/user.js";
import {reactive, watchEffect} from "vue";
import {useStore} from "@/store/index.js";

const userTable = reactive({
  page: 1,
  size: 10,
  total: 0,
  data: []
})

const userEditor = reactive({
  display: false,
  loading: false,
  data: {
    id: 0,
    username: "",
    email: "",
    role: "",
    registerDate: "",
    avatar: "",
    mute: false,
    banned: false,
    details: {
      id: 0,
      phone: "",
      wx: "",
      qq: "",
      description: "",
      sex: 0
    },
    privacy: {},
  }
})

const store = useStore()

watchEffect(() => {
  apiUserList(userTable.page, userTable.size, data => {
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


function openUserEditor(user) {
  apiUserDetailTotal(user.id, data => {
    Object.assign(userEditor.data, data)
    Object.assign(userEditor.data, user)
  })
  userEditor.display = true
  userEditor.loading = false
}

function saveUserDetail() {
  apiUserDataSave(userEditor.data, () => {
    ElMessage.success("保存成功")
    userEditor.display = false
    const user = userTable.data.find(u => u.id === userEditor.data.id)
    Object.assign(user, userEditor.data)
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
    <div class="description">
      <span>用户管理列表,在这里可以对用户进行管理</span>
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
      <el-table-column label="编辑" width="100" align="center">
        <template #default="row">
          <el-button type="primary" size="small" plain @click="openUserEditor(row.row)" :disabled="row.row.role==='admin'">编辑
          </el-button>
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
    <el-drawer v-model="userEditor.display">
      <template #header>
        <div style="display: flex;align-items: center;color: #1772f6;opacity: 0.7">
          <el-icon size="15">
            <EditPen/>
          </el-icon>
          <div style="font-size: 15px;margin-left: 10px;">编辑用户信息</div>
        </div>
      </template>
      <el-divider style="margin-top: 0"><div style="color: grey;font-size: 10px;">用户信息</div></el-divider>
      <el-form>
        <el-form-item label="用户名">
          <el-input placeholder="填写用户名" v-model="userEditor.data.username" />
        </el-form-item>
        <el-form-item label="邮件">
          <el-input placeholder="填写新邮件" v-model="userEditor.data.email" />
        </el-form-item>
        <div style="font-size: 13px;display: flex;gap: 5px">
          <div>
            <span style="margin-right: 5px;">禁言</span>
            <el-switch v-model="userEditor.data.mute" size="small"/>
          </div>
          <el-divider direction="vertical" style="text-align: center;height: 20px"/>
          <div>
            <span style="margin-right: 5px">封禁</span>
            <el-switch v-model="userEditor.data.banned" size="small"/>
          </div>
        </div>
        <el-form-item label="注册时间" style="color: grey;margin-top: 5px" size="small" >
          {{userEditor.data.registerDate}}
        </el-form-item>
      </el-form>
      <el-divider style="margin-top: 0"><div style="color: grey;font-size: 10px;">用户详情</div></el-divider>
      <el-divider style="margin-top: 0"><div style="color: grey;font-size: 10px;">用户隐私</div></el-divider>
      <template #footer>
        <div style="text-align: center;justify-content: space-between;">
          <el-button type="primary" @click="userEditor.loading = true;saveUserDetail()" plain>保存</el-button>
          <el-button @click="userEditor.display = false" plain type="default">取消</el-button>
        </div>
      </template>
    </el-drawer>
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
    //display: flex;
    //justify-content: left;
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