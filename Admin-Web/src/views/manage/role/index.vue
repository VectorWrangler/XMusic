<script setup lang="tsx">
import { computed, ref, watch } from 'vue';
import { NButton, NInput, NPopconfirm, NTag } from 'naive-ui';
import { useNaiveTable } from '@/hooks/common/table';
import {
  fetchGetAllRoles,
  fetchCreateRole,
  fetchUpdateRole,
  fetchDeleteRole
} from '@/service/api/system-manage';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';

const appStore = useAppStore();

const { columns, columnChecks, data, getData, loading } = useNaiveTable({
  api: () => fetchGetAllRoles(),
  transform: response => {
    const { data: list, error } = response;
    return error ? [] : list;
  },
  columns: () => [
    {
      key: 'index',
      title: $t('common.index'),
      align: 'center',
      width: 64,
      render: (_row: Api.SystemManage.AllRole, index: number) => index + 1
    },
    {
      key: 'name',
      title: $t('page.manage.role.roleName'),
      align: 'center',
      minWidth: 120
    },
    {
      key: 'code',
      title: $t('page.manage.role.roleCode'),
      align: 'center',
      minWidth: 120,
      render: (row: Api.SystemManage.AllRole) => {
        return <NTag type="info">{row.code}</NTag>;
      }
    },
    {
      key: 'operate',
      title: $t('common.operate'),
      align: 'center',
      width: 160,
      render: row => (
        <div class="flex-center gap-8px">
          <NButton type="primary" ghost size="small" onClick={() => handleEdit(row)}>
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

// --- 新增/编辑抽屉 ---
const drawerVisible = ref(false);
const editingRole = ref<Api.SystemManage.AllRole | null>(null);

const { formRef, validate, restoreValidation } = useNaiveForm();
const { defaultRequiredRule } = useFormRules();

const model = ref({ name: '', code: '' });

const isEdit = computed(() => editingRole.value !== null);

function handleAdd() {
  editingRole.value = null;
  model.value = { name: '', code: '' };
  drawerVisible.value = true;
}

function handleEdit(row: Api.SystemManage.AllRole) {
  editingRole.value = row;
  model.value = { name: row.name, code: row.code };
  drawerVisible.value = true;
}

async function handleDelete(id: number) {
  await fetchDeleteRole(id);
  window.$message?.success($t('common.deleteSuccess'));
  await getData();
}

async function handleSubmit() {
  await validate();

  if (isEdit.value && editingRole.value) {
    await fetchUpdateRole(editingRole.value.id, { name: model.value.name });
    window.$message?.success($t('common.updateSuccess'));
  } else {
    await fetchCreateRole({ name: model.value.name, code: model.value.code });
    window.$message?.success($t('common.addSuccess'));
  }

  drawerVisible.value = false;
  await getData();
}

watch(drawerVisible, () => {
  if (drawerVisible.value) {
    restoreValidation();
  }
});
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-4 overflow-hidden lt-sm:overflow-auto">
    <NCard :title="$t('page.manage.role.title')" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks"
          disabled-delete
          :loading="loading"
          @add="handleAdd"
          @refresh="getData"
        />
      </template>
      <NDataTable
        :columns="columns"
        :data="data"
        size="small"
        :flex-height="!appStore.isMobile"
        :scroll-x="scrollX"
        :loading="loading"
        remote
        :row-key="row => row.id"
        class="sm:h-full"
      />
    </NCard>

    <!-- 新增/编辑抽屉 -->
    <NDrawer v-model:show="drawerVisible" display-directive="show" width="360">
      <NDrawerContent
        :title="isEdit ? $t('common.edit') : $t('common.add')"
        :native-scrollbar="false"
        closable
      >
        <NForm ref="formRef" :model="model">
          <NFormItem :label="$t('page.manage.role.roleName')" path="name" :rule="defaultRequiredRule">
            <NInput v-model:value="model.name" />
          </NFormItem>
          <NFormItem
            v-if="!isEdit"
            :label="$t('page.manage.role.roleCode')"
            path="code"
            :rule="defaultRequiredRule"
          >
            <NInput v-model:value="model.code" />
          </NFormItem>
        </NForm>
        <template #footer>
          <NSpace :size="16">
            <NButton @click="drawerVisible = false">{{ $t('common.cancel') }}</NButton>
            <NButton type="primary" @click="handleSubmit">
              {{ $t('common.confirm') }}
            </NButton>
          </NSpace>
        </template>
      </NDrawerContent>
    </NDrawer>
  </div>
</template>

<style scoped></style>
