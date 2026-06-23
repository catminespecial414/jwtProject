<script setup>
import {Message, RefreshRight, User} from "@element-plus/icons-vue";
import {computed, onMounted, reactive, ref} from "vue";
import {useStore} from "@/store";
import {accessHeader, get, post} from "@/net/index.js";
import {ElMessage} from "element-plus";
import limao from "@/assets/limao.png";
import axios from "axios";

//验证相关

const validateUsername = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("input your username"))
  } else if (!/^[a-zA-Z\u4e00-\u9fa5]+$/.test(value)) {
    callback(new Error("special characters are not allowed!"))
  } else {
    callback(); // 验证通过
  }
}

const rule = {
  name: [
    {validator: validateUsername, trigger: ["blur", "change"]},
    {max: 15, min: 3, message: "the length must be in 3-15", trigger: ["blur", "change"]},
  ],
  email: [
    {type: "email", trigger: ["blur", 'change']},
  ],
  code: [
    {required: true, message: "input verify code", trigger: ["blur", "change"]},
    {min: 5, max: 5, message: "verify code must be 5 digits", trigger: ["blur", "change"], type: "string"},
    {pattern: /^[0-9]{5}$/, message: "verify code must be 5 digits", trigger: ["blur", "change"]}
  ]
}

const isEmailValid = computed(() => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailForm.email));

//右侧边栏相关

const desc = ref()
const formLoaded = ref(false)
const originalForm = ref({})
const changedList = computed(() => {

  // 数据还没初始化
  if (!formLoaded.value)
    return []

  const result = []
  const fieldMap = {
    name: '姓名',
    phone: '电话',
    wx: '微信',
    qq: 'QQ',
    sex: '性别',
    description: '简介',
    email: '邮件'
  }
  const current = {
    ...baseForm,
    email: emailForm.email
  }

  Object.keys(current).forEach(key => {
    if (current[key] !== originalForm.value[key]) {
      result.push({
        field: key,
        title: fieldMap[key],
        before:
            originalForm.value[key],
        after:
            current[key]
      })
    }
  })
  return result
})

const formatValue = (field, value) => {

  // 性别转换
  if (field === 'sex') {

    switch (value) {

      case 0:
        return 'male'

      case 1:
        return 'female'

      default:
        return 'empty'
    }

  }

  // 普通字段
  return value || 'empty'
}

//用户信息相关
const baseFormRef = ref()
const store = useStore()
const registerTime = computed(() => new Date(store.user.registerDate).toDateString())

const baseForm = reactive({
  name: '',
  phone: '',
  wx: '',
  qq: '',
  sex: 0,
  description: '',
})

const emailForm = reactive({
  email: '',
  code: '',
})

function saveDetails() {

  baseFormRef.value.validate(isValid => {
        if (isValid) {
          loading.baseForm = true
          post("api/user/save-details", baseForm, () => {
            ElMessage.success("User saved successfully.")
            store.user.username = baseForm.name
            desc.value = baseForm.description
            loading.baseForm = false
          }, () => {
            ElMessage.error("User saved failed.")
            loading.baseForm = false
          })
        }
      }
  )
}


get('api/user/get-details', (data) => {
  desc.value = data.description
  baseForm.name = store.user.username
  baseForm.phone = data.phone
  baseForm.description = data.description
  baseForm.wx = data.wx
  baseForm.qq = data.qq
  baseForm.sex = data.sex
  emailForm.email = store.user.email
  // 保存原始状态
  originalForm.value =
      JSON.parse(
          JSON.stringify(
              {
                ...baseForm,
                email: emailForm.email
              })
      )
  formLoaded.value = true
  loading.form = false
})

//修改设置(界面)相关
const loading = reactive({
  form: true,
  baseForm: false,
  emailForm: false
})

//用户邮箱相关
const emailFormRef = ref()
const coldTime = ref(0)

function askCode() {
  if (isEmailValid.value) {
    coldTime.value = 30
    const coldTimeInterval = setInterval(() => {
      coldTime.value -= 1; // 每秒递减
      if (coldTime.value === 0) {
        clearInterval(coldTimeInterval); // 倒计时结束，清除定时器
      }
    }, 1000);

    get(
        '/api/auth/ask-code?email=' + emailForm.email + '&type=modify',
        () => {
          ElMessage.success("验证码已发送,请查收!");
        },
        (msg) => {
          ElMessage.error("发送验证码失败，请稍后再试！" + msg);
          coldTime.value = 0; // 失败时重置倒计时
          clearInterval(coldTimeInterval);
        }
    );
  } else {
    ElMessage.info("请输入正确的邮件名")
  }
}

function modifyEmail() {
  emailFormRef.value.validate(isValid => {
    post("api/user/modify-email", emailForm, () => {
      ElMessage.success("修改成功")
      store.user.email = emailForm.email
      emailForm.code = ''
    }, () => {
    })
    ElMessage.error("内部错误")
  })
}

//用户头像修改相关
function beforeUploadAvatar(rawFile) {
  if (!(rawFile.type === 'image/jpeg' || rawFile.type === 'image/png' || rawFile.type === 'image/jpg')) {
    ElMessage.info("头像只能为jpeg/png/jpg格式")
    return false
  } else if (rawFile.size / (1024 * 1024 * 5) > 100) {
    ElMessage.info("头像过大")
    return false
  }
  return true
}

