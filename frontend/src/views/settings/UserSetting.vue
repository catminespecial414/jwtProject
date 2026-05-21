<script setup>
import {Message, RefreshRight, User} from "@element-plus/icons-vue";
import {computed, reactive, ref} from "vue";
import {useStore} from "@/store";
import limaopic from "@/assets/limao.png"
import {get, post} from "@/net/index.js";
import {ElMessage} from "element-plus";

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
    {required: true, validator: validateUsername, trigger: ["blur", "change"]},
    {max: 15, min: 3, message: "the length must be in 3-15", trigger: ["blur", "change"]},
  ],
  email: [
    {required: true, type: "email", trigger: ["blur", 'change']},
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

//用户信息相关
const baseFormRef = ref()
const emailFormRef = ref()
const isChanged = ref(false);
const store = useStore()
const registerTime = computed(() => new Date(store.user.registerDate).toDateString())

const baseForm = reactive({
  name: '',
  tel: '',
  wx: '',
  qq: '',
  sex: 0,
  description: '',
})

const emailForm = reactive({
  email: '',
  verificationCode: '',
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
  console.log(data)
  baseForm.name = store.user.username
  baseForm.email = store.user.email
  baseForm.tel = data.tel
  baseForm.desc = data.desc
  baseForm.wx = data.wx
  baseForm.qq = data.qq
  baseForm.sex = data.sex
  loading.form = false
})

//修改设置(界面)相关
const loading = reactive({
  form: true,
  baseForm: false,
  emailForm: false
})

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
          <el-form-item label="Tel" prop="tel">
            <el-input placeholder="add or change your tel" v-model="baseForm.tel" maxlength="11"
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
              <el-radio value="0">male</el-radio>
              <el-radio value="1">female</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="Introduce" prop="description">
            <el-input type="textarea" :rows="6" v-model="baseForm.description"/>
          </el-form-item>
          <div>
            <el-button :icon="RefreshRight" type="success" style="width: 30%" plain class="button-row" :loading="loading.baseForm" @click="saveDetails">save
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
          <el-form-item prop="verificationCode">
            <el-row style="width: 100%" :gutter="10">
              <el-col :span="18">
                <el-input placeholder="verify code" v-model="emailForm.verificationCode"/>
              </el-col>
              <el-col :span="6">
                <el-button type="success" style="width: 100%" plain class="button-row">get code</el-button>
              </el-col>
            </el-row>
          </el-form-item>
          <div>
            <el-button :icon="RefreshRight" type="success" style="width: 30%" plain class="button-row" @click="">save
            </el-button>
          </div>
        </el-form>
      </card>
    </div>
    <div class="right-part">
      <div style="position: sticky; top: 10px">
        <card>
          <div style="text-align: center; padding: 5px 15px 0 15px">
            <el-avatar :size="70" :src="limaopic"/>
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
        <card :hidden="isChanged">
          <div style="font-weight: bold">
            修改或添加的信息:
          </div>
          <el-divider style="margin: 10px 0"/>
          <card style="margin: 0 0 8px">
            <div style="font-size: 14px">修改前</div>
            <div style="font-size: 14px"> 修改后</div>
          </card>
          <card style="margin: 0 0 8px"></card>
          <card style="margin: 0"></card>
        </card>
      </div>
    </div>

  </div>
</template>
<style scoped>
.left-part {
  flex: 1;
  margin: 5px 0 5px 5px;
}

.right-part {
  width: 300px;
  margin: 5px 5px 5px 0;
}

.button-row {
  width: 100%;
  white-space: nowrap; /* 不换行 */
  overflow: hidden; /* 超出隐藏 */
  text-overflow: ellipsis; /* 用省略号显示 */
}
</style>