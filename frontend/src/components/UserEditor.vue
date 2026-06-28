<script setup>
import {EditPen, User, Phone, Message, Delete} from "@element-plus/icons-vue";
import {apiUserDataSave, apiUserDetailTotal, apiUserModifyPassword} from "@/net/api/user.js";
import {computed, reactive, ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";

const props = defineProps({
  userTable: Object,
})

// 用户编辑器相关数据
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
    privacy: {
      email: 0,
      phone: 0,
      wx: 0,
      qq: 0,
      sex: 0,
    },
  }
})

// 格式化注册时间
const formattedDate = computed(() => {
  if (!userEditor.data.registerDate) return '-'
  return new Date(userEditor.data.registerDate).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
})

// 验证表单
function validateForm() {
  if (!userEditor.data.username?.trim()) {
    ElMessage.warning("请输入用户名")
    return false
  }
  if (!userEditor.data.email?.trim()) {
    ElMessage.warning("请输入邮箱")
    return false
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(userEditor.data.email)) {
    ElMessage.warning("请输入有效的邮箱地址")
    return false
  }
  return true
}

// 保存用户详情
function saveUserDetail() {
  if (!validateForm()) return
  userEditor.loading = true
  console.log(userEditor.data)
  apiUserDataSave(userEditor.data, () => {
    ElMessage.success("保存成功")
    userEditor.display = false
    const user = props.userTable?.data?.find(u => u.id === userEditor.data.id)
    if (user) {
      Object.assign(user, userEditor.data)
    }
  }, (msg) => {
    ElMessage.error("保存失败: " + msg)
    userEditor.loading = false
  })
}

// 打开编辑器
function openUserEditor(user) {
  userEditor.loading = true
  apiUserDetailTotal(user.id, data => {
    // 先合并基本信息（id, username, email, role 等）
    const {details, privacy, ...baseInfo} = user
    Object.assign(userEditor.data, baseInfo)
    // 再合并详情和隐私（深拷贝，避免被覆盖）
    if (data.details) Object.assign(userEditor.data.details, data.details)
    if (data.privacy) Object.assign(userEditor.data.privacy, data.privacy)
    userEditor.loading = false
  }, () => {
    userEditor.loading = false
    ElMessage.error("加载用户信息失败")
  })
  userEditor.display = true
}

// 清空详情字段
function clearField(field) {
  userEditor.data.details[field] = ""
  ElMessage.info("已清空")
}

// 取消编辑
function cancelEdit() {
  userEditor.display = false
}

// 暴露方法给父组件
defineExpose({openUserEditor})
</script>

