<script setup lang="ts">
import { usePlayStore, useThemeStore } from '@/stores'
import themeColor from '@/assets/themeColor.json'
import { ThemeColorType } from '@/typings/color'
import SvgIcon from '@/components/global/SvgIcon.vue'
import { getCoverColor, getCoverColorData } from '@/utils/color'
import { useDataStore } from '@/stores/data'
import { useBlobURLManager } from '@/service/resource/BlobURLManager'
import { LocalforageKeys } from '@/enum'
import { showMessage } from '@/utils/appEvents'
import { storeToRefs } from 'pinia'

const themeStore = useThemeStore()
const playStore = usePlayStore()
const dataStore = useDataStore()
const blobURLManager = useBlobURLManager()

const fileInputRef = ref<HTMLInputElement | null>(null)

const { isCustomBackground } = storeToRefs(themeStore)

// 主题色数据
const themeColors = themeColor as Record<
  string,
  { label: string; name: string; color: string }
>

// 选择颜色
const selectColor = (key: ThemeColorType) => {
  themeStore.themeColorType = key
}

// 全局着色更改
const themeGlobalColorChange = (val: boolean) => {
  if (val) getCoverColor(playStore.songCover as string)
}

// 选择背景图
const selectBackgroundImage = () => {
  fileInputRef.value?.click()
}

// 处理文件选择
const handleFileSelect = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  // 检查文件大小（限制50M）
  const maxSize = 50 * 1024 * 1024
  if (file.size > maxSize) {
    showMessage('error', '文件大小不能超过50MB')
    input.value = ''
    return
  }
  // 检查文件类型
  const isVideo = file.type.startsWith('video/')
  const isImage = file.type.startsWith('image/')
  if (!isVideo && !isImage) {
    showMessage('error', '请选择图片或视频文件')
    input.value = ''
    return
  }
  try {
    await dataStore.saveBackgroundImage(file)
    // 生成 Blob URL
    const arrayBuffer = await file.arrayBuffer()
    // 强制清理旧的 URL，确保生成新的
    blobURLManager.revokeBlobURL(LocalforageKeys.BG_Image)
    const url = blobURLManager.createBlobURL(
      arrayBuffer,
      file.type,
      LocalforageKeys.BG_Image,
    )

    if (isImage) {
      // 提取图片主色
      const image = new Image()
      image.src = url
      await new Promise((resolve) => (image.onload = resolve))
      const colorData = getCoverColorData(image)
      image.remove()
      // 保存提取的主色
      if (colorData?.main) {
        const { r, g, b } = colorData.main
        themeStore.backgroundConfig.themeColor = `#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}`
      }
      themeStore.themeBackgroundMode = 'image'
    } else {
      themeStore.themeBackgroundMode = 'video'
    }
    // 切换模式
    themeStore.backgroundImgUrl = url
    themeStore.themeFollowCover = false
    themeStore.themeGlobalColor = true
    showMessage('success', '背景设置成功')
  } catch (error) {
    console.error('Error setting background:', error)
    showMessage('error', '背景设置失败')
  }
  input.value = ''
}

const clearBackgroundImage = async () => {
  try {
    await dataStore.clearBackgroundImage()
    blobURLManager.revokeBlobURL(LocalforageKeys.BG_Image)
    themeStore.backgroundImgUrl = null
    themeStore.themeBackgroundMode = 'color'
    themeStore.backgroundConfig.themeColor = null
    showMessage('success', '已恢复纯色模式')
  } catch (error) {
    console.error('Error clearing background image:', error)
    showMessage('error', '操作失败')
  }
}
</script>

