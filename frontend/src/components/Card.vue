<script setup>
defineProps({
  icon: Object,
  title: String,
  introduce: String
})
</script>
<template>
  <div class="card">
    <div class="card-header" v-if="title||introduce">
      <div>
        <!--      自定义图标样式     -->
        <el-icon style="margin-right: 3px; translate:0 10%">
          <component :is="icon"/>
        </el-icon>
        {{ title }}
      </div>
      <div>
        {{ introduce }}
      </div>
    </div>
    <slot name="default"/>
  </div>
</template>

<style scoped>
.card {
  border-radius: 10px;
  border: solid 1px var(--el-border-color);
  background-color: var(--el-bg-color);

  box-sizing: border-box;
  min-height: 30px;
  padding: 10px;
  margin: 10px;

  /*不透明度*/
  opacity: 0.8;
}

.card-header {
  border-bottom: solid 1px var(--el-border-color);
  padding-bottom: 5px;
  margin-bottom: 10px;

  & > :first-child {
    font-size: large;
    font-weight: bold;
  }

  & > :last-child {
    font-size: small;
    color: gray;
  }
}
</style>