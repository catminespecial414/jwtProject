<script setup>
import {useStore} from "@/store";

const store = useStore();

defineProps({
  type: String,
})
</script>

<template>
  <div class="topic-type" :style="{color: store.parseIdToTypeColor(type) + 'AA',
             borderColor: store.parseIdToTypeColor(type) + 'FF ',
             backgroundColor: store.parseIdToTypeColor(type) + '11',}">
    {{ store.parseIdToType(type) }}
  </div>
</template>

<style scoped>
.topic-type {
  padding: 0 10px;
  display: inline-block;
  border-radius: 10px;
  border: 0.5px solid grey;
  font-size: 10px;
}

</style>