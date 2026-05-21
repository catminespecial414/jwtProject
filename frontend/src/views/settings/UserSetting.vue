<script setup>
import {Message, RefreshRight, User} from "@element-plus/icons-vue";
import {computed, ref} from "vue";
import {useStore} from "@/store";
import limaopic from "@/assets/limao.png"


//用户信息相关
const isChanged = ref(false);
const store = useStore()
const registerTime = computed(() => new Date(store.user.registerDate).toDateString())

//修改设置相关
</script>
<template>
  <div style="display: flex">
    <div class="left-part">
      <card :icon="User"
      title="User Info"
      introduce="fex or add your user info">
        <el-form label-position="top" style="margin: 0 10px 10px 10px">
          <el-form-item label="Name">
            <el-input placeholder="change your name"></el-input>
          </el-form-item>
          <el-form-item label="Tel">
            <el-input placeholder="add or change your tel"></el-input>
          </el-form-item>
          <el-form-item label="Account">
            <el-form label-position="top" style="margin: 0 10px 10px 10px">
              <el-form-item>
                wechat account
                <el-input placeholder="add or change your account address"></el-input>
              </el-form-item>
              <el-form-item>
                QQ account
                <el-input placeholder="add or change your account address"></el-input>
              </el-form-item>
            </el-form>
          </el-form-item>
          <el-form-item label="Sex">
            <el-radio-group>
              <el-radio value="male">male</el-radio>
              <el-radio value="female">female</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="Introduce">
            <el-input type="textarea" :rows="6"/>
          </el-form-item>
        </el-form>
      </card>
      <card :icon="Message"
            title="EmailMessage">
        <el-form label-position="top" style="margin: 0 10px 10px 10px">
          <el-form-item label="Email">
            <el-input placeholder="change your email"></el-input>
          </el-form-item>
          <el-form-item>
            <el-row style="width: 100%" :gutter="10">
              <el-col :span="18">
                <el-input placeholder="verify code"/>
              </el-col>
              <el-col :span="6">
              <el-button type="success" style="width: 100%" plain class="button-row">get code</el-button>
              </el-col>
            </el-row>
          </el-form-item>
          <div>
            <el-button :icon="RefreshRight" type="success" style="width: 30%" plain class="button-row">save</el-button>
          </div>
        </el-form>
      </card>
    </div>
    <div class="right-part">
      <div  style="position: sticky; top: 10px">
        <card>
          <div style="text-align: center; padding: 5px 15px 0 15px">
            <el-avatar :size="70" :src="limaopic" />
            <div style="font-weight: bold"> hello, {{store.user.username}}</div>
          </div>
          <el-divider style="margin: 10px 0"/>
          <div style="font-size: 14px; color: gray;padding: 10px">
            May 09:19:49.705 # Server initialized
            [14656] 21 May 09:19:49.708 * DB loaded from disk: 0.005 seconds
            [14656] 21 May 09:19:49.708 * Ready to accept connections
            [14656] 21 May 10:19:50.067 * 1 changes in 3600 seconds. Saving...
            [14656] 21 May 10:19:50.145 * Background saving started by pid 30516
            [14656] 21 May 10:19:50.251 # fork operation complete
            [14656] 21 May 10:19:50.254 * Background saving terminated with success
          </div>
        </card>
        <card>
          <div style="font-weight: bold">基本信息:</div>
          <el-divider style="margin: 10px 0"/>
          <div>注册时间: {{registerTime}}</div>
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
  white-space: nowrap;       /* 不换行 */
  overflow: hidden;          /* 超出隐藏 */
  text-overflow: ellipsis;   /* 用省略号显示 */
}
</style>