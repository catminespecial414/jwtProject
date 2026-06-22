<script setup>

import {Avatar, Compass, Document, Microphone, Picture} from "@element-plus/icons-vue";
import {useStore} from "@/store/index.js"
import {onMounted, ref} from "vue";
import {get, post} from "@/net/index.js";
const store = useStore()

const text = ref('')

const props = defineProps({
  tid: Number,
  quote: Object,
  clear: Boolean,
});

function submitComment() {
  post("api/forum/add-comment", {
    tid: props.tid,
    quote: !props.quote ? -1 : props.quote.id,
    // content: JSON.parse(text.value),
    content: text.value,
  }, () => {
    ElMessage.success("评论发表成功!")

  })
}

</script>

<template>
  <div style="padding: 0 5px 5px 5px " >
    <div class="editor">
      <!-- 头像 -->
      <el-avatar :size="33" :src="store.avatarUrl" @error="store.user.defaultAvatar"/>

      <!-- 右侧编辑区域 -->
      <div class="content">
        <el-input
            v-model="text"
            type="textarea"
            :rows="1"
            resize="none"
            :placeholder="quote ? '回复 @' + props.quote.user.username + '...' : '分享你的想法...'"
        />

        <div class="toolbar">
          <!-- 左侧功能按钮 -->
          <div class="actions">
            <el-icon>
              <Document/>
            </el-icon>
            <el-icon>
              <Compass/>
            </el-icon>
            <el-icon>
              <Picture/>
            </el-icon>
            <el-icon>
              <Microphone/>
            </el-icon>
          </div>

          <!-- 右侧发布 -->
          <div>
            <el-button type="primary" @click="submitComment">
              发布
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.editor {
  display: flex;
  gap: 15px;
}

.avatar {
  flex-shrink: 0;

}

.content {
  flex: 1;
  border-radius: 8px;
}

.toolbar {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #5e5e5e;

  display: flex;
  justify-content: space-between;
  align-items: center;
}

.actions {
  display: flex;
  gap: 18px;
  font-size: 22px;
  color: #909399;
}

.actions .el-icon {
  cursor: pointer;
}

.actions .el-icon:hover {
  color: #409eff;
}
</style>