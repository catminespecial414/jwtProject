<script setup>
import {computed, nextTick, reactive, ref} from "vue";
import MarkdownEditor from "@/components/MarkdownEditor.vue";
import {Document} from "@element-plus/icons-vue" ;
import {post} from "@/net/index.js";
import {Delta} from "@vueup/vue-quill";
import {useStore} from "@/store/index.js";

const props = defineProps({
  show: Boolean,
  markdownType: String, //markdown编辑器的用途
  types: {
    type: Array,
    default: () => [],
  }, //话题类型
  defaultContent: {
    defaultTitle: {
      default: "",
      type: String
    },
    defaultText: {
      default: "",
      type: String
    },
    defaultType: {
      default: "0",
      type: Number
    },
    defaultButton: {
      default: "立即发布",
      type: String
    }
  },
  submit: {
    default: (editors, success) => {
      console.log(editors);
      post("api/forum/create-topic", {
        type: editors.type.id,
        title: editors.title,
        content: editors.text,
      }, () => {
        ElMessage.success("发表成功")
        success();
      })
    },
    type: Function,
  }
});

const editors = reactive({
  type: null,
  title: '',
  text: '',
  current: 0,
  uploading: false,
})

const emit = defineEmits(["close", "success"]);

//发表话题相关
function submitTopic() {
  const text = deltaToText(editors.text)
  if (text.length > 30000) {
    ElMessage.error("字数超出限制!")
    return
  }
  if (!editors.title) {
    ElMessage.info("请输入标题!")
    return
  }
  if (editors.type == null) {
    ElMessage.info("请输入帖子类型!")
    return
  }
  props.submit(editors, () => emit("success"))
}

function deltaToText(delta) {
  if (!delta.ops) return ""
  let str = ""
  for (let op of delta.ops) {
    str += op.insert
  }
  return str.replace(/\s/g, "")
}

const countTextLength = computed(() => {
  return deltaToText(editors.text).length || 0
})

const refEditor = ref()

const store = useStore()

function initEditor() {
  if (props.defaultContent.defaultText) {
    editors.text = new Delta(JSON.parse(props.defaultContent.defaultText));
  }
  editors.type = store.parseIdToType(props.defaultContent.defaultType);
  editors.title = props.defaultContent.defaultTitle;

}
</script>

<template>
  <div>
    <el-drawer direction="btt"
               :model-value="show"
               size="75vh"
               :close-on-press-escape="false"
               @close="emit('close', 'success')"
               resizable
               @open="initEditor"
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
            <el-select v-model="editors.type" value-key="id" placeholder="选择话题" style="width: 75px">
              <el-option
                  :disabled="props.types.length === 0"
                  v-for="item in props.types.filter(type => type.id > 0)"
                  :key="item.id"
                  :label="item.label"
                  :value="item"
              >
                <div>
                  <color-dot :color="item.color ? item.color : '808080FF'"/>
                  {{ item.label }}
                </div>
              </el-option>
            </el-select>
          </div>
          <div style="flex: 1;">
            <el-input :prefix-icon="Document" placeholder="请输入标题" v-model="editors.title"/>
          </div>
        </div>
        <div style="margin-left: 10px;padding: 3px">
          <color-dot :color="editors.type ? editors.type.color : '808080FF'"></color-dot>
          <span style="margin: 5px 0;color: gray;font-size: 14px">
            {{ editors.type ? "选择了: " + editors.type.label : "选择一个标签" }}
          </span>
        </div>
        <div style="flex: 1;min-height: 0" v-loading="editors.uploading"
             element-loading-text="uploading images... ">
          <MarkdownEditor :editors="editors"/>
        </div>

        <div style="display: flex;justify-content: space-between;margin-top: 10px;padding: 0 15px;">
          <div style="font-size: 14px;color: gray">
            {{ countTextLength }}/30000
          </div>
          <div>
            <el-button type="success" plain @click="submitTopic">{{props.defaultContent.defaultButton}}</el-button>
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