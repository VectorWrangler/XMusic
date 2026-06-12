<script setup lang="ts">
import { ref } from 'vue'
import { useSettingStore } from '@/stores'
import SvgIcon from '@/components/global/SvgIcon.vue'

const emit = defineEmits<{
  close: []
  hide: []
}>()

const settingStore = useSettingStore()
const rememberNotAsk = ref(false)

const handleClose = () => {
  if (rememberNotAsk.value) {
    settingStore.showCloseAppTip = false
    settingStore.closeAppMethod = 'exit'
  }
  emit('close')
}

const handleHide = () => {
  if (rememberNotAsk.value) {
    settingStore.showCloseAppTip = false
    settingStore.closeAppMethod = 'hide'
  }
  emit('hide')
}
</script>

<template>
  <div class="close-app-confirm">
    <n-text class="tip">确认关闭软件吗？</n-text>
    <n-checkbox v-model:checked="rememberNotAsk" class="checkbox">
      记住且不再询问
    </n-checkbox>
    <n-flex class="actions" justify="end">
      <n-button strong secondary @click="handleClose">
        <template #icon>
          <SvgIcon name="ExitToApp" />
        </template>
        关闭
      </n-button>
      <n-button type="primary" strong secondary @click="handleHide">
        <template #icon>
          <SvgIcon name="WindowHide" />
        </template>
        隐藏到托盘
      </n-button>
    </n-flex>
  </div>
</template>

<style scoped lang="scss">
.close-app-confirm {
  .tip {
    display: block;
    margin-bottom: 16px;
  }

  .checkbox {
    display: flex;
    align-items: center;
    margin-top: 8px;
  }

  .actions {
    margin-top: 20px;
  }
}
</style>
