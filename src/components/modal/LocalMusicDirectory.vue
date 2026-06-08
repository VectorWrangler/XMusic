<template>
  <div class="local-music-directory">
    <n-text class="local-list-tip">
      请选择本地音乐文件夹，将自动扫描您添加的目录，歌曲增删实时同步
    </n-text>
    <n-scrollbar style="max-height: 50vh">
      <n-list class="local-list" hoverable clickable bordered>
        <div v-if="!settingStore.localFilesPath.length" class="empty">
          <n-empty description="暂无目录" />
        </div>
        <n-list-item v-for="(path, index) in settingStore.localFilesPath" :key="index">
          <template #prefix>
            <SvgIcon :size="20" name="Folder" />
          </template>
          <template #suffix>
            <n-button :focusable="false" quaternary @click="removePath(index)">
              <template #icon>
                <SvgIcon :size="20" name="Delete" />
              </template>
            </n-button>
          </template>
          <n-thing :title="path" />
        </n-list-item>
      </n-list>
    </n-scrollbar>
    <n-flex justify="center" style="margin-top: 20px">
      <n-button class="add-path" strong secondary @click="addPath">
        <template #icon>
          <SvgIcon name="FolderPlus" />
        </template>
        添加文件夹
      </n-button>
    </n-flex>
  </div>
</template>

<script setup lang="ts">
import SvgIcon from '@/components/global/SvgIcon.vue'
import { useSettingStore } from '@/stores'

const settingStore = useSettingStore()

const addPath = async () => {
  try {
    const { open } = await import('@tauri-apps/plugin-dialog')
    const selected = await open({ directory: true, multiple: false, title: '选择本地歌曲文件夹' })
    if (selected && !settingStore.localFilesPath.includes(selected)) {
      settingStore.localFilesPath = [...settingStore.localFilesPath, selected]
    }
  } catch {
    // 非 Tauri 环境降级
  }
}

const removePath = (index: number) => {
  const updated = [...settingStore.localFilesPath]
  updated.splice(index, 1)
  settingStore.localFilesPath = updated
}
</script>

<style scoped lang="scss">
.local-list-tip {
  display: block;
  margin-bottom: 12px;
  opacity: 0.8;
}

.local-list {
  .empty {
    padding: 20px 0;
  }
}
</style>
