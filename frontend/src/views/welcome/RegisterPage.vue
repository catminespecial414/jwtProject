<script setup>
import {computed, reactive, ref} from "vue";
import {Key, User, Message} from "@element-plus/icons-vue";
import {get} from "@/net/index.js"
import router from "@/router/index.js";
import {ElMessage} from "element-plus";
import {apiAuthAskCode, apiAuthRegister} from "@/net/api/user.js";
// import {get} from "axios";

const form = reactive({
  username: '',
  password: '',
  code: '',
  email: '',
})
const validateUsername = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("input your username"))
  } else if (!/^[a-zA-Z\u4e00-\u9fa5]+$/.test(value)){
    callback(new Error("special characters are not allowed!"))
  } else {
    callback(); // 验证通过
  }
}
const ConformPassword = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("input confirm password"))
  } else if (value !== form.password) {
    callback(new Error("passwords don't match"))
  } else {
    callback(); // 验证通过
  }
}

const formRef = ref()
const coldTime = ref(0)

const rule = {
  username: [
    { required: true, validator: validateUsername, trigger: ["blur", "change"] },
    { max: 15, min: 3, message: "the length must be in 3-15", trigger: ["blur", "change"] },
  ],
  password: [
    {required: true, message: "input your password"},
    { max: 20, min: 6, message: "the length must be in 6-20", trigger: ["blur", 'change'] },
  ],
  confirmPassword: [
    {required: true, validator: ConformPassword, trigger: ["blur", 'change']},
    { max: 20, min: 6, message: "the length must be in 6-20", trigger: ["blur", 'change'] },
  ],
  email: [
    {required: true, type: "email", trigger: ["blur", 'change']},
  ],
  code: [
    { required: true, message: "input verify code", trigger: ["blur", "change"] },
    { min: 5, max: 5, message: "verify code must be 5 digits", trigger: ["blur", "change"], type: "string" },
    { pattern: /^[0-9]{5}$/, message: "verify code must be 5 digits", trigger: ["blur", "change"] }
  ]
}

//请求验证码
const isEmailValid = computed(() => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email));
function askCode(){
  if(isEmailValid.value) {
    apiAuthAskCode(form, coldTime)
  } else {
    ElMessage.info("请输入正确的邮件名")
  }
}
// 提交注册
function checkRegisterMessage() {
  formRef.value.validate((valid) => {
    if (valid) {
      apiAuthRegister(form);
    } else {
      ElMessage.warning(`请检查表单填写是否正确`);
    }
  })
}


</script>

<template>
  <div style="text-align: center;margin: 0 20px">
    <div style="margin-top: 120px">
      <div class="register-title">Register</div>
      <div style="color: gray;font-size: 15px">create your account</div>

      <div style="margin-top: 50px">
        <el-form :model="form" :rules="rule" ref="formRef" class="form-container">

          <!-- 用户名 -->
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="username">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- 邮箱 -->
          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="email">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- 验证码 -->
          <el-form-item prop="code">
            <el-input v-model="form.code" placeholder="verify code">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>

              <!-- 发送验证码按钮 -->
              <template #suffix>
                <el-button size="small" @click="askCode" :disabled="coldTime > 0 || !isEmailValid">
                  {{ coldTime > 0 ? coldTime : 'send' }}
                </el-button>
              </template>
            </el-input>
          </el-form-item>

          <!-- 密码 -->
          <el-form-item prop="password">
            <el-input v-model="form.password" show-password placeholder="password">
              <template #prefix>
                <el-icon><Key /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword"  show-password placeholder="confirm password">
              <template #prefix>
                <el-icon><Key /></el-icon>
              </template>
            </el-input>
          </el-form-item>
        </el-form>
      </div>

      <!-- 注册按钮 -->
      <div style="margin-top: 10px">
        <el-button style="width: 270px" color="green" plain @click="checkRegisterMessage">
          Register
        </el-button>
      </div>

      <el-divider>
        <span style="font-size: 13px;color: gray">
          Already have an account?
        </span>
      </el-divider>

      <!-- 返回登录 -->
      <div style="margin-top: 5px">
        <el-button style="width: 270px" color="orange" plain @click="router.push('/')">
          Back to Login
        </el-button>
      </div>

    </div>
  </div>
</template>

<style scoped>
.form-container {
  width: 270px;
  margin: 0 auto;
}

.register-title {
  font-size: 40px;
  font-weight: bolder;
  color: black;
}

/* 检测是否是暗黑模式 */
@media (prefers-color-scheme: dark) {
  .register-title {
    color: white; /* 暗黑模式下，字体颜色改为白色 */
  }
}
</style>