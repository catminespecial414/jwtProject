<script setup >
import {QuillEditor} from "@vueup/vue-quill";

const props = defineProps({
  editors: Object
});
</script>

<template>
  <div style="height: 100%">
    <QuillEditor theme="snow" v-model:content="props.editors.text"
                 style="overflow: clip;height: calc(100% - 44px);"
                 placeholder="请输入文本"
                 ></QuillEditor>
  </div>
</template>

<style scoped lang="less">
:deep(.ql-toolbar) {
  border-radius: 5px 5px 0 0;
  border-color: var(--el-border-color);
}

:deep(.ql-container) {
  border-radius: 0 0 5px 5px;
  border-color: var(--el-border-color);
}

:deep(.ql-editor.ql-blank::before) {
  color: var(--el-text-color-disabled);
}

:deep(.ql-editor) {
  font-size: 15px;
  color: var(--el-text-color);
}
</style>