function uploadSuccess(response) {
  ElMessage.success("头像上传成功")
  store.user.avatar = response.data
}
</script>
<template>
  <div style="display: flex" v-loading="loading.form">
    <div class="left-part">
      <card :icon="User"
            title="User Info"
            introduce="fex or add your user info">
        <el-form label-position="top" style="margin: 0 10px 10px 10px" :model="baseForm" :rules="rule"
                 ref="baseFormRef">
          <el-form-item label="Name" prop="name">
            <el-input placeholder="change your name" v-model="baseForm.name" maxlength="10"></el-input>
          </el-form-item>
          <el-form-item label="Tel" prop="phone">
            <el-input placeholder="add or change your tel" v-model="baseForm.phone" maxlength="11"
                      minlength="11"></el-input>
          </el-form-item>
          <el-form-item label="Account">
            <el-form label-position="top" style="margin: 0 10px 10px 10px">
              <el-form-item prop="wx">
                wechat account
                <el-input placeholder="add or change your account address" v-model="baseForm.wx"
                          maxlength="20"></el-input>
              </el-form-item>
              <el-form-item prop="qq">
                QQ account
                <el-input placeholder="add or change your account address" v-model="baseForm.qq"
                          maxlength="13"></el-input>
              </el-form-item>
            </el-form>
          </el-form-item>
          <el-form-item label="Sex" prop="sex">
            <el-radio-group v-model="baseForm.sex">
              <el-radio :value="0">male</el-radio>
              <el-radio :value="1">female</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="Introduce" prop="description">
            <el-input type="textarea" :rows="6" v-model="baseForm.description"/>
          </el-form-item>
          <div>
            <el-button :icon="RefreshRight" type="success" style="width: 30%" plain class="button-row"
                       :loading="loading.baseForm" @click="saveDetails">save
            </el-button>
          </div>
        </el-form>
      </card>
      <card :icon="Message"
            title="EmailMessage">
        <el-form label-position="top" style="margin: 0 10px 10px 10px" :model="emailForm" :rules="rule"
                 ref="emailFormRef">
          <el-form-item label="Email" prop="email">
            <el-input placeholder="change your email" v-model="emailForm.email"></el-input>
          </el-form-item>
          <el-form-item prop="code">
            <el-row style="width: 100%" :gutter="10">
              <el-col :span="18">
                <el-input placeholder="verify code" v-model="emailForm.code"/>
              </el-col>
              <el-col :span="6">
                <el-button type="success" style="width: 100%" plain class="button-row" @click="askCode"
                           :disabled="coldTime > 0 || !isEmailValid">{{ coldTime > 0 ? coldTime : 'send' }}
                </el-button>
              </el-col>
            </el-row>
          </el-form-item>
          <div>
            <el-button :icon="RefreshRight" type="success" style="width: 30%" plain class="button-row"
                       @click="modifyEmail">save
            </el-button>
          </div>
        </el-form>
      </card>
    </div>
    <div class="right-part">
      <div style="position: sticky; top: 10px">
        <card>
          <div style="text-align: center; padding: 5px 15px 0 15px">
            <el-dropdown trigger="contextmenu">
              <el-avatar :size="70" :src="store.avatarUrl" @error="store.user.defaultAvatar"/>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-upload :action="axios.defaults.baseURL + '/api/image/avatar'"
                             :show-file-list="false"
                             :before-upload="beforeUploadAvatar"
                             :on-success="uploadSuccess"
                             :headers="accessHeader()">
                    <el-dropdown-item @click="">
                      修改头像
                    </el-dropdown-item>
                  </el-upload>
                  <el-dropdown-item @click="">
                    恢复上一个头像
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <div style="font-weight: bold"> {{ store.user.username || "阿卡林" }}</div>
          </div>
          <el-divider style="margin: 10px 0"/>
          <div style="font-size: 14px; color: gray;padding: 10px">
            {{ desc || "介绍一下自己~" }}
          </div>
        </card>
        <card>
          <div style="font-weight: bold">基本信息:</div>
          <el-divider style="margin: 10px 0"/>
          <div>注册时间: {{ registerTime }}</div>
        </card>
        <card v-if="changedList.length > 0">
          <div style="font-weight: bold">
            修改或添加的信息:
          </div>
          <el-divider style="margin: 10px 0"/>
          <card
              v-for="item in changedList"
              :key="item.field"
              style="margin-bottom:8px"
          >
            <div style="font-weight:bold">
              {{ item.title }}
            </div>
            <div
                style="
        font-size:13px;
        color:gray"
            >
              修改前：
              {{ formatValue(item.field, item.before) }}
            </div>
            <div style="font-size:13px;color:#67c23a">
              修改后：
              {{ formatValue(item.field, item.after) }}
            </div>
          </card>
        </card>
      </div>
    </div>
  </div>
</template>
<style scoped>
.left-part {
  flex: 1;
  margin: 5px 0 5px 5px;
  min-width: 400px;
}

.right-part {
  width: 500px;
  margin: 5px 5px 5px 0;
}

.button-row {
  width: 100%;
  white-space: nowrap; /* 不换行 */
  overflow: hidden; /* 超出隐藏 */
  text-overflow: ellipsis; /* 用省略号显示 */
}
</style>