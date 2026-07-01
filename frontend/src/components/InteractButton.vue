<script setup>
import {
  CaretBottom,
  ChatDotRound,
  Star,
  Share, Edit
} from '@element-plus/icons-vue'
import {useStore} from "@/store/index.js";
const props = defineProps({
  interact: Object,
  editable: Number,
  commentable: Boolean,
  showComment: Boolean,
  tid: Number,
  quote: Object,
  disabled: Boolean
})

const store = useStore()

const emit = defineEmits(['interact', 'hidden', 'edit','comment', 'update:showComment','title'])

function toggleComment() {
  emit('update:showComment', !props.showComment)
}

function handleCollect() {
  emit('interact', 'collect', '收藏')
}

function handleLike() {
  emit('interact', 'like', '点赞')
}

function handleFavourite() {
  emit('interact', 'favourite', '喜欢')
}

function handleEdit() {
  return store.user.id === props.editable
}
</script>

<template>
  <div class="interact-bar">

    <!-- 赞同 -->
    <div class="vote-group">
      <el-button type="primary" class="vote-btn" :plain="props.interact.favourite.active" @click="handleFavourite">
        ▲ 赞同 {{ props.interact.favourite.count }}
      </el-button>

      <el-button type="primary" class="vote-arrow">
        <el-icon>
          <CaretBottom/>
        </el-icon>
      </el-button>
    </div>

    <!-- 评论 -->
    <el-button text class="action-btn" @click="toggleComment" v-if="commentable">
      <el-icon>
        <ChatDotRound/>
      </el-icon>
      <span>149 条评论</span>
    </el-button>

    <!-- 收藏 -->
    <el-button text class="action-btn" @click="handleCollect"
               :color="props.interact.collect.active? '#f7b500' : '#909399'">
      <el-icon>
        <Star/>
      </el-icon>
      <span>{{ props.interact.collect.count }}</span>
    </el-button>

    <!-- 喜欢 -->
    <el-button text class="action-btn" @click="handleLike" :color="props.interact.like.active? '#ff6b6b' : '#909399' ">
      ❤
      <span>{{ props.interact.like.count }}</span>
    </el-button>

    <!-- 分享 -->
    <el-button text class="action-btn">
      <el-icon>
        <Share/>
      </el-icon>
      <span>分享</span>
    </el-button>

    <!-- 编辑 -->
    <el-button text class="action-btn" v-if="handleEdit()" @click="emit('edit');" :disabled="props.disabled">
      <el-icon>
        <Edit/>
      </el-icon>
      <span>编辑</span>
    </el-button>
  </div>
  <!-- 评论区 -->
  <div class="comments-wrapper" v-show="props.showComment"
  >
    <comments-bar :tid="props.tid" :quote="props.quote" :clear="!props.showComment"/>
  </div>
</template>

<style scoped lang="less">
.interact-bar {
  margin: 5px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.vote-group {
  display: flex;
  align-items: center;
}

.vote-btn {
  border-radius: 6px 0 0 6px;
}

.vote-arrow {
  width: 40px;
  border-radius: 0 6px 6px 0;
  margin-left: 1px;
}

.action-btn {
  //color: #8590a6;
  font-size: 15px;
  padding: 8px 10px;

  :deep(.el-icon) {
    margin-right: 5px;
  }

  &:hover {
    color: #1772f6;
  }
}

&.locked {
  opacity: 0.5;
  &:hover {
    font-size: unset;
    cursor: not-allowed;
  }
}

.comments-wrapper {
  margin-top: 12px;
}
</style>