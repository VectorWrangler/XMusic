<script setup lang="tsx">
import { computed, ref } from 'vue';
import { NButton, NPopconfirm, NTag } from 'naive-ui';
import { defaultTransform, useNaivePaginatedTable, useTableOperate } from '@/hooks/common/table';
import { fetchGetSongList, fetchDeleteSong, fetchBatchDeleteSongs } from '@/service/api/song-manage';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';
import SongSearch from './modules/song-search.vue';
import SongOperateDrawer from './modules/song-operate-drawer.vue';

const appStore = useAppStore();

const searchParams = ref<Api.SongManage.SongSearchParams>({
  current: 1, size: 10,
  name: null, artistId: null, albumId: null, keyword: null
});

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useNaivePaginatedTable({
  api: () => fetchGetSongList(searchParams.value),
  transform: response => defaultTransform(response),
  onPaginationParamsChange: params => {
    searchParams.value.current = params.page;
    searchParams.value.size = params.pageSize;
  },
  columns: () => [
    { type: 'selection', align: 'center', width: 48 },
    { key: 'index', title: $t('common.index'), align: 'center', width: 64,
      render: (_row: Api.SongManage.Song, index: number) => index + 1 },
    { key: 'name', title: $t('page.song.songName'), align: 'center', minWidth: 150 },
    { key: 'artists', title: $t('page.song.artistName'), align: 'center', minWidth: 150,
      render: (row: Api.SongManage.Song) => {
        if (!row.artists?.length) return null;
        return <div class="flex-center gap-4px flex-wrap">
          {row.artists.map(a => <NTag size="small" type="info">{a.name}</NTag>)}
        </div>;
      }},
    { key: 'albumName', title: $t('page.song.albumName'), align: 'center', minWidth: 120,
      render: (row: Api.SongManage.Song) => row.albumName || '-' },
    { key: 'duration', title: $t('page.song.duration'), align: 'center', width: 80,
      render: (row: Api.SongManage.Song) => {
        if (!row.duration) return '-';
        const m = Math.floor(row.duration / 60000);
        const s = Math.floor((row.duration % 60000) / 1000);
        return `${m}:${String(s).padStart(2, '0')}`;
      }},
    { key: 'fileSize', title: $t('page.song.fileSize'), align: 'center', width: 90,
      render: (row: Api.SongManage.Song) => row.fileSize ? `${(row.fileSize / 1024).toFixed(1)} MB` : '-' },
    { key: 'playCount', title: $t('page.song.playCount'), align: 'center', width: 80 },
    { key: 'createTime', title: $t('page.song.createTime'), align: 'center', width: 180,
      render: (row: Api.SongManage.Song) => row.createTime ? new Date(row.createTime).toLocaleString() : '-' },
    { key: 'operate', title: $t('common.operate'), align: 'center', width: 140,
      render: row => (
        <div class="flex-center gap-8px">
          <NButton type="primary" ghost size="small" onClick={() => edit(row.id)}>{$t('common.edit')}</NButton>
          <NPopconfirm onPositiveClick={() => handleDelete(row.id)}>
            {{ default: () => $t('common.confirmDelete'), trigger: () => <NButton type="error" ghost size="small">{$t('common.delete')}</NButton> }}
          </NPopconfirm>
        </div>
      )}
  ]
});

const scrollX = computed(() => {
  let total = 0;
  columns.value.forEach(col => { const w = col.width || col.minWidth || 120; total += typeof w === 'string' ? parseInt(w, 10) : w; });
  return total + 32;
});

const { drawerVisible, operateType, editingData, handleAdd, handleEdit, checkedRowKeys, onBatchDeleted, onDeleted } = useTableOperate(data, 'id', getData);

async function handleBatchDelete() {
  await fetchBatchDeleteSongs(checkedRowKeys.value.map(Number));
  onBatchDeleted();
}

async function handleDelete(id: number) {
  await fetchDeleteSong(id);
  onDeleted();
}

function edit(id: number) { handleEdit(id); }
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-4 overflow-hidden lt-sm:overflow-auto">
    <SongSearch v-model:model="searchParams" @search="getData" />
    <NCard :title="$t('page.song.title')" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks"
          :disabled-delete="checkedRowKeys.length === 0"
          :loading="loading"
          @add="handleAdd" @delete="handleBatchDelete" @refresh="getData"
        />
      </template>
      <NDataTable
        v-model:checked-row-keys="checkedRowKeys"
        :columns="columns" :data="data" size="small"
        :flex-height="!appStore.isMobile" :scroll-x="scrollX" :loading="loading"
        remote :row-key="row => row.id" :pagination="mobilePagination" class="sm:h-full"
      />
      <SongOperateDrawer
        v-model:visible="drawerVisible" :operate-type="operateType" :row-data="editingData"
        @submitted="getDataByPage"
      />
    </NCard>
  </div>
</template>
