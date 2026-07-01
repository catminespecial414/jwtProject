<script setup>
import {reactive, ref, watchEffect} from "vue";
import {Message} from "@element-plus/icons-vue";
import {apiEmailRecordList, apiEmailResend} from "@/net/api/email.js";
import {ElMessageBox} from "element-plus";

const emailTable = reactive({
  page: 1,
  size: 10,
  total: 0,
  data: []
})

watchEffect( () =>
    apiEmailRecordList(emailTable.page, emailTable.size, (data) => {
      emailTable.data = data.list;
      emailTable.total = data.total;
    })
)

function emailState(email) {
  switch (email.status) {
    case 0:
      return "待发送"
    case 1:
      return "通过"
    case 2:
      return "拒绝"
  }
}

const resendEmail = (row) => {
  const {id, email} = row
  ElMessageBox.confirm('这将要重新发送邮件到:' + email, '重新发送邮件', {
    callback: value => {
      if (value === 'confirm') {
        apiEmailResend(id, () => {
          ElMessage.success("发送成功")
          row.status = 0
        }, () => {
          ElMessage.error("发送失败")
          row.status = 2
        })
      }
    }
  })
}

</script>

<template>
  <div class="email-admin">
    <div class="title">
      <el-icon style="position: relative; top: 2px;">
        <Message/>
      </el-icon>
      <span>邮件管理列表</span>
    </div>
    <div class="description">
      <span>邮件管理列表,在这里可以对邮件进行管理</span>
    </div>
    <el-divider style="margin: 0"/>
    <el-table :data="emailTable.data " style="margin-bottom: 10px;">
      <el-table-column prop="id" label="ID" width="40"/>
      <el-table-column prop="email" label="邮件" width="100" show-overflow-tooltip/>
      <el-table-column prop="time" label="发送时间" show-overflow-tooltip>
        <template #default="row">
          {{ new Date(row.row.time).toLocaleTimeString() }}
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" width="80" show-overflow-tooltip/>
      <el-table-column prop="content" label="内容" width="200" show-overflow-tooltip/>
      <el-table-column label="状态" width="100">
        <template #default="row">
          <div>
            <el-tag type="info" v-if="emailState(row.row) === '待发送'">待发送</el-tag>
            <el-tag type="success" v-else-if="emailState(row.row) === '通过'">已发送</el-tag>
            <el-tag type="danger" v-else-if="emailState(row.row) === '拒绝'">发送失败</el-tag>
            <el-tag type="danger" v-else>未知状态</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="重新发送" width="100" align="center" fixed="right">
        <template #default="row">
          <el-button type="primary" size="small" plain :disabled="row.row.status !== 2" @click="resendEmail(row.row)">
            重新发送
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
          background
          layout="jumper, total, size, prev, pager, next"
          v-model:current-page="emailTable.page"
          :page-size="emailTable.size"
          :total="emailTable.total"
      />
    </div>
  </div>
</template>

<style scoped lang="less">
.email-admin {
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

  :deep(.el-drawer__body) {
    padding: 10px 15px;
  }

  :deep(.el-drawer__header) {
    margin-bottom: 10px;
  }
}
</style>