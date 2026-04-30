<script setup lang="ts">
import { DropdownOption } from 'naive-ui'
import { CoverType, SongType } from '@/typings/main'
import { useSettingStore } from '@/stores'
import { openDescModal } from '@/utils/modal'
import { renderImgToolbar } from '@/utils/meta'
import { coverLoaded, formatNumber } from '@/utils/helper'

interface ListDetailConfig {
  // 标题类型
  titleType?: 'ellipsis' | 'normal'
  // 显示项
  showCoverMask?: boolean
  showPlayCount?: boolean
  showArtist?: boolean
  showCreator?: boolean
  showCount?: boolean
  // 搜索框对齐方式
  searchAlign?: 'center' | 'flex-end'
}

interface Props {
  detailData: CoverType | null
  listData: SongType[]
  loading: boolean
  listScrolling: boolean
  searchValue: string
  showSearch?: boolean
  hideCommentTab?: boolean
  config: ListDetailConfig
  titleText?: string
  playButtonText?: string
  moreOptions?: DropdownOption[]
}

const props = withDefaults(defineProps<Props>(), {
  showSearch: true,
  hideCommentTab: false,
  titleText: '',
  playButtonText: '播放',
  moreOptions: () => [],
})

const emit = defineEmits<{
  'update:searchValue': [value: string]
  'play-all': []
  'tab-change': [value: 'songs' | 'comments']
}>()

const router = useRouter()
const settingStore = useSettingStore()

// 当前 tab
const currentTab = ref<'songs' | 'comments'>('songs')

// 切换资源时重置 tab
watch(
  () => props.detailData?.id,
  () => {
    currentTab.value = 'songs'
  },
)

// 标题文本
const titleText = computed(() => {
  if (props.titleText) return props.titleText
  return props.detailData?.name || '未知'
})

// 处理播放全部
const handlePlayAll = () => {
  emit('play-all')
}

// 处理搜索
const handleSearch = (val: string) => {
  if ((!val || !val.trim()) && !props.searchValue) return
  emit('update:searchValue', val)
}

// 处理标签点击
const handleTagClick = (tag: string) => {
  // router.push({
  //   name: 'discover-playlists',
  //   query: { cat: tag },
  // })
}

// 处理描述点击
const handleDescriptionClick = () => {
  if (props.detailData?.description) {
    const title =
      props.titleText || (props.config.titleType === 'ellipsis' ? '专辑简介' : '节目简介')
    openDescModal(props.detailData.description, title)
  }
}

// 处理 tab 切换
const handleTabChange = (value: 'songs' | 'comments') => {
  currentTab.value = value
  emit('tab-change', value)
}
</script>

<template>
  <div :class="['list-detail', { small: listScrolling }]">
    <Transition name="fade">
      <div v-if="detailData" class="detail">
        <div class="cover" v-if="!settingStore.hiddenCovers.list">
          <n-image
            :src="detailData.coverSize?.m || detailData.cover"
            :previewed-img-props="{ style: { borderRadius: '8px' } }"
            :preview-src="detailData.cover"
            :renderToolbar="renderImgToolbar"
            showToolbarTooltip
            class="cover-img"
            @load="coverLoaded"
          >
            <template #placeholder>
              <div class="cover-loading">
                <img src="/img/album.jpg?asset" alt="loading-img" class="loading-img" />
              </div>
            </template>
          </n-image>
          <!-- 封面背板 -->
          <n-image
            class="cover-shadow"
            preview-disabled
            :src="detailData.coverSize?.m || detailData.cover"
          />
          <!-- 遮罩 -->
          <div v-if="config.showCoverMask" class="cover-mask" />
          <!-- 播放量 -->
          <div v-if="config.showPlayCount && detailData.playCount" class="play-count">
            <SvgIcon name="Play" />
            <span class="num">{{ formatNumber(detailData.playCount || 0) }}</span>
          </div>
        </div>
        <div class="data">
          <n-h2 class="name text-hidden">
            <n-ellipsis
              v-if="config.titleType === 'ellipsis'"
              :line-clamp="1"
              :tooltip="{ placement: 'bottom' }"
            >
              {{ titleText }}
            </n-ellipsis>
            <template v-else>
              {{ titleText }}
              <!--隐私歌单-->
              <n-popover
                v-if="detailData?.privacy === 10"
                :show-arrow="false"
                placement="right"
              >
                <template #trigger>
                  <SvgIcon :depth="3" name="EyeLock" size="22" />
                </template>
                <n-text>隐私歌单</n-text>
              </n-popover>
            </template>
          </n-h2>

        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped lang="scss"></style>
