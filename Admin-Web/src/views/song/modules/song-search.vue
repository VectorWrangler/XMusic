<script setup lang="ts">
import { useNaiveForm } from '@/hooks/common/form';
import { $t } from '@/locales';
import { toRaw, ref } from 'vue';
import { jsonClone } from '~/packages/utils';
import { fetchSearchArtists, fetchSearchAlbums } from '@/service/api/song-manage';

defineOptions({ name: 'SongSearch' });

const emit = defineEmits<{ (e: 'search'): void }>();

const { formRef, validate, restoreValidation } = useNaiveForm();

const model = defineModel<Api.SongManage.SongSearchParams>('model', { required: true });

const artistOptions = ref<CommonType.Option<number>[]>([]);
const albumOptions = ref<CommonType.Option<number>[]>([]);
const artistLoading = ref(false);
const albumLoading = ref(false);

async function handleSearchArtists(query: string) {
  if (!query) { artistOptions.value = []; return; }
  artistLoading.value = true;
  try {
    const { data } = await fetchSearchArtists(query, 10);
    artistOptions.value = (data?.records || []).map(item => ({ label: item.name, value: item.id }));
  } finally { artistLoading.value = false; }
}

async function handleSearchAlbums(query: string) {
  if (!query) { albumOptions.value = []; return; }
  albumLoading.value = true;
  try {
    const { data } = await fetchSearchAlbums(query, 10);
    albumOptions.value = (data?.records || []).map(item => ({ label: item.name, value: item.id }));
  } finally { albumLoading.value = false; }
}

const defaultModel = jsonClone(toRaw(model.value));

async function reset() {
  Object.assign(model.value, defaultModel);
  artistOptions.value = [];
  albumOptions.value = [];
  await restoreValidation();
}

async function search() {
  await validate();
  emit('search');
}
</script>

<template>
  <NCard :bordered="false" size="small" class="card-wrapper">
    <NCollapse>
      <NCollapseItem :title="$t('common.search')" name="song-search">
        <NForm ref="formRef" :model="model" label-placement="left" :label-width="80">
          <NGrid responsive="screen" item-responsive>
            <NFormItemGi span="24 s:12 m:6" :label="$t('page.song.songName')" path="name" class="pr-24px">
              <NInput v-model:value="model.name" :placeholder="$t('page.song.songName')" clearable />
            </NFormItemGi>
            <NFormItemGi span="24 s:12 m:6" :label="$t('page.song.artistName')" path="artistId" class="pr-24px">
              <NSelect
                v-model:value="model.artistId"
                :placeholder="$t('page.song.artistName')"
                :options="artistOptions"
                :loading="artistLoading"
                filterable remote :remote-method="handleSearchArtists"
                clearable
              />
            </NFormItemGi>
            <NFormItemGi span="24 s:12 m:6" :label="$t('page.song.albumName')" path="albumId" class="pr-24px">
              <NSelect
                v-model:value="model.albumId"
                :placeholder="$t('page.song.albumName')"
                :options="albumOptions"
                :loading="albumLoading"
                filterable remote :remote-method="handleSearchAlbums"
                clearable
              />
            </NFormItemGi>
            <NFormItemGi span="24 s:12 m:6" :label="$t('page.song.keyword')" path="keyword" class="pr-24px">
              <NInput v-model:value="model.keyword" :placeholder="$t('page.song.keyword')" clearable />
            </NFormItemGi>
            <NFormItemGi span="24" class="pr-24px">
              <NSpace class="w-full" justify="end">
                <NButton @click="reset">
                  <template #icon><icon-ic-round-refresh class="text-icon" /></template>
                  {{ $t('common.reset') }}
                </NButton>
                <NButton type="primary" ghost @click="search">
                  <template #icon><icon-ic-round-search class="text-icon" /></template>
                  {{ $t('common.search') }}
                </NButton>
              </NSpace>
            </NFormItemGi>
          </NGrid>
        </NForm>
      </NCollapseItem>
    </NCollapse>
  </NCard>
</template>
