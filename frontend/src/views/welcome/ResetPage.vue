<script setup>
import {computed, reactive, ref} from "vue";
import router from "@/router/index.js";
import {Key, Message} from "@element-plus/icons-vue";
import {get} from "@/net/index.js";
import {ElMessage} from "element-plus";

const active = ref(1)

const formRef = ref()
const resetFormRef = ref()

// 第一步：验证身份的表单
const form = reactive({
  email: "",
  password: "",
  code: ""
})

// 第二步：重置密码的表单
const resetForm = reactive({
  newPassword: "",
  confirmPassword: ""
})

// 是否使用验证码方式（默认false，即使用原密码方式）
const useCodeMethod = ref(false)

// 验证原密码（当不使用验证码方式时）
const validatePassword = (rule, value, callback) => {
  if (useCodeMethod.value) {
    callback() // 如果使用验证码方式，则不验证原密码
    return
  }
  if (value === "") {
    callback(new Error("请输入原密码"))
  } else if (value.length < 6 || value.length > 20) {
    callback(new Error("密码长度必须在6-20之间"))
  } else {
    callback()
  }
}

// 验证验证码（当使用验证码方式时）
const validateCode = (rule, value, callback) => {
  if (!useCodeMethod.value) {
    callback() // 如果不使用验证码方式，则不验证验证码
    return
  }
  if (value === "") {
    callback(new Error("请输入验证码"))
  } else if (!/^[0-9]{5}$/.test(value)) {
    callback(new Error("验证码必须为5位数字"))
  } else {
    callback()
  }
}

// 验证新密码
const validateNewPassword = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("请输入新密码"))
  } else if (value.length < 6 || value.length > 20) {
    callback(new Error("密码长度必须在6-20之间"))
  } else {
    callback()
  }
}

// 确认新密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("请确认新密码"))
  } else if (value !== resetForm.newPassword) {
    callback(new Error("两次输入的密码不一致"))
  } else {
    callback()
  }
}

// 第一步的表单验证规则
const rule = {
  email: [
    {required: true, type: "email", message: "请输入正确的邮箱格式", trigger: ["blur", 'change']},
  ],
  password: [
    {validator: validatePassword, trigger: ["blur", "change"]}
  ],
  code: [
    {validator: validateCode, trigger: ["blur", "change"]}
  ]
}

// 第二步的表单验证规则
const resetRule = {
  newPassword: [
    {required: true, validator: validateNewPassword, trigger: ["blur", "change"]}
  ],
  confirmPassword: [
    {required: true, validator: validateConfirmPassword, trigger: ["blur", "change"]}
  ]
}

// 邮箱格式校验
const isEmailValid = computed(() => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email))

// 请求验证码冷却时间
const coldTime = ref(0)

function askCode() {
  if (isEmailValid.value) {
    coldTime.value = 15
    const coldTimeInterval = setInterval(() => {
      coldTime.value -= 1
      if (coldTime.value === 0) {
        clearInterval(coldTimeInterval)
      }
    }, 1000)

    get(
        '/api/auth/reset?email=' + form.email,
        () => {
          ElMessage.success("验证码已发送，请查收！")
          useCodeMethod.value = true // 发送验证码后自动切换到验证码方式
        },
        (msg) => {
          ElMessage.error("发送验证码失败，请稍后再试！" + msg)
          coldTime.value = 0
          clearInterval(coldTimeInterval)
        }
    )
  } else {
    ElMessage.warning("请输入正确的邮箱地址")
  }
}

// 切换 验证方式
function toggleMethod(method) {
  useCodeMethod.value = method
  if (method) {
    form.password = "" // 切换到验证码方式时清空密码
  } else {
    form.code = "" // 切换到原密码方式时清空验证码
  }
  // 触发表单验证
  formRef.value?.validateField('password')
  formRef.value?.validateField('code')
}

// 第一步：提交验证身份信息
function checkIdentity() {
  formRef.value.validate((valid) => {
    if (valid) {
      // 构造提交的数据
      const submitData = {
        email: form.email,
        type: useCodeMethod.value ? 'code' : 'password'
      }

      if (useCodeMethod.value) {
        submitData.code = form.code
      } else {
        submitData.password = form.password
      }

      // TODO: 调用接口验证身份
      // post('/api/auth/check-identity', submitData, () => {
      //   ElMessage.success("身份验证成功！")
      //   active.value = 1
      // })

      // 暂时模拟验证成功
      ElMessage.success("身份验证成功！")
      active.value = 1
    } else {
      ElMessage.warning("请检查表单填写是否正确")
    }
  })
}

