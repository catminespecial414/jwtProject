<script setup>
  import {useDark} from "@vueuse/core";
  import {useDelayedToggle} from "element-plus";

  useDark({
    selector: 'html',
    attribute: 'class',
    valueLight: 'light',
    valueDark: 'dark',
  })

useDark(
    {
      onChanged(dark) {
        useDelayedToggle(dark)
      }
    }
)

</script>

<template>
  <div>
    <router-view/>
  </div>
</template>

<style scoped>

</style>
