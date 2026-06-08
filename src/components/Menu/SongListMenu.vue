<template>
  <n-dropdown
    :x="dropdownX"
    :y="dropdownY"
    :show="dropdownShow"
    :options="dropdownOptions"
    class="song-list-menu"
    placement="bottom-start"
    trigger="manual"
    size="large"
    @select="dropdownShow = false"
    @clickoutside="dropdownShow = false"
  />
</template>

<script setup lang="ts">
import type { SongType } from "@/typings/main"
import type { DropdownOption } from "naive-ui"
import { NFlex, NText, NImage } from "naive-ui"
import { useSongMenu } from "@/composables/useSongMenu"

defineProps<{ hiddenCover?: boolean }>()

const { getMenuOptions } = useSongMenu()

const dropdownX = ref(0)
const dropdownY = ref(0)
const dropdownShow = ref(false)
const dropdownOptions = ref<DropdownOption[]>([])

const openDropdown = (
  e: MouseEvent,
  _data: SongType[],
  song: SongType,
  index: number,
  playListId?: number,
  isDailyRecommend?: boolean,
) => {
  e.preventDefault()
  dropdownShow.value = false

  const artistName = Array.isArray(song.artists)
    ? song.artists.map((a) => a.name).join(" / ")
    : String(song.artists || "未知歌手")

  // 头部歌曲信息
  const headerOption: DropdownOption = {
    key: "data",
    type: "render",
    render: () =>
      h(
        NFlex,
        { align: "center", wrap: false, class: "song-list-card", justify: undefined },
        {
          default: () => [
            h(NImage, { src: song.coverSize?.s ?? song.cover, width: 40, height: 40,
              style: { borderRadius: "6px" }, previewDisabled: true }),
            h(NFlex, { vertical: true, size: 0 },
              {
                default: () => [
                  h(NText, { class: "text-hidden", depth: 1 }, { default: () => song.name }),
                  h(NText, { depth: 3, style: { fontSize: "12px" } },
                    { default: () => artistName }),
                ],
              }),
          ],
        },
      ),
  }

  const baseOptions = getMenuOptions(
    song,
    index,
    playListId ?? 0,
    isDailyRecommend ?? false,
    (event, args) => {
      // XMusic 暂不需要 emit removeSong，保留接口
    },
  )

  nextTick().then(() => {
    dropdownOptions.value = [headerOption, { key: "header-line", type: "divider" }, ...baseOptions]
    dropdownX.value = e.clientX
    dropdownY.value = e.clientY
    dropdownShow.value = true
  })
}

defineExpose({ openDropdown })
</script>

<style lang="scss">
.song-list-card {
  width: 220px;
  padding: 4px 10px;
  gap: 10px;

  .n-image {
    width: 40px;
    height: 40px;
    min-width: 40px;
    border-radius: 6px;
    overflow: hidden;
    flex-shrink: 0;
  }

  .text-hidden {
    max-width: 150px;
  }
}
</style>
