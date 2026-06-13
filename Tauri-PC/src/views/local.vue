<template>
  <div class="local">
    <div class="title">
      <n-text class="keyword">本地音乐</n-text>
      <n-flex class="status">
        <n-text class="item">
          <SvgIcon name="Music" :depth="3" />
          {{ localSongs.length }} 首歌曲
        </n-text>
        <n-text class="item">
          <SvgIcon name="Storage" :depth="3" />
          {{ allMusicSize.toFixed(2) }} GB
        </n-text>
      </n-flex>
    </div>
    <n-flex class="menu" justify="space-between">
      <n-flex class="left">
        <n-button
          :focusable="false"
          :disabled="!localSongs.length"
          type="primary"
          strong
          secondary
          round
          @click="playAll"
        >
          <template #icon>
            <SvgIcon name="Play" />
          </template>
          播放
        </n-button>
        <n-button
          :focusable="false"
          class="more"
          strong
          secondary
          circle
          @click="scanLocal"
        >
          <template #icon>
            <SvgIcon name="Refresh" />
          </template>
        </n-button>
        <n-dropdown :options="moreOptions" trigger="click" placement="bottom-start">
          <n-button :focusable="false" class="more" circle strong secondary>
            <template #icon>
              <SvgIcon name="List" />
            </template>
          </n-button>
        </n-dropdown>
      </n-flex>
    </n-flex>
    <!-- 空状态 -->
    <n-flex v-if="!localSongs.length" align="center" justify="center" vertical class="empty">
      <n-empty size="large" description="当前本地歌曲为空">
        <template #extra>
          <n-button type="primary" strong secondary @click="openDirManager">
            <template #icon>
              <SvgIcon name="FolderCog" />
            </template>
            本地目录管理
          </n-button>
        </template>
      </n-empty>
    </n-flex>
    <!-- 列表 -->
    <SongList
      v-else
      :data="localSongs"
      :loading="scanning"
      hidden-size
      class="song-list"
    />
  </div>
</template>

<script setup lang="ts">
import SongList from '@/components/list/SongList.vue'
import SvgIcon from '@/components/global/SvgIcon.vue'
import { useLocalStore, useSettingStore } from '@/stores'
import { useAudioManager } from '@/service/audio-player/AudioManager'
import { openLocalMusicDirectoryModal } from '@/utils/modal'
import type { DropdownOption } from 'naive-ui'
import type { SongType } from '@/typings/main'

interface LocalSongRaw {
  path: string
  name: string
  artist: string
  album: string
  duration: number
  size: number
}

const localStore = useLocalStore()
const settingStore = useSettingStore()
const { replacePlaylist } = useAudioManager()

const scanning = ref(false)

const localSongs = computed(() => localStore.localSongs)

const allMusicSize = computed(() => {
  const totalBytes = localSongs.value.reduce((t, s) => t + (s.size || 0), 0)
  return totalBytes / (1024 ** 3)
})

const moreOptions = computed<DropdownOption[]>(() => [
  {
    label: '本地目录管理',
    key: 'folder',
    props: { onClick: () => openDirManager() },
  },
])

const mapSongs = (raw: LocalSongRaw[]): SongType[] =>
  raw.map((s, i) => ({
    id: i + 1,
    name: s.name,
    artists: s.artist ? [{ id: 0, name: s.artist }] : [],
    album: s.album ? { id: 0, name: s.album } : { id: 0, name: '未知专辑' },
    cover: '',
    duration: s.duration * 1000,
    size: s.size,
    path: s.path,
    free: 0 as const,
    mv: null,
  }))

const doScan = async (dirs: string[]) => {
  scanning.value = true
  try {
    const { invoke } = await import('@tauri-apps/api/core')
    const raw: LocalSongRaw[] = await invoke('scan_local_music', { paths: dirs })
    localStore.updateLocalSong(mapSongs(raw))
  } catch (e) {
    console.error('扫描失败:', e)
  } finally {
    scanning.value = false
  }
}

const scanLocal = () => {
  if (settingStore.localFilesPath.length === 0) {
    openDirManager()
    return
  }
  doScan(settingStore.localFilesPath)
}

const openDirManager = () => {
  openLocalMusicDirectoryModal()
}

// 目录变化时自动扫描
watch(() => settingStore.localFilesPath, (paths) => {
  if (paths.length > 0) doScan(paths)
  else localStore.updateLocalSong([])
}, { deep: true })

const playAll = () => {
  if (localSongs.value.length > 0) {
    replacePlaylist(localSongs.value, 0)
  }
}

onMounted(() => {
  if (settingStore.localFilesPath.length > 0) {
    doScan(settingStore.localFilesPath)
  }
})
</script>

<style lang="scss" scoped>
.local {
  display: flex;
  flex-direction: column;
  height: 100%;

  .title {
    display: flex;
    align-items: flex-end;
    line-height: normal;
    margin-top: 12px;
    margin-bottom: 20px;

    .keyword {
      font-size: 30px;
      font-weight: bold;
      margin-right: 12px;
    }

    .status {
      font-size: 15px;
      font-weight: normal;
      line-height: 30px;
      .item {
        display: flex;
        align-items: center;
        opacity: 0.9;
        gap: 4px;
      }
    }
  }

  .menu {
    width: 100%;
    margin-bottom: 20px;
    height: 40px;
    .more { width: 40px; }
  }

  .empty { margin-top: 60px; }

  .song-list {
    flex: 1;
    overflow: hidden;
  }
}
</style>
