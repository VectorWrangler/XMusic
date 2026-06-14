<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { NButton, NSelect, NSwitch } from 'naive-ui';
import { useNaiveForm } from '@/hooks/common/form';
import { useFormRules } from '@/hooks/common/form';
import { fetchCreateTag, fetchUpdateTag } from '@/service/api/song-tag';
import { fetchSearchSongs } from '@/service/api/song-manage';
import { $t } from '@/locales';

defineOptions({ name: 'TagOperateDrawer' });

const props = defineProps<{
  visible: boolean;
  operateType: NaiveUI.TableOperateType;
  rowData?: Api.SongTag.Tag | null;
}>();

const emit = defineEmits<{ (e: 'update:visible', val: boolean): void; (e: 'submitted'): void }>();

const { formRef, validate, restoreValidation } = useNaiveForm();
const { defaultRequiredRule } = useFormRules();

const model = ref<Api.SongTag.CreateRequest>({
  tag: '', name: '', description: '', songLimit: 50, enabled: true, seedSongIds: []
});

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

const isEdit = computed(() => props.operateType === 'edit');
const title = computed(() => isEdit.value ? $t('page.manage.song-tag.editStyle') : $t('page.manage.song-tag.addStyle'));

watch(() => props.visible, async (visible) => {
  if (visible) {
    if (isEdit.value && props.rowData) {
      model.value = {
        tag: props.rowData.tag, name: props.rowData.name, description: props.rowData.description,
        songLimit: props.rowData.songLimit, enabled: props.rowData.enabled,
        seedSongIds: [...(props.rowData.seedSongIds || [])]
      };
    } else {
      model.value = { tag: '', name: '', description: '', songLimit: 50, enabled: true, seedSongIds: [] };
    }
    await restoreValidation();
  }
});

async function handleSubmit() {
  await validate();
  if (isEdit.value && props.rowData) {
    await fetchUpdateTag(props.rowData.id, model.value);
  } else {
    await fetchCreateTag(model.value);
  }
  window.$message?.success($t('common.addSuccess'));
  emit('update:visible', false);
  emit('submitted');
}
</script>

<template>
  <NDrawer :show="visible" :width="520" @update:show="(val: boolean) => emit('update:visible', val)">
    <NDrawerContent :title="title" closable>
      <NForm ref="formRef" :model="model" label-placement="left" :label-width="100">
        <NFormItem :label="$t('page.manage.song-tag.tag')" path="tag" :rule="defaultRequiredRule">
          <NInput v-model:value="model.tag" :placeholder="$t('page.manage.song-tag.tag')" :disabled="isEdit" />
        </NFormItem>
        <NFormItem :label="$t('page.manage.song-tag.styleName')" path="name" :rule="defaultRequiredRule">
          <NInput v-model:value="model.name" :placeholder="$t('page.manage.song-tag.styleName')" />
        </NFormItem>
        <NFormItem :label="$t('page.manage.song-tag.description')" path="description">
          <NInput v-model:value="model.description" type="textarea" :placeholder="$t('page.manage.song-tag.description')" />
        </NFormItem>
        <NFormItem :label="$t('page.manage.song-tag.styleLimit')" path="songLimit">
          <NInputNumber v-model:value="model.songLimit" :min="1" :max="200" class="w-full" />
        </NFormItem>
        <NFormItem :label="$t('page.manage.song-tag.enabled')" path="enabled">
          <NSwitch v-model:value="model.enabled" />
        </NFormItem>
        <NFormItem :label="$t('page.manage.song-tag.seedSongs')" path="seedSongIds">
          <NSelect
            v-model:value="model.seedSongIds" :options="songOptions" :loading="songLoading"
            filterable multiple remote :remote-method="handleSearchSongs"
            :placeholder="$t('page.manage.song-tag.selectSeeds')" class="w-full"
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="emit('update:visible', false)">{{ $t('common.cancel') }}</NButton>
          <NButton type="primary" @click="handleSubmit">{{ $t('common.confirm') }}</NButton>
        </NSpace>
      </template>
    </NDrawerContent>
  </NDrawer>
</template>
