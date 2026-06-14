<script setup lang="ts">
import { ref, watch } from 'vue';
import { NButton, NSelect, NTag } from 'naive-ui';
import { fetchUpdateTag } from '@/service/api/song-tag';
import { fetchSearchSongs } from '@/service/api/song-manage';
import { $t } from '@/locales';

defineOptions({ name: 'SeedManageModal' });

const props = defineProps<{
  visible: boolean;
  tagData: Api.SongTag.Tag | null;
}>();

const emit = defineEmits<{ (e: 'submitted'): void }>();

const seedSongIds = ref<number[]>([]);
const songOptions = ref<CommonType.Option<number>[]>([]);
const songLoading = ref(false);

async function handleSearchSongs(query: string) {
  if (!query) { songOptions.value = []; return; }
  songLoading.value = true;
  try {
    const { data } = await fetchSearchSongs(query, 10);
    songOptions.value = (data?.records || []).map(item => ({ label: item.name, value: item.id }));
  } finally { songLoading.value = false; }
}

watch(() => props.visible, (visible) => {
  if (visible && props.tagData) seedSongIds.value = [...(props.tagData.seedSongIds || [])];
});

async function handleSave() {
  if (!props.tagData) return;
  await fetchUpdateTag(props.tagData.id, { seedSongIds: seedSongIds.value });
  window.$message?.success($t('common.addSuccess'));
  emit('submitted');
}
</script>

<template>
  <NModal :show="visible" :title="$t('page.manage.song-tag.manageSeeds')" :width="600" preset="card" @update:show="(val: boolean) => { if (!val) emit('submitted') }">
    <template v-if="tagData">
      <div class="mb-16px">
        <NTag type="info">{{ tagData.tag }}</NTag>
        <span class="ml-8px text-16px font-bold">{{ tagData.name }}</span>
      </div>
      <NForm label-placement="top">
        <NFormItem :label="$t('page.manage.song-tag.selectSeeds')">
          <NSelect
            v-model:value="seedSongIds" :options="songOptions" :loading="songLoading"
            filterable multiple remote :remote-method="handleSearchSongs"
            :placeholder="$t('page.manage.song-tag.selectSeeds')" class="w-full"
          />
        </NFormItem>
      </NForm>
      <div class="flex-center gap-8px mt-16px flex-wrap" v-if="seedSongIds.length > 0">
        <NTag v-for="id in seedSongIds" :key="id" closable @close="seedSongIds = seedSongIds.filter(i => i !== id)">{{ id }}</NTag>
      </div>
    </template>
    <template #footer>
      <NSpace justify="end">
        <NButton @click="emit('submitted')">{{ $t('common.cancel') }}</NButton>
        <NButton type="primary" @click="handleSave">{{ $t('common.confirm') }}</NButton>
      </NSpace>
    </template>
  </NModal>
</template>
