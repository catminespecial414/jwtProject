<script setup>
import {Setting, Lock} from "@element-plus/icons-vue";
import {reactive, ref} from "vue";

const ruleFormRef = ref()
const ruleForm = reactive({
  prepass: '',
  pass: '',
  checkPass: '',
  code: ''
})

const rule = {
  code: [
    {required: true, message: "input verify code", trigger: ["blur", "change"]},
    {min: 5, max: 5, message: "verify code must be 5 digits", trigger: ["blur", "change"], type: "string"},
    {pattern: /^[0-9]{5}$/, message: "verify code must be 5 digits", trigger: ["blur", "change"]}
  ]
}
function submitForm(formRef) {

}

const resetForm = (formEl) => {
  if (!formEl) return
  formEl.resetFields()
}

</script>
<template>
  <div style="margin: 5px 5px 5px 5px;">
    <div >
      <card :icon="Setting" title="用户隐私信息设置" style="text-align: center">
        <div class="checkbox-list">
          <el-checkbox></el-checkbox>
          <el-checkbox></el-checkbox>
          <el-checkbox></el-checkbox>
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
        >
          <el-form-item label="Password" prop="pass">
            <el-input v-model="ruleForm.pass" type="password" autocomplete="off" clearable show-password/>
          </el-form-item>
          <el-form-item label="Password" prop="pass">
            <el-input v-model="ruleForm.pass" type="password" autocomplete="off" clearable show-password/>
          </el-form-item>
          <el-form-item label="Confirm" prop="checkPass">
            <el-input
                v-model="ruleForm.checkPass"
                type="password"
                autocomplete="off"
                clearable show-password
            />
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