<template>
  <n-scrollbar class="theme">
    <n-h1 style="margin: 0; font-weight: bold">个性主题</n-h1>
    <div class="config-section">
      <n-card class="set-item">
        <div class="label">
          <n-text class="name">全局着色</n-text>
          <n-text class="tip" :depth="3">将主题色应用至所有元素</n-text>
        </div>
        <n-switch
          v-model:value="themeStore.themeGlobalColor"
          :disabled="isCustomBackground"
          @update:value="themeGlobalColorChange"
        />
      </n-card>
      <n-card class="set-item">
        <div class="label">
          <n-text class="name">动态颜色</n-text>
          <n-text class="tip" :depth="3">主题色跟随当前歌曲封面</n-text>
        </div>
        <n-switch
          v-model:value="themeStore.themeFollowCover"
          :disabled="isCustomBackground"
          @update:value="(val: boolean) => { if (val) getCoverColor(playStore.songCover as string) }"
        />
      </n-card>
      <n-card class="set-item">
        <div class="label">
          <n-text class="name">自定义背景</n-text>
          <n-text class="tip" :depth="3">支持图片或视频（50MB以内）</n-text>
        </div>
        <div class="bg-actions">
          <n-button
            v-if="isCustomBackground"
            size="small"
            type="error"
            strong
            secondary
            @click="clearBackgroundImage"
          >
            取消
          </n-button>
          <n-button
            size="small"
            type="primary"
            strong
            secondary
            @click="selectBackgroundImage"
          >
            {{ isCustomBackground ? '更换' : '选择文件' }}
          </n-button>
        </div>
        <input
          ref="fileInputRef"
          type="file"
          accept="image/*, video/*"
          style="display: none"
          @change="handleFileSelect"
        />
      </n-card>

      <!--自定义背景：背景配置-->
      <template v-if="isCustomBackground">
        <n-card class="set-item">
          <div class="label">
            <n-text class="name">放大倍数</n-text>
            <n-text class="tip" :depth="3">调整背景图缩放比例</n-text>
          </div>
          <n-slider
            v-model:value="themeStore.backgroundConfig.scale"
            :min="1"
            :max="2"
            :step="0.05"
            :format-tooltip="(v: number) => `${v.toFixed(2)}x`"
            style="width: 120px"
          />
        </n-card>
        <n-card class="set-item">
          <div class="label">
            <n-text class="name">遮罩透明度</n-text>
            <n-text class="tip" :depth="3">覆盖在背景图上的黑色遮罩</n-text>
          </div>
          <n-slider
            v-model:value="themeStore.backgroundConfig.maskOpacity"
            :min="30"
            :max="95"
            :step="5"
            :format-tooltip="(v: number) => `${v}%`"
            style="width: 120px"
          />
        </n-card>
        <n-card class="set-item">
          <div class="label">
            <n-text class="name">模糊度</n-text>
            <n-text class="tip" :depth="3">背景图模糊程度</n-text>
          </div>
          <n-slider
            v-model:value="themeStore.backgroundConfig.blur"
            :min="0"
            :max="20"
            :step="1"
            :format-tooltip="(v: number) => `${v}px`"
            style="width: 120px"
          />
        </n-card>
      </template>
    </div>
    <!--纯色模式：选择主题色-->
    <div
      v-if="!isCustomBackground"
      class="color-section"
      :class="{ disable: themeStore.themeFollowCover }"
    >
      <n-text class="section-title" :depth="2">选择主题色</n-text>
      <div class="color-grid">
        <div
          v-for="(colorData, key) in themeColors"
          :key="key"
          class="color-item"
          :class="{
            active: themeStore.themeColorType === key && !themeStore.themeFollowCover,
          }"
          :style="{
            '--color':
              key === 'custom' ? themeStore.themeCustomColor || '#888' : colorData.color,
          }"
          :title="colorData.name"
          @click="
            !themeStore.themeFollowCover &&
            key !== 'custom' &&
            selectColor(key as ThemeColorType)
          "
        >
          <!--普通颜色-->
          <template v-if="key !== 'custom'">
            <div class="color-circle">
              <Transition name="fade">
                <SvgIcon
                  v-if="themeStore.themeColorType === key && !themeStore.themeFollowCover"
                  :size="20"
                  name="Check"
                />
              </Transition>
            </div>
            <n-text class="color-name" :depth="2">{{ colorData.name }}</n-text>
          </template>
          <!--自定义颜色-->
          <template v-else>
            <div class="color-circle custom-trigger">
              <SvgIcon
                v-if="
                  themeStore.themeColorType === 'custom' && !themeStore.themeFollowCover
                "
                name="Check"
                :size="16"
              />
              <div class="color-picker-overlay">
                <n-color-picker
                  v-model:value="themeStore.themeCustomColor"
                  :show-alpha="false"
                  :modes="['hex']"
                  placement="top"
                  :disabled="themeStore.themeFollowCover"
                  @update:show="(show: boolean) => show && selectColor('custom')"
                />
              </div>
            </div>
            <n-text class="color-name" :depth="2">{{ colorData.name }}</n-text>
          </template>
        </div>
      </div>
    </div>
  </n-scrollbar>
</template>

<style scoped lang="scss">
.config-section {
  margin: 16px 0;
  display: grid;
  gap: 16px;

  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));

  .set-item {
    min-width: 0;
    border-radius: 8px;
    :deep(.n-card-content) {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }

    .label {
      display: flex;
      flex-direction: column;
      .name {
        font-size: 14px;
      }
      .tip {
        font-size: 12px;
        margin-top: 2px;
      }
    }
    .bg-actions {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }
}
.color-section {
  transition: opacity 0.3s ease;
  &.disable {
    opacity: 0.4;
    pointer-events: none;
  }
  .section-title {
    display: block;
    font-size: 13px;
    margin-bottom: 12px;
  }
  .color-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(60px, 1fr));
    gap: 12px;
    .color-item {
      border-radius: 8px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 6px;
      padding: 8px;
      cursor: pointer;
      transition:
        background-color 0.3s ease,
        box-shadow 0.3s ease;
      &:hover {
        background-color: rgba(var(--primary), 0.08);
      }
      &.active {
        background-color: rgba(var(--primary), 0.12);
        .color-circle {
          box-shadow: 0 0 0 3px rgba(var(--primary), 0.3);
        }
      }
      .color-circle {
        position: relative;
        width: 36px;
        height: 36px;
        border-radius: 50%;
        background-color: var(--color);
        display: flex;
        align-items: center;
        justify-content: center;
        transition: background-color 0.3s ease;
        color: #fff;
        &.custom-trigger {
          cursor: pointer;
          overflow: hidden;
          .color-picker-overlay {
            position: absolute;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            opacity: 0;
            cursor: pointer;
          }
        }
      }
      .color-name {
        font-size: 12px;
        text-align: center;
      }
    }
  }
}
</style>
