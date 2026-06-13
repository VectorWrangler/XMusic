<script setup lang="tsx">
import { computed, ref, watch } from 'vue';
import { NButton, NInput, NPopconfirm } from 'naive-ui';
import { defaultTransform, useNaivePaginatedTable, useTableOperate } from '@/hooks/common/table';
import {
  fetchGetArtistList,
  fetchCreateArtist,
  fetchUpdateArtist,
  fetchDeleteArtist,
  fetchBatchDeleteArtists
} from '@/service/api/artist-manage';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';

const appStore = useAppStore();

const searchParams = ref<Api.ArtistManage.ArtistSearchParams>({
  current: 1,
  size: 10,
  name: null
});

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useNaivePaginatedTable({
  api: () => fetchGetArtistList(searchParams.value),
  transform: response => defaultTransform(response),
  onPaginationParamsChange: params => {
    searchParams.value.current = params.page;
    searchParams.value.size = params.pageSize;
  },
  columns: () => [
    {
      type: 'selection',
      align: 'center',
      width: 48
    },
    {
      key: 'index',
      title: $t('common.index'),
      align: 'center',
      width: 64,
      render: (_row: Api.ArtistManage.Artist, index: number) => index + 1
    },
    {
      key: 'name',
      title: $t('page.artist.artistName'),
      align: 'center',
      minWidth: 150
    },
    {
      key: 'intro',
      title: $t('page.artist.intro'),
      align: 'center',
      minWidth: 200,
      render: (row: Api.ArtistManage.Artist) => row.intro || '-'
    },
    {
      key: 'createTime',
      title: $t('page.artist.createTime'),
      align: 'center',
      width: 180,
      render: (row: Api.ArtistManage.Artist) => {
        return row.createTime ? new Date(row.createTime).toLocaleString() : '-';
      }
    },
    {
      key: 'operate',
      title: $t('common.operate'),
      align: 'center',
      width: 140,
      render: row => (
        <div class="flex-center gap-8px">
          <NButton type="primary" ghost size="small" onClick={() => edit(row.id)}>
            {$t('common.edit')}
          </NButton>
          <NPopconfirm onPositiveClick={() => handleDelete(row.id)}>
            {{
              default: () => $t('common.confirmDelete'),
              trigger: () => (
                <NButton type="error" ghost size="small">
                  {$t('common.delete')}
                </NButton>
              )
            }}
          </NPopconfirm>
        </div>
      )
    }
  ]
});

const scrollX = computed(() => {
  let total = 0;
  columns.value.forEach(col => {
    const width = col.width || col.minWidth || 120;
    total += typeof width === 'string' ? parseInt(width, 10) : width;
  });
  return total + 32;
});

const {
  drawerVisible,
  operateType,
  editingData,
  handleAdd,
  handleEdit,
  checkedRowKeys,
  onBatchDeleted,
  onDeleted
} = useTableOperate(data, 'id', getData);

async function handleBatchDelete() {
  const numericKeys = checkedRowKeys.value.map(Number);
  await fetchBatchDeleteArtists(numericKeys);
  onBatchDeleted();
}

async function handleDelete(id: number) {
  await fetchDeleteArtist(id);
  onDeleted();
}

function edit(id: number) {
  handleEdit(id);
}

// --- 新增/编辑抽屉 ---
const { formRef, validate, restoreValidation } = useNaiveForm();
const { defaultRequiredRule } = useFormRules();

const model = ref({ name: '', intro: '' });

function handleInitModel() {
  if (operateType.value === 'edit' && editingData.value) {
    model.value = {
      name: editingData.value.name || '',
      intro: editingData.value.intro || ''
    };
  } else {
    model.value = { name: '', intro: '' };
  }
}

async function handleSubmit() {
  await validate();

  if (operateType.value === 'edit' && editingData.value?.id) {
    await fetchUpdateArtist(editingData.value.id, model.value);
    window.$message?.success($t('common.updateSuccess'));
  } else {
    await fetchCreateArtist(model.value);
    window.$message?.success($t('common.addSuccess'));
  }

  drawerVisible.value = false;
  await getDataByPage();
}

watch(drawerVisible, () => {
  if (drawerVisible.value) {
    handleInitModel();
    restoreValidation();
  }
});
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-4 overflow-hidden lt-sm:overflow-auto">
    <NCard :bordered="false" size="small" class="card-wrapper">
      <NCollapse>
        <NCollapseItem :title="$t('common.search')" name="artist-search">
          <NForm label-placement="left" :label-width="80">
            <NGrid responsive="screen" item-responsive>
              <NFormItemGi span="24 s:12 m:6" :label="$t('page.artist.artistName')" class="pr-24px">
                <NInput v-model:value="searchParams.name" :placeholder="$t('page.artist.artistName')" clearable @keyup.enter="getData" />
              </NFormItemGi>
              <NFormItemGi span="24" class="pr-24px">
                <NSpace class="w-full" justify="end">
                  <NButton @click="searchParams.name = null; getData()">
                    <template #icon>
                      <icon-ic-round-refresh class="text-icon" />
                    </template>
                    {{ $t('common.reset') }}
                  </NButton>
                  <NButton type="primary" ghost @click="getData()">
                    <template #icon>
                      <icon-ic-round-search class="text-icon" />
                    </template>
                    {{ $t('common.search') }}
                  </NButton>
                </NSpace>
              </NFormItemGi>
            </NGrid>
          </NForm>
        </NCollapseItem>
      </NCollapse>
    </NCard>

    <NCard :title="$t('page.artist.title')" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks"
          :disabled-delete="checkedRowKeys.length === 0"
          :loading="loading"
          @add="handleAdd"
          @delete="handleBatchDelete"
          @refresh="getData"
        />
      </template>
      <NDataTable
        v-model:checked-row-keys="checkedRowKeys"
        :columns="columns"
        :data="data"
        size="small"
        :flex-height="!appStore.isMobile"
        :scroll-x="scrollX"
        :loading="loading"
        remote
        :row-key="row => row.id"
        :pagination="mobilePagination"
        class="sm:h-full"
      />
    </NCard>

    <NDrawer v-model:show="drawerVisible" display-directive="show" width="400">
      <NDrawerContent
        :title="operateType === 'edit' ? $t('page.artist.editArtist') : $t('page.artist.addArtist')"
        :native-scrollbar="false"
        closable
      >
        <NForm ref="formRef" :model="model" label-placement="left" label-width="80">
          <NFormItem :label="$t('page.artist.artistName')" path="name" :rule="defaultRequiredRule">
            <NInput v-model:value="model.name" :placeholder="$t('page.artist.artistName')" />
          </NFormItem>
          <NFormItem :label="$t('page.artist.intro')" path="intro">
            <NInput v-model:value="model.intro" type="textarea" :rows="4" :placeholder="$t('page.artist.intro')" />
          </NFormItem>
        </NForm>
        <template #footer>
          <NSpace :size="16">
            <NButton @click="drawerVisible = false">{{ $t('common.cancel') }}</NButton>
            <NButton type="primary" @click="handleSubmit">{{ $t('common.confirm') }}</NButton>
          </NSpace>
        </template>
      </NDrawerContent>
    </NDrawer>
  </div>
</template>

<style scoped></style>
