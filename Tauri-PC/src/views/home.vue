<script setup lang="tsx">
import {getGreeting} from '@/utils/time'
import {useAuthStore, useDataStore, useSettingStore} from '@/stores'
import PlaylistCard from '@/components/card/PlaylistCard.vue'
import SvgIcon from '@/components/global/SvgIcon.vue'
import CoverList from '@/components/list/CoverList.vue'
import ArtistList from '@/components/list/ArtistList.vue'
import {showMessage} from '@/utils/appEvents'
import {sleep} from '@/utils/helper'
import {getCacheData} from '@/utils/cache'
import {fetchUserPlaylists} from '@/service/api/playlist'
import {fetchTopArtists} from '@/service/api/artist'
import {fetchNewAlbums} from '@/service/api/album'
import {fetchHomeRecommend} from '@/service/api/home'
import type {ArtistType, CoverType} from '@/typings/main'

interface RecItemTypeBase {
  name: string
  path?: string
}

interface RecItemArtist extends RecItemTypeBase {
  type: 'artist'
  list: ArtistType[]
}

interface RecItemCover extends RecItemTypeBase {
  type: 'playlist' | 'video' | 'album'
  list: CoverType[]
}

interface RecDataType {
  playlist: RecItemCover
  artist: RecItemArtist
  video: RecItemCover
  album: RecItemCover
  systemPlaylist: RecItemCover
}

const router = useRouter()
const authStore = useAuthStore()
const dataStore = useDataStore()
const settingStore = useSettingStore()

const greetings = computed(() => {
  const greeting = getGreeting()
  const name = authStore.isLogin ? authStore.userInfo.nickname : ''
  return name ? `${greeting}，${name}` : greeting
})

// 日推标题
const dailySongsTitle = computed(() => {
  return (
      <div class="date">
        <div class="date-icon">
          <SvgIcon name="Calendar-Empty" size={30} depth={2}/>
          <NText>{new Date().getDate()}</NText>
        </div>
        <NText class="name text-hidden">每日推荐</NText>
      </div>
  )
})

// 推荐数据
const recData = ref<RecDataType>({
  playlist: {
    name: authStore.isLogin ? '专属歌单' : '推荐歌单',
    list: [] as CoverType[],
    type: 'playlist',
    path: '/discover/playlists',
  },
  artist: {
    name: '歌手推荐',
    list: [] as ArtistType[],
    type: 'artist',
    path: '/discover/artists',
  },
  video: {
    name: '推荐 MV',
    list: [] as CoverType[],
    type: 'video',
  },
  album: {
    name: '新碟上架',
    list: [] as CoverType[],
    type: 'album',
    path: '/discover/new',
  },
  systemPlaylist: {
    name: '系统推荐',
    list: [] as CoverType[],
    type: 'playlist',
  },
})

const sortedRecData = computed(() => {
  const sections = settingStore.homePageSections
      .filter((section) => section.visible)
      .sort((a, b) => a.order - b.order)
      .map((section) => {
        const key = section.key as keyof RecDataType
        return recData.value[key]
      })
      .filter((item) => item)

  // 系统推荐歌单有数据时插入到最前面
  if (recData.value.systemPlaylist.list.length > 0) {
    sections.unshift(recData.value.systemPlaylist)
  }

  return sections
})

/**
 * 将后端 CoverType 数据格式化（补全 playCount 等展示字段）
 */
const formatCoverList = (list: any[]): CoverType[] => {
  if (!list || !Array.isArray(list)) return []
  return list.map((item: any) => ({
    ...item,
    cover: item.cover || '/img/album.jpg?asset',
    playCount: item.playCount ?? 0,
  }))
}

/**
 * 将后端 ArtistType 数据格式化
 */
const formatArtistsList = (list: any[]): ArtistType[] => {
  if (!list || !Array.isArray(list)) return []
  return list.map((item: any) => ({
    ...item,
    cover: item.cover || item.avatarUrl || '/img/artist.png?asset',
    musicSize: item.musicSize ?? 0,
  }))
}

// 推荐加载状态
const recLoading = ref(true)