<template>
  <el-drawer
      v-model="userEditor.display"
      direction="rtl"
      size="480px"
      :close-on-press-escape="false"
      :show-close="false"
  >
    <template #header>
      <div class="editor-header">
        <el-icon size="18" color="#1772f6">
          <EditPen/>
        </el-icon>
        <span class="header-title">编辑用户信息</span>
      </div>
    </template>

    <div v-loading="userEditor.loading" element-loading-text="加载中..." class="editor-content">
      <!-- 基本信息 -->
      <div class="section">
        <div class="section-header">
          <el-icon size="14" color="#909399">
            <User/>
          </el-icon>
          <span>基本信息</span>
        </div>

        <el-form label-position="right" label-width="70px">
          <el-form-item label="用户名">
            <el-input
                v-model="userEditor.data.username"
                placeholder="请输入用户名"
                maxlength="20"
                show-word-limit
            />
          </el-form-item>

          <el-form-item label="邮箱">
            <el-input
                v-model="userEditor.data.email"
                placeholder="请输入邮箱"
                maxlength="50"
                show-word-limit
            />
          </el-form-item>

          <el-form-item label="状态">
            <div class="status-row">
              <div class="status-item">
                <span>禁言</span>
                <el-switch
                    v-model="userEditor.data.mute"
                    size="small"
                    active-color="#f56c6c"
                />
              </div>
              <el-divider direction="vertical" style="height: 20px"/>
              <div class="status-item">
                <span>封禁</span>
                <el-switch :disabled="userEditor.data.role==='admin'"
                    v-model="userEditor.data.banned"
                    size="small"
                    active-color="#f56c6c"
                />
              </div>
            </div>
          </el-form-item>

          <el-form-item label="注册时间">
            <span class="form-value">{{ formattedDate }}</span>
          </el-form-item>
        </el-form>
      </div>

      <!-- 详细资料 -->
      <div class="section">
        <div class="section-header">
          <el-icon size="14" color="#909399">
            <Phone/>
          </el-icon>
          <span>详细资料</span>
        </div>

        <el-form label-position="right" label-width="70px">
          <el-form-item label="性别">
            <el-radio-group v-model="userEditor.data.details.sex">
              <el-radio :label="0">男</el-radio>
              <el-radio :label="1">女</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="手机号">
            <div class="field-row">
              <span class="field-value">{{ userEditor.data.details.phone || '未填写' }}</span>
              <el-button
                  v-if="userEditor.data.details.phone"
                  type="warning"
                  plain
                  size="small"
                  @click="clearField('phone')"
              >
                <el-icon size="12">
                  <Delete/>
                </el-icon>
                清空
              </el-button>
            </div>
          </el-form-item>

          <el-form-item label="微信">
            <div class="field-row">
              <span class="field-value">{{ userEditor.data.details.wx || '未填写' }}</span>
              <el-button
                  v-if="userEditor.data.details.wx"
                  type="warning"
                  plain
                  size="small"
                  @click="clearField('wx')"
              >
                <el-icon size="12">
                  <Delete/>
                </el-icon>
                清空
              </el-button>
            </div>
          </el-form-item>

          <el-form-item label="QQ">
            <div class="field-row">
              <span class="field-value">{{ userEditor.data.details.qq || '未填写' }}</span>
              <el-button
                  v-if="userEditor.data.details.qq"
                  type="warning"
                  plain
                  size="small"
                  @click="clearField('qq')"
              >
                <el-icon size="12">
                  <Delete/>
                </el-icon>
                清空
              </el-button>
            </div>
          </el-form-item>

          <el-form-item label="简介">
            <div class="field-row">
              <el-input
                  type="textarea"
                  :rows="3"
                  v-model="userEditor.data.details.description"
                  placeholder="用户个人简介"
                  maxlength="200"
                  show-word-limit
                  :disabled="true"
              />
              <el-button
                  v-if="userEditor.data.details.description"
                  type="warning"
                  plain
                  size="small"
                  @click="clearField('description')"
              >
                <el-icon size="12">
                  <Delete/>
                </el-icon>
                清空
              </el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <!-- 隐私设置 -->
      <div class="section">
        <div class="section-header">
          <el-icon size="14" color="#909399">
            <Message/>
          </el-icon>
          <span>隐私设置</span>
        </div>

        <div class="privacy-list">
          <div class="privacy-item">
            <el-icon size="14" color="#909399">
              <Message/>
            </el-icon>
            <span>公开邮箱</span>
            <el-checkbox v-model="userEditor.data.privacy.email"/>
          </div>
          <div class="privacy-item">
            <el-icon size="14" color="#909399">
              <Phone/>
            </el-icon>
            <span>公开手机号</span>
            <el-checkbox v-model="userEditor.data.privacy.phone"/>
          </div>
          <div class="privacy-item">
            <el-icon size="14" color="#909399">
              <Message/>
            </el-icon>
            <span>公开微信</span>
            <el-checkbox v-model="userEditor.data.privacy.wx"/>
          </div>
          <div class="privacy-item">
            <el-icon size="14" color="#909399">
              <Message/>
            </el-icon>
            <span>公开QQ</span>
            <el-checkbox v-model="userEditor.data.privacy.qq"/>
          </div>
          <div class="privacy-item">
            <el-icon size="14" color="#909399">
              <User/>
            </el-icon>
            <span>公开性别</span>
            <el-checkbox v-model="userEditor.data.privacy.sex"/>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="editor-footer">
        <el-button @click="cancelEdit">取消</el-button>
        <el-button type="primary" @click="saveUserDetail" :loading="userEditor.loading">
          保存
        </el-button>
      </div>
    </template>
  </el-drawer>
</template>

<style scoped lang="less">
// 抽屉样式
:deep(.el-drawer) {
  border-radius: 12px 0 0 12px;
  box-shadow: var(--el-box-shadow-light);
}

:deep(.el-drawer__header) {
  margin: 0;
  padding: 20px 24px 16px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

:deep(.el-drawer__body) {
  padding: 0;
  max-height: calc(100vh - 140px);
  overflow-y: auto;
}

:deep(.el-drawer__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--el-border-color-lighter);
}

:deep(.el-form-item) {
  margin-bottom: 16px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--el-text-color-regular);
}

// 头部样式
.editor-header {
  display: flex;
  align-items: center;
  gap: 8px;

  .header-title {
    font-size: 18px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }
}

// 内容区域
.editor-content {
  padding: 20px 24px;
}

// 分区卡片
.section {
  margin-bottom: 20px;
  padding: 16px;
  background: var(--el-bg-color);
  border-radius: 8px;
  transition: background-color 0.2s ease;

  &:last-child {
    margin-bottom: 0;
  }

  &:hover {
    background: var(--el-fill-color-lighter);
  }
}

// 分区标题
.section-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--el-border-color);

  span {
    font-size: 14px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }
}

// 状态行
.status-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 8px;

  span {
    font-size: 14px;
    color: var(--el-text-color-regular);
  }
}

// 表单值
.form-value {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  padding-top: 0;
}

// 字段行
.field-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  width: 100%;
  gap: 10px;
}

.field-value {
  font-size: 14px;
  color: var(--el-text-color-regular);
  font-weight: 500;
  flex: 1;
  padding-top: 6px;
}

// 隐私列表
.privacy-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.privacy-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  background: var(--el-bg-color-overlay);
  border-radius: 6px;
  transition: all 0.2s ease;

  &:hover {
    background: var(--el-fill-color-light);
  }

  span {
    flex: 1;
    font-size: 14px;
    color: var(--el-text-color-regular);
    margin-left: 8px;
  }
}

// 底部按钮
.editor-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