// 第二步：提交重置密码
function submitReset() {
  resetFormRef.value.validate((valid) => {
    if (valid) {
      // TODO: 调用接口重置密码
      // post('/api/auth/reset-password', {
      //   email: form.email,
      //   newPassword: resetForm.newPassword,
      //   // 携带之前验证身份的信息
      //   type: useCodeMethod.value ? 'code' : 'password',
      //   credential: useCodeMethod.value ? form.code : form.password
      // }, () => {
      //   ElMessage.success("密码重置成功！")
      //   router.push('/')
      // })

      // 暂时模拟重置成功
      ElMessage.success("密码重置成功！")
      router.push('/')
    } else {
      ElMessage.warning("请检查表单填写是否正确")
    }
  })
}
</script>
<template>
  <div style="margin-top: 180px;text-align: center">
    <div style="margin-bottom: 30px">
      <el-steps :active="active" finish-status="success" align-center style="max-width: 500px;margin: 0 auto;">
        <el-step title="Verify Identity"/>
        <el-step title="Reset Password"/>
      </el-steps>
    </div>

    <!-- 第一步：验证身份 -->
    <div style="margin-top: 30px" v-if="active === 0">
      <div style="font-size: 20px;font-weight: bold;margin-bottom: 30px;">验证身份</div>

      <el-form :model="form" :rules="rule" ref="formRef" style="max-width: 300px;margin: 0 auto;">
        <!-- 邮箱 -->
        <el-form-item prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" autocomplete="email">
            <template #prefix>
              <el-icon><Message /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 切换验证方式 -->
        <div style="margin-bottom: 15px;text-align: left;">
          <el-radio-group v-model="useCodeMethod" @change="toggleMethod" size="small">
            <el-radio-button :value="false" plain>原密码</el-radio-button>
            <el-radio-button :value="true" plain>验证码</el-radio-button>
          </el-radio-group>
        </div>

        <!-- 原密码输入框（当不使用验证码时显示） -->
        <el-form-item prop="password" v-show="!useCodeMethod">
          <el-input v-model="form.password" placeholder="请输入原密码" type="password" show-password>
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 验证码输入框（当使用验证码时显示） -->
        <el-form-item prop="code" v-show="useCodeMethod">
          <el-input v-model="form.code" placeholder="请输入验证码">
            <template #prefix>
              <el-icon><Message /></el-icon>
            </template>
            <template #suffix v-if="useCodeMethod">
              <el-button size="small" @click="askCode" :disabled="coldTime > 0 || !isEmailValid">
                {{ coldTime > 0 ? coldTime + 's' : 'send' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>

        <!-- 下一步按钮 -->
        <el-form-item>
          <el-button style="width: 100%;" type="primary" @click="checkIdentity" :disabled="!form.email || (!form.password && !form.code)" plain>
            下一步
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 第二步：重置密码 -->
    <div style="margin-top: 30px" v-if="active === 1">
      <div style="font-size: 20px;font-weight: bold;margin-bottom: 30px;">重置密码</div>

      <el-form :model="resetForm" :rules="resetRule" ref="resetFormRef" style="max-width: 300px;margin: 0 auto;">
        <el-form-item prop="newPassword">
          <el-input v-model="resetForm.newPassword" placeholder="请输入新密码" type="password" show-password>
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input v-model="resetForm.confirmPassword" placeholder="请确认新密码" type="password" show-password>
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 提交按钮 -->
        <el-form-item>
          <el-button style="width: 100%;" type="success" @click="submitReset" plain>
            重置密码
          </el-button>
        </el-form-item>

        <!-- 返回上一步 -->
        <el-form-item>
          <el-button style="width: 100%;" @click="active = 0" plain>
            返回上一步
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 返回登录 -->
    <div style="margin-top: 20px;">
      <el-link @click="router.push('/')">
        返回登录
      </el-link>
    </div>
  </div>
</template>

<style scoped>
</style>
