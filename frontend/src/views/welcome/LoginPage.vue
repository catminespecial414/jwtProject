<script setup>
import {inject, reactive, ref} from "vue";
import {Key, User} from "@element-plus/icons-vue";
import {login} from "@/net/index.js"
import router from "@/router/index.js";
import {getUserInfo} from "@/net/api/user.js";
// import router from "@/router/index.js";

const form = reactive({
  username: '',
  password: '',
  remember: false
})
let flag = ref(true);

function checkTheNameLength(val){
  if (val.length >= 15) {
    flag.value = false
    return true;
  }
  else
    flag.value = true
    return false;
}

const formRef = ref()

const rule = {
  username: [
    {required: true, message: "input your username"}
  ],
  password: [
      {required: true, message: "input your password or verify code"}
  ]
}

const loading = inject('userLoading')
function checkLoginMessage(){
  formRef.value.validate(valid => {
    if (valid) {
      login(form.username, form.password, form.remember, () =>{
        getUserInfo(loading)
        router.push('/index')
      })
    }
  } )
}

</script>

<template>
  <div style="text-align: center;margin: 0 20px">
    <div style="margin-top: 150px">
      <div  class="login-title">Login</div>
      <div style="color: gray;font-size: 15px">please input your name and password</div>
      <div style="margin-top: 50px">
        <el-form :model="form" :rules="rule" ref="formRef">
          <el-form-item prop="username">
            <el-input id="name-box" slot=""
                      v-model="form.username"
                      @input="checkTheNameLength(form.username)"
                      maxlength="16"
                      :class="{ 'red-input': form.username.length >= 15}"
                      size="default"
                      placeholder="name/email"
                      type="text"
            >
              //引入icon
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
            <el-form-item prop="password">
              <el-input id="password-box" slot=""
                        v-model="form.password" clearable show-password
                        maxlength="20"
                        size="default" style="margin-top: 5px"
                        placeholder="password or verify code"
                        type="password"
              >
                //引入icon
                <template #prefix>
                  <el-icon><Key /></el-icon>
                </template>
              </el-input>
            </el-form-item>
<!--             <div  style="color: red" v-show="!flag">your name is too lang</div>-->
          <el-row>
            <el-col :span="12" style="text-align: left">
              <el-form-item prop="remember">
                <el-checkbox v-model="form.remember" label="remember" />
              </el-form-item>
            </el-col>
            <el-col :span="12" style="text-align: right">
              <el-form-item>
                <el-link @click="router.push('/reset-password')">Forget It?</el-link>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>
      <div style="margin-top: 5px">
        <el-button style="width: 270px" color="green" plain @click="checkLoginMessage">SignUp</el-button>
      </div>
      <el-divider>
        <span style="font-size: 13px;color: gray">
          No account?
        </span>
      </el-divider>
      <div style="margin-top: 5px">
        <el-button style="width: 270px" color="orange" plain @click="router.push('/register')">Register</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.red-input :deep(input){
  color: red;
}
/* 确保 Forget It 按钮与输入框右侧对齐 */
#name-box,
#password-box {
  width: 100%;
}

.el-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-col:first-child {
  display: flex;
  justify-content: flex-start;
}

.el-col:last-child {
  display: flex;
  justify-content: flex-end;
}

 .login-title {
   font-size: 40px;
   font-weight: bolder;
   color: black;
 }

/* 检测是否是暗黑模式 */
@media (prefers-color-scheme: dark) {
  .login-title {
    color: white; /* 暗黑模式下，字体颜色改为白色 */
  }
}
</style>