<script setup >
import {Quill, QuillEditor} from "@vueup/vue-quill";
import ImageResize from "quill-image-resize-vue";
import { ImageExtend, QuillWatch } from "quill-image-super-solution-module";
import axios from "axios";
import {accessHeader} from "@/net/index.js";
import {ref} from "vue";

const props = defineProps({
  editors: Object,
});

Quill.register('modules/imageResize', ImageResize)
Quill.register('modules/ImageExtend', ImageExtend)
Quill.register('modules/QuillWatch', QuillWatch)

const editorOption = {
  modules: {
    toolbar: {
      container: [
        "bold", "italic", "underline", "strike","clean",
        {color: []}, {'background': []},
        {size: ["small", false, "large", "huge"]},
        { header: [1, 2, 3, 4, 5, 6, false] },
        {list: "ordered"}, {list: "bullet"}, {align: []},
        "blockquote", "code-block", "link", "image",
        { indent: '-1' }, { indent: '+1' }
      ],
      handlers: {
        'image' : function () {
          QuillWatch.emit(this.quill.id)
        }
      }
    },
    imageResize: {
      modules: ['Resize', 'DisplaySize']
    },
    ImageExtend: {
      action:  axios.defaults.baseURL + '/api/image/cache',
      name: 'file',
      size: 5,
      loading: true,
      accept: 'image/png, image/jpeg, image/gif, image/jpg',
      response: (resp) => {
        if(resp.data) {
          return axios.defaults.baseURL + '/image' + resp.data
        } else {
          return null
        }
      },
      methods: 'POST',
      headers: xhr => {
        xhr.setRequestHeader('Authorization', accessHeader().Authorization);
      },
      start: () => props.editors.uploading = true,
      success: () => {
        ElMessage.success('图片上传成功!')
        props.editors.uploading = false
      },
      error: () => {
        ElMessage.warning('图片上传失败，请联系管理员!')
        props.editors.uploading = false
      }
    },
  }
}


</script>

<template>
  <div style="height: 100%">
    <QuillEditor theme="snow" v-model:content="props.editors.text"
                 style="overflow: clip;height: calc(100% - 70px);"
                 placeholder="请输入文本"
                 :options="editorOption"
                 content-type="delta"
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