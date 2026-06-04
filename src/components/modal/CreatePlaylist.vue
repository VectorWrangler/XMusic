<script setup lang="ts">
import { ref } from 'vue'
import type { FormInst, FormRules } from 'naive-ui'
import { useDebounceFn } from '@vueuse/core'
import { fetchCreatePlaylist } from '@/service/api/playlist'
import { showMessage } from '@/utils/appEvents'
import { useDataStore } from '@/stores'

enum PlaylistPrivacy {
  PUBLIC = 0,
  PRIVATE = 1,
  FOLLOWER_ONLY = 2,
}

const emit = defineEmits<{ close: [] }>()

// 表单引用
const formRef = ref<FormInst | null>(null)
const loading = ref(false)

// 表单数据
const formData = ref<Api.Playlist.CreatePlaylistParams>({
  name: '',
  description: '',
  privacy: PlaylistPrivacy.PUBLIC,
})

// 表单验证规则
const formRules: FormRules = {
  name: [
    { required: true, message: '歌单名称不能为空', trigger: 'blur' },
    { min: 1, max: 50, message: '歌单名称长度为1-50字符', trigger: 'blur' },
  ],
  description: [{ max: 200, message: '描述不能超过200字符', trigger: 'blur' }],
}

// 新建歌单
const toCreatePlaylist = useDebounceFn(async (e: MouseEvent) => {
  e.preventDefault()
  if (loading.value) return

  loading.value = true

  try {
    // 表单验证
    await formRef.value?.validate()

    // 调用 API
    const result = await fetchCreatePlaylist(formData.value)
    if (!result.error) {
      showMessage('success', '歌单新建成功')
      // 刷新菜单中的用户歌单列表
      useDataStore().loadUserCreatedPlaylists()
      emit('close') // 关闭窗口
    }
  } catch (error) {
    console.error('创建歌单失败:', error)
  } finally {
    loading.value = false
  }
}, 300)
</script>

<template>
  <div class="create-playlist">
    <n-form ref="formRef" :model="formData" :rules="formRules">
      <n-form-item label="歌单名称" path="name">
        <n-input v-model:value="formData.name" placeholder="请输入歌单名称" />
      </n-form-item>

      <n-form-item label="歌单描述" path="description">
        <n-input
          v-model:value="formData.description"
          type="textarea"
          placeholder="请输入歌单描述（选填）"
          :autosize="{ minRows: 2, maxRows: 4 }"
        />
      </n-form-item>

      <n-form-item label="隐私设置" path="privacy">
        <n-radio-group v-model:value="formData.privacy">
          <n-radio :value="PlaylistPrivacy.PUBLIC"> 公开 </n-radio>
          <n-radio :value="PlaylistPrivacy.PRIVATE"> 仅自己可见 </n-radio>
          <n-radio :value="PlaylistPrivacy.FOLLOWER_ONLY"> 仅粉丝可见 </n-radio>
        </n-radio-group>
      </n-form-item>

      <n-button
        class="create"
        type="primary"
        @click="toCreatePlaylist"
        :loading="loading"
      >
        新建
      </n-button>
    </n-form>
  </div>
</template>

<style scoped lang="scss">
.create-playlist {
  .n-form {
    margin-top: 12px;
  }

  .create {
    width: 100%;
    margin-top: 16px;
  }
}
</style>
