<template>
  <div class="artist">
    <Transition name="fade" mode="out-in">
      <div v-if="artistDetail" class="detail">
        <div class="cover">
          <n-image
            :src="artistDetail.coverSize?.m || artistDetail.cover"
            class="cover-img"
            preview-disabled
          >
            <template #placeholder>
              <div class="cover-loading">
                <img src="/img/artist.png?asset" class="loading-img" alt="loading" />
              </div>
            </template>
          </n-image>
        </div>
        <div class="data">
          <div class="name text-hidden">
            <n-text class="name-text">{{ artistDetail.name || '未知歌手' }}</n-text>
          </div>
          <!-- 信息 -->
          <n-flex class="meta">
            <div class="item">
              <SvgIcon name="Music" :depth="3" />
              <n-text>{{ artistDetail.musicSize || 0 }}</n-text>
            </div>
            <div class="item">
              <SvgIcon name="Album" :depth="3" />
              <n-text>{{ artistDetail.albumSize || 0 }}</n-text>
            </div>
          </n-flex>
          <!-- 简介 -->
          <n-text
            v-if="artistDetail.description"
            class="description text-hidden"
            depth="3"
          >
            {{ artistDetail.description }}
          </n-text>
          <n-flex class="menu">
            <n-button
              :focusable="false"
              type="primary"
              strong
              secondary
              round
              @click="playAll"
            >
              <template #icon>
                <SvgIcon name="Play" />
              </template>
              播放全部
            </n-button>
          </n-flex>
        </div>
      </div>
      <div v-else class="detail">
        <n-skeleton class="cover" width="200" height="200" circle />
        <div class="data">
          <n-skeleton :repeat="3" text />
        </div>
      </div>
    </Transition>
    <!-- 歌曲列表 -->
    <SongList
      :data="songs"
      :loading="loading"
      height="auto"
      disabled-sort
    />
  </div>
</template>

<script setup lang="ts">
import SongList from '@/components/list/SongList.vue'
import SvgIcon from '@/components/global/SvgIcon.vue'
import type { ArtistType, SongType } from '@/typings/main'
import { fetchArtistDetail, fetchArtistSongs } from '@/service/api/artist'
import { useAudioManager } from '@/service/audio-player/AudioManager'

const route = useRoute()
const { replacePlaylist } = useAudioManager()

const artistId = computed(() => Number(route.query.id))
const artistDetail = ref<ArtistType | null>(null)
const songs = ref<SongType[]>([])
const loading = ref(true)

const loadData = async (id: number) => {
  if (!id) return
  loading.value = true
  artistDetail.value = null
  songs.value = []

  try {
    const [detailRes, songsRes] = await Promise.all([
      fetchArtistDetail(id),
      fetchArtistSongs(id),
    ])
    if (detailRes.data) artistDetail.value = detailRes.data
    if (songsRes.data) songs.value = songsRes.data
  } catch (e) {
    console.error('获取歌手详情失败:', e)
  } finally {
    loading.value = false
  }
}

const playAll = () => {
  if (songs.value.length > 0) {
    replacePlaylist(songs.value, 0)
  }
}

watch(() => artistId.value, (val) => {
  if (val) loadData(val)
}, { immediate: true })
</script>

<style lang="scss" scoped>
.artist {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;

  .detail {
    display: flex;
    padding: 20px 0 30px 0;

    .cover {
      width: 200px;
      height: 200px;
      min-width: 200px;
      margin-right: 24px;
      border-radius: 50%;
      overflow: hidden;
    }

    .data {
      display: flex;
      flex-direction: column;
      flex: 1;
      justify-content: center;

      .name {
        font-size: 30px;
        font-weight: bold;
        margin-bottom: 12px;
      }

      .meta {
        margin-bottom: 8px;

        .item {
          display: flex;
          align-items: center;
          cursor: pointer;
          gap: 4px;
        }
      }

      .description {
        margin-bottom: 12px;
        line-clamp: 2;
        -webkit-line-clamp: 2;
      }

      .menu {
        margin-top: 8px;
      }
    }
  }
}
</style>