// 获取全部推荐
const getAllRecData = async () => {
  try {
    // 每日推荐歌曲（跨天自动刷新）
    if (authStore.isLogin) {
      dataStore.loadDailySongsData()
    }

    // 歌单推荐
    if (authStore.isLogin) {
      try {
        const playlistRes = await getCacheData(
            fetchUserPlaylists,
            {key: 'playlistRec', time: 10},
        )
        recData.value.playlist.list = formatCoverList(
            (playlistRes as any)?.filter?.((pl: any) => !pl.name?.includes('私人雷达')) ?? [],
        )
      } catch (error) {
        console.error('Error getting playlist:', error)
      }
    }

    // 歌手推荐
    try {
      const artistRes = await fetchTopArtists(6)
      recData.value.artist.list = formatArtistsList(
        (artistRes as any)?.data ?? (artistRes as any) ?? [],
      )
    } catch (error) {
      console.error('Error getting top artists:', error)
    }

    // MV 推荐 —— 后端暂无 MV 数据，留空

    // 新碟上架
    try {
      const albumRes = await fetchNewAlbums(6)
      recData.value.album.list = formatCoverList(
        (albumRes as any)?.data ?? (albumRes as any) ?? [],
      )
    } catch (error) {
      console.error('Error getting new albums:', error)
    }

    // 系统推荐歌单（精选/流行/民谣/电音/国风）
    try {
      const homeRes = await fetchHomeRecommend()
      const systemPlaylist = (homeRes as any)?.data?.systemPlaylist ?? (homeRes as any)?.systemPlaylist
      if (systemPlaylist?.list) {
        recData.value.systemPlaylist.name = systemPlaylist.name || '系统推荐'
        recData.value.systemPlaylist.list = formatCoverList(systemPlaylist.list)
      }
    } catch (error) {
      console.error('Error getting system playlists:', error)
    }
  } catch (error) {
    window.$message.error('个性化推荐获取出错')
    console.error('Error getting personalized data:', error)
  } finally {
    recLoading.value = false
  }
}

onActivated(getAllRecData)

onMounted(() => {
  getAllRecData()
})
</script>

<template>
  <div class="home">
    <div class="welcome">
      <n-h1>{{ greetings }}</n-h1>
      <n-text depth="3">由此开启好心情 ~</n-text>
    </div>
    <div v-if="authStore.isLogin" class="main-rec-list-scroll">
      <n-flex :size="20" class="rec-list" :wrap="false">
        <!--每日推荐-->
        <PlaylistCard
            :data="dataStore.dailySongsData.list"
            :title="dailySongsTitle"
            :height="90"
            description="根据你的音乐口味 · 每日更新"
            size="small"
            @click="router.push('/daily-songs')"
        />
        <!--我喜欢的音乐-->
        <PlaylistCard
            :data="dataStore.likeSongsList.data"
            :height="90"
            title="我喜欢的音乐"
            description="发现你独特的音乐品味"
            size="small"
            @click="router.push('/like')"
        />
      </n-flex>
    </div>
    <!--公共推荐-->
    <div class="rec-public" v-for="(item, index) in sortedRecData" :key="index">
      <n-flex class="title"
              align="center"
              justify="space-between"
              @click="router.push({ path: item.path ?? undefined })"
      >
        <n-h3 prefix="bar">
          <n-text>{{ item.name }}</n-text>
          <SvgIcon v-if="item.path" :size="26" name="Right"/>
        </n-h3>
      </n-flex>
      <!-- 列表 -->
      <ArtistList
          v-if="item.type === 'artist'"
          :data="item.list"
          :loading="recLoading"
      />
      <CoverList
          v-else
          :data="item.list"
          :type="item.type"
          :loading="recLoading"
      />
    </div>
  </div>
</template>

<style scoped lang="scss">
.home {
  width: 100%;
  max-width: 1500px;
  margin: 0 auto;

  .welcome {
    margin-top: 8px;
    margin-bottom: 20px;

    .n-h1 {
      margin: 0;
      font-weight: bold;
    }
  }

  .main-rec-list-scroll {
    .date {
      display: flex;
      align-items: center;
      margin-bottom: 4px;

      .date-icon {
        position: relative;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 4px;

        .n-text {
          position: absolute;
          font-size: 12px;
          color: var(--primary-hex);
          line-height: normal;
          margin-top: 4px;
          transform: scale(0.8);
        }
      }

      .name {
        font-size: 18px;
        font-weight: bold;
      }
    }
  }

  .title {
    margin-top: 28px;
    padding: 0 4px;
    width: max-content;

    .n-h {
      margin: 0;
      display: flex;
      align-items: center;
      cursor: pointer;

      .n-icon {
        opacity: 0;
        transform: translateX(4px);
        transition: opacity 0.3s,
        transform 0.3s;
      }

      &:hover {
        .n-icon {
          opacity: 1;
          transform: translateX(0);
        }
      }
    }
  }
}
</style>
