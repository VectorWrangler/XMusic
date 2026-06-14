<script setup lang="tsx">
import { computed, ref } from 'vue';
import { NButton, NPopconfirm, NSwitch, NTag } from 'naive-ui';
import { defaultTransform, useNaivePaginatedTable, useTableOperate } from '@/hooks/common/table';
import { fetchGetAllTags, fetchDeleteTag, fetchBatchDeleteTags, fetchUpdateTag } from '@/service/api/song-tag';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';
import TagOperateDrawer from './modules/tag-operate-drawer.vue';
import SeedManageModal from './modules/seed-manage-modal.vue';

const appStore = useAppStore();

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useNaivePaginatedTable({
  api: () => fetchGetAllTags().then(res => ({
    data: { records: res.data || [], current: 1, size: (res.data || []).length || 10, total: (res.data || []).length },
    error: null
  })),
  transform: response => defaultTransform(response),
  onPaginationParamsChange: () => {},
  columns: () => [
    { type: 'selection', align: 'center', width: 48 },
    { key: 'index', title: $t('common.index'), align: 'center', width: 64,
      render: (_row: Api.SongTag.Tag, index: number) => index + 1 },
    { key: 'tag', title: $t('page.manage.song-tag.tag'), align: 'center', width: 120,
      render: (row: Api.SongTag.Tag) => <NTag size="small" type="info">{row.tag}</NTag> },
    { key: 'name', title: $t('page.manage.song-tag.styleName'), align: 'center', minWidth: 120 },
    { key: 'description', title: $t('page.manage.song-tag.description'), align: 'center', minWidth: 200,
      render: (row: Api.SongTag.Tag) => row.description || '-' },
    { key: 'songLimit', title: $t('page.manage.song-tag.styleLimit'), align: 'center', width: 100 },
    { key: 'seedSongs', title: $t('page.manage.song-tag.seedSongs'), align: 'center', width: 130,
      render: (row: Api.SongTag.Tag) => (
        <NButton type="primary" ghost size="small" onClick={() => handleManageSeeds(row)}>
          {$t('page.manage.song-tag.manageSeeds')} ({row.seedSongIds?.length || 0})
        </NButton>
      )},
    { key: 'enabled', title: $t('page.manage.song-tag.enabled'), align: 'center', width: 80,
      render: (row: Api.SongTag.Tag) => (
        <NSwitch value={row.enabled} onUpdate:value={() => handleToggleEnabled(row)} />
      )},
    { key: 'operate', title: $t('common.operate'), align: 'center', width: 140,
      render: (row: Api.SongTag.Tag) => (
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

const seedManageVisible = ref(false);
const seedManageTag = ref<Api.SongTag.Tag | null>(null);

function handleManageSeeds(row: Api.SongTag.Tag) {
  seedManageTag.value = row;
  seedManageVisible.value = true;
}

async function handleBatchDelete() {
  await fetchBatchDeleteTags(checkedRowKeys.value.map(Number));
  onBatchDeleted();
}

async function handleDelete(id: number) {
  await fetchDeleteTag(id);
  onDeleted();
}

async function handleToggleEnabled(row: Api.SongTag.Tag) {
  await fetchUpdateTag(row.id, { enabled: !row.enabled });
  await getData();
}

function edit(id: number) { handleEdit(id); }
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-4 overflow-hidden lt-sm:overflow-auto">
    <NCard :title="$t('page.manage.song-tag.title')" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks" :disabled-delete="checkedRowKeys.length === 0" :loading="loading"
          @add="handleAdd" @delete="handleBatchDelete" @refresh="getData"
        />
      </template>
      <NDataTable
        v-model:checked-row-keys="checkedRowKeys" :columns="columns" :data="data" size="small"
        :flex-height="!appStore.isMobile" :scroll-x="scrollX" :loading="loading"
        remote :row-key="row => row.id" :pagination="mobilePagination" class="sm:h-full"
      />
      <TagOperateDrawer
        v-model:visible="drawerVisible" :operate-type="operateType" :row-data="editingData"
        @submitted="getDataByPage"
      />
      <SeedManageModal
        v-model:visible="seedManageVisible" :tag-data="seedManageTag"
        @submitted="getData"
      />
    </NCard>
  </div>
</template>
