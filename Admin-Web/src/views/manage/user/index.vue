<script setup lang="tsx">
import { computed, ref } from 'vue';
import { NButton, NPopconfirm, NTag } from 'naive-ui';
import { defaultTransform, useNaivePaginatedTable, useTableOperate } from '@/hooks/common/table';
import { fetchBatchDeleteUsers, fetchDeleteUser, fetchGetUserList } from '@/service/api/system-manage';
import { $t } from '@/locales';
import { userStatusRecord, userRoleRecord } from '@/constants/business';
import { useAppStore } from '@/store/modules/app';
import UserSearch from './modules/user-search.vue';
import UserOperateDrawer from './modules/user-operate-drawer.vue';

const appStore = useAppStore();

const searchParams = ref<Api.SystemManage.UserSearchParams>({
  current: 1,
  size: 10,
  status: null,
  username: null,
  nickname: null,
  email: null
});

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useNaivePaginatedTable({
  api: () => fetchGetUserList(searchParams.value),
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
      render: (_row: Api.SystemManage.User, index: number) => index + 1
    },
    {
      key: 'username',
      title: $t('page.manage.user.userName'),
      align: 'center',
      minWidth: 120
    },
    {
      key: 'nickname',
      title: $t('page.manage.user.nickName'),
      align: 'center',
      minWidth: 120
    },
    {
      key: 'email',
      title: $t('page.manage.user.userEmail'),
      align: 'center',
      minWidth: 200
    },
    {
      key: 'status',
      title: $t('page.manage.user.userStatus'),
      align: 'center',
      width: 100,
      render: (row: Api.SystemManage.User) => {
        if (!row.status) return null;

        const tagMap: Record<Api.SystemManage.UserStatus, NaiveUI.ThemeColor> = {
          normal: 'success',
          disabled: 'default',
          banned: 'error',
          cancelled: 'warning'
        };

        return <NTag type={tagMap[row.status]}>{$t(userStatusRecord[row.status])}</NTag>;
      }
    },
    {
      key: 'roleCodes',
      title: $t('page.manage.user.userRole'),
      align: 'center',
      minWidth: 150,
      render: (row: Api.SystemManage.User) => {
        if (!row.roleCodes || row.roleCodes.length === 0) return null;

        return (
          <div class="flex-center gap-4px flex-wrap">
            {row.roleCodes.map(roleCode => (
              <NTag size="small" type="info">
                {$t(userRoleRecord[roleCode])}
              </NTag>
            ))}
          </div>
        );
      }
    },
    {
      key: 'registerTime',
      title: $t('page.manage.user.registerTime'),
      align: 'center',
      width: 180,
      render: (row: Api.SystemManage.User) => {
        return row.registerTime ? new Date(row.registerTime).toLocaleString() : null;
      }
    },
    {
      key: 'lastLoginTime',
      title: $t('page.manage.user.lastLoginTime'),
      align: 'center',
      width: 180,
      render: (row: Api.SystemManage.User) => {
        return row.lastLoginTime ? new Date(row.lastLoginTime).toLocaleString() : null;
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
  editingData,
  handleEdit,
  checkedRowKeys,
  onBatchDeleted,
  onDeleted
} = useTableOperate(data, 'id', getData);

async function handleBatchDelete() {
  const numericKeys = checkedRowKeys.value.map(Number);
  await fetchBatchDeleteUsers(numericKeys);
  onBatchDeleted();
}

async function handleDelete(id: number) {
  await fetchDeleteUser(id);
  onDeleted();
}

function edit(id: number) {
  handleEdit(id);
}
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-4 overflow-hidden lt-sm:overflow-auto">
    <UserSearch v-model:model="searchParams" @search="getData" />
    <NCard :title="$t('page.manage.user.title')" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks"
          :disabled-delete="checkedRowKeys.length === 0"
          :loading="loading"
          @delete="handleBatchDelete"
          @refresh="getData"
        >
          <template #default>
            <NPopconfirm @positive-click="handleBatchDelete">
              <template #trigger>
                <NButton size="small" ghost type="error" :disabled="checkedRowKeys.length === 0">
                  <template #icon>
                    <icon-ic-round-delete class="text-icon" />
                  </template>
                  {{ $t('common.batchDelete') }}
                </NButton>
              </template>
              {{ $t('common.confirmDelete') }}
            </NPopconfirm>
          </template>
        </TableHeaderOperation>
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
      <UserOperateDrawer
        v-model:visible="drawerVisible"
        :row-data="editingData"
        @submitted="getDataByPage"
      />
    </NCard>
  </div>
</template>

<style scoped></style>
