<script setup>

</script>

<template>
  <div>
    <div style="display: flex;justify-content: space-between;margin: 10px 20px">
      <div style="font-size: 45px;color: grey">
        <i class="qi-100-fill"/>
      </div>
      <div style="font-weight: bold;text-align: center">
        <div style="font-size: 25px">20°C</div>
        <div style="font-size: 20px">晴</div>
      </div>
      <div style="margin-top: 13px">
        <div style="font-size: 15px">内蒙古</div>
        <div style="font-size: 14px;color: grey">呼和浩特</div>
      </div>
    </div>
    <el-divider style="margin: 10px 0"/>
    <div style="display: grid;grid-template-columns: repeat(5, 1fr);text-align: center">
      <div v-for="item in 5">
        <div style="font-size: 13px">{{ item }}时</div>
        <div style="font-size: 23px">
          <i class="qi-100-fill"/>
        </div>
        <div style="font-size: 12px">20°C</div>
      </div>
    </div>
  </div>

</template>

<style scoped>

</style>