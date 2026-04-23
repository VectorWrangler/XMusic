<script setup lang="ts">
import router from '@/router'
import { renderIcon } from '@/utils/helper'
import { type MenuGroupOption, type MenuInst, type MenuOption, NMenu } from 'naive-ui'
import { RouterLink } from 'vue-router'
import { useSettingStore, useUIStore } from '@/stores'
import { inTauri } from '@/utils/env'

const settingStore = useSettingStore()
const uiStore = useUIStore()

// 菜单数据
const menuRef = ref<MenuInst | null>(null)
const menuActiveKey = ref<string | number>(
  (router.currentRoute.value.name as string) || 'home',
)
// 菜单内容
const menuOptions: MenuOption[] | MenuGroupOption[] = [
  {
    key: 'home',
    link: 'home',
    label: '为我推荐',
    icon: renderIcon('Home'),
  },
  {
    key: 'like',
    link: 'like',
    label: '我的喜欢',
    icon: renderIcon('Favorite'),
  },
  {
    key: 'divider-two',
    type: 'divider',
  },
  {
    key: 'history',
    link: 'history',
    label: '最近播放',
    icon: renderIcon('History'),
  },
  {
    key: 'divider-two',
    type: 'divider',
  },
  {
    key: 'local',
    link: 'local',
    label: '本地歌曲',
    show: inTauri,
    icon: renderIcon('FolderMusic'),
  },
  {
    key: 'divider-two',
    type: 'divider',
  },
  {
    key: 'test',
    link: 'test',
    label: '测试',
    icon:()=> h("div", '测')
  },
]
/**
 * 渲染菜单标签的函数
 * 用于 Naive UI 的菜单组件，自定义菜单项的显示方式
 *
 * @param option - 菜单选项对象，包含菜单的各种属性
 * @returns 返回渲染的虚拟节点 (VNode) 或字符串
 */
const renderMenuLabel = (option: MenuOption) => {
  /**
   * 检查菜单选项是否包含 'link' 属性
   * 使用 'in' 操作符进行类型守卫，判断是否是路由链接类型的菜单项
   *
   * 这里的 link 是自定义属性，用于存储路由名称
   * 例如：{ label: '首页', key: 'home', link: 'home' }
   */
  if ('link' in option) {
    /**
     * 使用 h 函数（createElement）创建 RouterLink 组件
     *
     * h 函数参数说明：
     * 第一个参数：要渲染的组件 (RouterLink)
     * 第二个参数：组件的 props/属性
     * 第三个参数：子节点渲染函数
     *
     * RouterLink 是 Vue Router 提供的组件，用于导航
     */
    return h(
      // 组件：Vue Router 的链接组件
      RouterLink,

      // 属性：配置路由跳转目标
      {
        to: {
          // 使用路由名称进行导航，而不是路径
          // as string 是类型断言，告诉 TypeScript 这一定是字符串
          name: option.link as string,
        },
      },

      // 子内容：返回菜单显示的文字
      // 使用箭头函数确保响应式更新
      () => option.label as string,
    )
  }

  /**
   * 处理普通菜单项（没有 link 属性）
   * label 可能是字符串或返回字符串的函数
   *
   * 例如：
   * - 字符串：{ label: '关于我们', key: 'about' }
   * - 函数：{ label: () => '消息 (' + count + ')', key: 'messages' }
   */
  return typeof option.label === 'function'
    ? // 如果 label 是函数，调用它获取动态内容
      option.label()
    : // 如果 label 是字符串，直接返回（需要类型断言）
      (option.label as string)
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
        transition:
          border 0.3s var(--n-bezier),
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
