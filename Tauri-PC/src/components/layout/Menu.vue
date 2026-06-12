<script setup lang="tsx">
import router from '@/router'
import {type MenuGroupOption, type MenuInst, type MenuOption, NMenu, NAvatar} from 'naive-ui'
import {RouterLink} from 'vue-router'
import {useSettingStore, useUIStore, useDataStore} from '@/stores'
import {inTauri} from '@/utils/env'
import SvgIcon from "@/components/global/SvgIcon.vue";
import {openCreatePlaylist} from "@/utils/modal";

const settingStore = useSettingStore()
const uiStore = useUIStore()
const dataStore = useDataStore()

// 菜单数据
const menuRef = ref<MenuInst | null>(null)
const menuActiveKey = ref<string | number>(
    (router.currentRoute.value.name as string) || 'home',
)
// 菜单内容
const menuOptions = computed<MenuOption[] | MenuGroupOption[]>(() => {
  const isCollapsed = uiStore.menuCollapsed
  return [
    {
      key: 'home',
      link: 'home',
      label: '为我推荐',
      icon: () => <SvgIcon name="Home"/>,
    },
    {
      key: 'like',
      link: 'like',
      label: '我的喜欢',
      icon: () => <SvgIcon name="Favorite"/>,
    },
    {
      key: 'divider-1',
      type: 'divider',
    },
    {
      key: 'history',
      link: 'history',
      label: '最近播放',
      icon: () => <SvgIcon name="History"/>,
    },
    {
      key: 'local',
      link: 'local',
      label: '本地歌曲',
      show: inTauri,
      icon: () => <SvgIcon name="FolderMusic"/>,
    },
    {
      key: 'chat',
      link: 'chat',
      label: 'AI 助手',
      icon: () => <SvgIcon name="Message"/>,
    },
    {
      key: 'divider-2',
      type: 'divider',
    },
    {
      key: 'user-playlists',
      icon: isCollapsed ? () => <SvgIcon name="PlaylistAdd"/> : undefined,
      label: () => (
          <div class="user-list">
            <NText depth={3}>创建的歌单</NText>
            <NButton
                type="tertiary"
                round
                strong
                secondary
                renderIcon={() => <SvgIcon name="Add"/>}
                onClick={(e: Event) => {
                  e.stopPropagation()
                  openCreatePlaylist()
                }}
            />
          </div>
      ),
      children: dataStore.userCreatedPlaylists.map((pl) => ({
        key: `playlist-${pl.id}`,
        label: () => (
            <div class="pl-cover">
              <NAvatar size={34} src={pl.cover}/>
              <NText>{pl.name}</NText>
            </div>
        ),
      })),
    },
    {
      key: 'liked-playlists',
      icon: isCollapsed ? () => <SvgIcon name="Star"/> : undefined,
      label: () => (
          <div class="user-list">
            <NText depth="3">收藏的歌单</NText>
          </div>
      ),
      children: dataStore.userLikeData.playlists.map((pl) => ({
        key: `liked-pl-${pl.id}`,
        label: () => (
            <div class="pl-cover">
              <NAvatar size={34} src={pl.cover}/>
              <NText>{pl.name}</NText>
            </div>
        ),
      })),
    }
  ]
})

const renderMenuLabel = (option: MenuOption) => {
  if ('link' in option && option.link) {
    return (
        <RouterLink to={{name: option.link as string}}>
          {typeof option.label === 'function' ? option.label() : option.label as string}
        </RouterLink>
    )
  }
  return typeof option.label === 'function' ? option.label() : (option.label as string)
}

const updateMenuItem = () => {
  menuActiveKey.value =
      (router.currentRoute.value.name as string) ||
      (router.currentRoute.value.matched?.[0]?.name as string)
}

// 监听路由
watch(
    () => router.currentRoute.value,
    () => updateMenuItem(),
    {immediate: true}
)
</script>
<template>
  <n-menu
      ref="menuRef"
      v-model:value="menuActiveKey"
      v-model:expanded-keys="settingStore.menuExpandedKeys"
      :class="{ cover: settingStore.menuShowCover }"
      :indent="0"
      :root-indent="26"
      :collapsed="uiStore.menuCollapsed"
      :collapsed-width="64"
      :collapsed-icon-size="22"
      :options="menuOptions"
      :render-label="renderMenuLabel"
  />
</template>
<style lang="scss" scoped>
.n-menu {
  padding-bottom: 14px;

  :deep(.n-menu-item) {
    .n-menu-item-content {
      &::before {
        border-left: 4px solid transparent;
        transition: border 0.3s var(--n-bezier),
        background-color 0.3s var(--n-bezier);
      }

      &.n-menu-item-content--selected {
        .n-text {
          color: var(--primary-hex);
        }

        &::before {
          border-left-color: var(--n-item-text-color-active);
        }
      }
    }
  }

  &.cover {
    :deep(.n-submenu-children) {
      --n-item-height: 50px;
    }
  }
}
</style>

<style lang="scss">
.user-liked {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .n-button {
    margin-left: 12px;
    --n-height: 30px;
    --n-padding: 0 16px;
    --n-icon-size: 20px;
  }
}

.user-list {
  display: flex;
  align-items: center;
  gap: 8px;

  .n-text {
    font-size: 0.93em;
  }

  .n-button {
    --n-height: 22px;
    --n-padding: 0 12px;
    --n-icon-size: 12px;
  }
}

.pl-cover {
  display: flex;
  align-items: center;

  .n-avatar {
    width: 34px;
    height: 34px;
    min-width: 34px;
    margin-right: 12px;
    border-radius: 8px;
  }
}

.roaming-label {
  .n-button {
    opacity: 0;
    pointer-events: none;
    transition: opacity 0.3s;
  }

  &:hover {
    .n-button {
      opacity: 1;
      pointer-events: auto;
    }
  }
}
</style>
