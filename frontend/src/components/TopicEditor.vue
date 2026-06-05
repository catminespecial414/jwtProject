<script setup>
import {reactive} from "vue";
import MarkdownEditor from "@/components/MarkdownEditor.vue";
import {Document} from "@element-plus/icons-vue" ;
import {QuillEditor} from "@vueup/vue-quill";

const props = defineProps({
  show: Boolean,
  markdownType: String, //markdown编辑器的用途
  types: {
    type: Array,
    default: () => [],
  } //话题类型
});

const editors = reactive({
  type: null,
  title: '',
  text: '',
  current: 0,
  uploading: false,
})

const emit = defineEmits(["close"]);

//发表话题相关
function submitTopic(){
  console.info(editors.text)
}

</script>

<template>
  <div>
    <el-drawer direction="btt"
               :model-value="show"
               size="75vh"
               :close-on-press-escape="false"
               @close="emit('close')"
               resizable
    >
      <template #header>
        <div>
          <div style="font-weight: bold;">发表帖子</div>
          <div style="font-size: 13px;color: gray;">发表相关帖子</div>
        </div>
      </template>
      <!--选择话题相关-->
      <div style="
      height:100%;
      display:flex;
      flex-direction:column;">
        <div style="display: flex;gap: 10px;"
        >
          <div style="width: auto">
            <el-select v-model="editors.type" placeholder="选择话题" style="width: 75px">
              <el-option
                  :disabled="props.type.length === 0"
                  v-for="item in props.types"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
              ></el-option>
            </el-select>
          </div>
          <div style="flex: 1;">
            <el-input :prefix-icon="Document" placeholder="请输入标题" v-model="editors.title"/>
          </div>
        </div>

        <div style="margin-top: 10px;flex: 1;min-height: 0" v-loading="editors.uploading" element-loading-text="uploading images... ">
          <MarkdownEditor :editors="editors"/>
        </div>

        <div style="display: flex;justify-content: space-between;margin-top: 10px;padding: 0 15px;">
          <div style="font-size: 14px;color: gray">
            {{ editors.text?.length || 0}}/30000
          </div>
          <div>
            <el-button type="success" plain @click="submitTopic">提交</el-button>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<style scoped lang="less">
//样式穿刺
:deep(.el-drawer) {
  width: 700px;
  display: flex;
  margin: auto;
  border-radius: 10px;
}

:deep(.el-drawer__header) {
  margin: 0;
}

:deep(.el-drawer__body) {
  padding: 15px;
  overflow: hidden;
}
</style>