<script setup>
import {Setting, Lock, Message} from "@element-plus/icons-vue";
import {computed, reactive, ref} from "vue";
import {get, post} from "@/net/index.js";
import {ElMessage} from "element-plus";
import {useStore} from "@/store";

//隐私设置相关
const privacyForm = reactive({
  phone: '',
  email: '',
  wx: '',
  qq: '',
  sex: ''
})

const privacyFormRef = ref()
const saving = ref(true)

get("api/user/privacy", data => {
  privacyForm.email = data.email
  privacyForm.phone = data.phone
  privacyForm.qq = data.phone
  privacyForm.wx = data.wx
  privacyForm.sex = data.sex
  saving.value = false
})

function savePrivacy(type, status) {
  saving.value = true
  post('api/user/save-privacy', {
    type: type,
    status: Number(status)
  }, () =>{
    ElMessage.success("修改成功")
    saving.value = false
  })
}

const form = useStore().user;

const ruleFormRef = ref()
const ruleForm = reactive({
  prepass: '',
  pass: '',
  checkPass: '',
  code: ''
})

const SamePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('input your password'))
  } else if (value === ruleForm.prepass) {
    callback(new Error('new password cannot be same as old password'))
  } else {
    callback()
  }
}
const ConformPassword = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("input confirm password"))
  } else if (value !== ruleForm.pass) {
    callback(new Error("passwords don't match"))
  } else {
    callback(); // 验证通过
  }
}

const isEmailValid = computed(() => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email));
const rule = {
  code: [
    {required: true, message: "input verify code", trigger: ["change"]},
    {min: 5, max: 5, message: "verify code must be 5 digits", trigger: ["blur", "change"], type: "string"},
    {pattern: /^[0-9]{5}$/, message: "verify code must be 5 digits", trigger: ["blur", "change"]}
  ],
  prepass: [
    {required: true, message: "input your password" },
    { max: 20, min: 6, message: "the length must be in 6-20", trigger: ["blur"] },
  ]
  ,pass : [
    {required: true, message: "input your password"},
    { max: 20, min: 6, message: "the length must be in 6-20", trigger: ["blur"] },
    {validator: SamePassword}
  ],
  checkPass: [
    {required: true, validator: ConformPassword},
    { max: 20, min: 6, message: "the length must be in 6-20", trigger: ["blur", "change"] },
  ]
}
function submitForm(formRef) {
  formRef.validate(valid => {
    if (valid) {
        post('api/user/change-password', ruleForm , () => {
          ElMessage.success("密码修改成功")
        }, () =>{
          ElMessage.error("密码修改失败")
        })
    }
  })
}

const coldTime = ref(0)
function askCode(){
  if(isEmailValid.value) {
    coldTime.value = 30
    const coldTimeInterval = setInterval(() => {
      coldTime.value -= 1; // 每秒递减
      if (coldTime.value === 0) {
        clearInterval(coldTimeInterval); // 倒计时结束，清除定时器
      }
    }, 1000);

    get(
        '/api/auth/ask-code?email=' + form.email + '&type=reset',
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

const resetForm = (formEl) => {
  if (!formEl) return
  formEl.resetFields()
}

const valid = ref()
const onValidate = (prop, isValid) => valid.value = isValid

</script>
<template>
  <div style="margin: 5px 5px 5px 5px;">
    <div >
      <card :icon="Setting" title="用户隐私信息设置" style="text-align: center" v-loading="saving">
        <div class="checkbox-list">
          <el-checkbox @change="savePrivacy('phone', privacyForm.phone)"
                       v-model="privacyForm.phone">phone</el-checkbox>
          <el-checkbox @change="savePrivacy('wx', privacyForm.wx)"
                       v-model="privacyForm.wx">wx</el-checkbox>
          <el-checkbox @change="savePrivacy('qq', privacyForm.qq)"
                       v-model="privacyForm.qq">qq</el-checkbox>
          <el-checkbox @change="savePrivacy('sex', privacyForm.sex)"
                       v-model="privacyForm.sex">sex</el-checkbox>
          <el-checkbox @change="savePrivacy('email', privacyForm.email)"
                       v-model="privacyForm.email">email</el-checkbox>
        </div>
      </card>
      <card :icon="Lock" title="重置密码" class="reset-password-card">
        <el-form
            ref="ruleFormRef"
            style="max-width: 600px"
            :model="ruleForm"
            status-icon
            :rules="rule"
            label-width="auto"
            @validate="onValidate"
        >
          <el-form-item label="PrePassword" prop="prepass">
            <el-input v-model="ruleForm.prepass" type="password" autocomplete="current-password" clearable show-password/>
          </el-form-item>
          <el-form-item label="Password" prop="pass">
            <el-input v-model="ruleForm.pass" type="password" autocomplete="new-password" clearable show-password/>
          </el-form-item>
          <el-form-item label="Confirm" prop="checkPass">
            <el-input v-model="ruleForm.checkPass" type="password" autocomplete="new-password" clearable show-password
            />
          </el-form-item>
          <!-- 验证码 -->
          <el-form-item prop="code">
            <el-input v-model="ruleForm.code" placeholder="verify code">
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
          <el-form-item>
            <el-button type="primary" @click="submitForm(ruleFormRef)">
              Submit
            </el-button>
            <el-button @click="resetForm(ruleFormRef)">Reset</el-button>
          </el-form-item>
        </el-form>
      </card>
    </div>

  </div>
</template>

<style scoped>
.checkbox-list {
  display: flex;
  margin: 10px 0 10px 0;
  flex-direction: column;
  padding-left: 15px;
}

.reset-password-card {
  text-align: center;
}
</style>
