<script setup>
import {get} from "@/net/index.js";
import {ref} from "vue";
import router from "@/router/index.js";
import {Document} from "@element-plus/icons-vue";

defineProps({
  show: Boolean,
})

const emit = defineEmits(['close']);

const list = ref([])
function init(){
  get('api/forum/collects', (data) => {
    list.value = data;
  })
}

function deleteCollect(tid ){
  get(`api/forum/interact?tid=${tid}&type=collect&state=false`, () => {
    ElMessage.success("取消收藏成功")
    list.value.splice(tid,1);
  })
}
</script>

<template>
  <el-drawer
      :model-value="show"
      @open="init"
      @close="emit('close')"
      title="我的收藏列表"
      size="400px"
  >
    <div class="collect-list">
      <div
          class="collect-item"
          v-for="item in list"
          :key="item.id"
          @click="router.push(`/index/topic-detail/${item.id}`)"
      >
        <div class="content">
          <div class="title">
            {{ item.title }}
          </div>

          <div class="meta">
            <el-icon><Document /></el-icon>
            <span>#{{ item.id }}</span>
          </div>
        </div>

        <el-link
            type="danger"
            class="delete-btn"
            @click.stop="deleteCollect(item.id)"
        >
          删除
        </el-link>
      </div>
    </div>
  </el-drawer>
</template>

<style scoped>
.collect-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.collect-item {
  display: flex;
  justify-content: space-between;
  align-items: center;

  padding: 14px 16px;
  border-radius: 12px;

  background: rgba(255,255,255,0.03);
  border: 1px solid rgba(255,255,255,0.06);

  cursor: pointer;

  transition: all .25s ease;
}

.collect-item:hover {
  transform: translateY(-2px);
  background: rgba(255,255,255,0.06);
  border-color: rgba(64,158,255,.4);

  box-shadow:
      0 6px 20px rgba(0,0,0,.25),
      0 0 15px rgba(64,158,255,.15);
}

.content {
  flex: 1;
  min-width: 0;
}

.title {
  font-size: 15px;
  font-weight: 600;
  line-height: 1.6;

  color: #f5f7fa;

  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;

  overflow: hidden;
}

.meta {
  display: flex;
  align-items: center;
  gap: 4px;

  margin-top: 8px;

  font-size: 12px;
  color: #909399;
}

.delete-btn {
  margin-left: 16px;
  flex-shrink: 0;
}

.delete-btn:hover {
  transform: scale(1.05);
}
</style>
