<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';
import { $t } from '@/locales';
import { jsonClone } from '~/packages/utils';
import { fetchCreateSong, fetchUpdateSong, fetchSearchArtists, fetchSearchAlbums } from '@/service/api/song-manage';
import { fetchGetUploadUrl, fetchVerifyUpload } from '@/service/api/upload';

defineOptions({ name: 'SongOperateDrawer' });

interface Props {
  operateType: NaiveUI.TableOperateType;
  rowData?: Api.SongManage.Song | null;
}
const props = defineProps<Props>();
const emit = defineEmits<{ (e: 'submitted'): void }>();

const visible = defineModel<boolean>('visible', { default: false });

const { formRef, validate, restoreValidation } = useNaiveForm();
const { defaultRequiredRule } = useFormRules();

const title = computed(() =>
  props.operateType === 'edit' ? $t('page.song.editSong') : $t('page.song.addSong')
);

// --- 表单模型 ---
interface Model {
  name: string;
  artistIds: number[];
  albumId: number | null;
  audioKey: string;
  fileSize: number | null;
  duration: number | null;
  lyricKey: string | null;
  lyricText: string | null;
  lyricFormat: string;
  mv: number | null;
}
const model = ref<Model>({
  name: '', artistIds: [], albumId: null,
  audioKey: '', fileSize: null, duration: null,
  lyricKey: null, lyricText: null, lyricFormat: 'lrc', mv: null
});

const rules = computed(() => ({
  name: defaultRequiredRule,
  audioKey: defaultRequiredRule
}));

// --- 艺人/专辑远程搜索 ---
const artistOptions = ref<CommonType.Option<number>[]>([]);
const albumOptions = ref<CommonType.Option<number>[]>([]);

async function initArtistOptions(ids: number[]) {
  if (!ids.length) return;
  const { data } = await fetchSearchArtists('', 50);
  if (data?.records) {
    artistOptions.value = data.records
      .filter(a => ids.includes(a.id))
      .map(a => ({ label: a.name, value: a.id }));
  }
}

async function initAlbumOptions(id: number) {
  const { data } = await fetchSearchAlbums('', 50);
  if (data?.records) {
    albumOptions.value = data.records
      .filter(a => a.id === id)
      .map(a => ({ label: a.name, value: a.id }));
  }
}

async function handleSearchArtists(query: string) {
  if (!query) return;
  const { data } = await fetchSearchArtists(query, 20);
  artistOptions.value = (data?.records || []).map(a => ({ label: a.name, value: a.id }));
}

async function handleSearchAlbums(query: string) {
  if (!query) return;
  const { data } = await fetchSearchAlbums(query, 20);
  albumOptions.value = (data?.records || []).map(a => ({ label: a.name, value: a.id }));
}

// --- 音频上传 ---
const audioUploading = ref(false);
const audioProgress = ref(0);
const audioPreviewUrl = ref<string | null>(null);

function parseDuration(file: File): Promise<number> {
  return new Promise((resolve, reject) => {
    const audio = new Audio();
    const url = URL.createObjectURL(file);
    audio.addEventListener('loadedmetadata', () => {
      URL.revokeObjectURL(url);
      resolve(Math.round(audio.duration * 1000));
    });
    audio.addEventListener('error', () => { URL.revokeObjectURL(url); reject(new Error('无法解析时长')); });
    audio.src = url;
  });
}

function uploadToS3(file: File, uploadUrl: string, onProgress: (p: number) => void): Promise<void> {
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.upload.addEventListener('progress', e => {
      if (e.lengthComputable) onProgress(Math.round((e.loaded / e.total) * 100));
    });
    xhr.addEventListener('load', () => xhr.status === 200 ? resolve() : reject(new Error(`上传失败: ${xhr.status}`)));
    xhr.addEventListener('error', () => reject(new Error('网络错误')));
    xhr.open('PUT', uploadUrl);
    xhr.setRequestHeader('Content-Type', file.type);
    xhr.send(file);
  });
}

async function handleAudioUpload(data: { file: File; fileList: File[] }): Promise<boolean> {
  const file = data?.file;
  if (!file) return false;
  if (!file.type.startsWith('audio/')) { window.$message?.error('请选择音频文件'); return false; }
  if (file.size > 200 * 1024 * 1024) { window.$message?.error('文件不能超过200MB'); return false; }

  audioUploading.value = true; audioProgress.value = 0;
  try {
    const filename = encodeURIComponent(file.name);
    const { data: uploadData } = await fetchGetUploadUrl(filename, 'audio');
    if (!uploadData) throw new Error('获取上传地址失败');

    await uploadToS3(file, uploadData.uploadUrl, p => { audioProgress.value = p; });
    await fetchVerifyUpload(uploadData.fileKey);

    const duration = await parseDuration(file);
    model.value.audioKey = uploadData.fileKey;
    model.value.fileSize = Math.round(file.size / 1024);
    model.value.duration = duration;
    // 本地预览用 blob
    audioPreviewUrl.value = URL.createObjectURL(file);

    window.$message?.success('音频上传成功');
  } catch (e: any) {
    window.$message?.error(e.message || '上传失败');
    removeAudio();
  } finally {
    audioUploading.value = false; audioProgress.value = 0;
  }
  return false;
}

function removeAudio() {
  if (audioPreviewUrl.value) URL.revokeObjectURL(audioPreviewUrl.value);
  model.value.audioKey = '';
  model.value.fileSize = null;
  model.value.duration = null;
  audioPreviewUrl.value = null;
}

// --- 歌词上传 ---
const lyricUploading = ref(false);
const lyricProgress = ref(0);

function detectFormat(name: string): string {
  const l = name.toLowerCase();
  if (l.endsWith('.lrc')) return 'lrc';
  if (l.endsWith('.yrc')) return 'yrc';
  if (l.endsWith('.ttml')) return 'ttml';
  return 'txt';
}

async function handleLyricUpload(data: { file: File; fileList: File[] }): Promise<boolean> {
  const file = data?.file;
  if (!file) return false;
  if (file.size > 5 * 1024 * 1024) { window.$message?.error('歌词文件不能超过5MB'); return false; }

  lyricUploading.value = true; lyricProgress.value = 0;
  try {
    const filename = encodeURIComponent(file.name);
    const { data: uploadData } = await fetchGetUploadUrl(filename, 'lyric');
    if (!uploadData) throw new Error('获取上传地址失败');

    await uploadToS3(file, uploadData.uploadUrl, p => { lyricProgress.value = p; });
    await fetchVerifyUpload(uploadData.fileKey);

    const text = await file.text();
    model.value.lyricKey = uploadData.fileKey;
    model.value.lyricText = text;
    model.value.lyricFormat = detectFormat(file.name);
    window.$message?.success('歌词上传成功');
  } catch (e: any) {
    window.$message?.error(e.message || '上传失败');
    removeLyric();
  } finally {
    lyricUploading.value = false; lyricProgress.value = 0;
  }
  return false;
}

function removeLyric() {
  model.value.lyricKey = null;
  model.value.lyricText = null;
}

// --- 初始化 ---
function handleInitModel() {
  model.value = {
    name: '', artistIds: [], albumId: null,
    audioKey: '', fileSize: null, duration: null,
    lyricKey: null, lyricText: null, lyricFormat: 'lrc', mv: null
  };
  audioPreviewUrl.value = null;
  artistOptions.value = [];
  albumOptions.value = [];

  if (props.operateType === 'edit' && props.rowData) {
    const r = props.rowData;
    model.value.name = r.name;
    model.value.artistIds = r.artists?.map(a => a.id) || [];
    model.value.albumId = r.albumId;
    model.value.audioKey = r.audioKey;
    model.value.fileSize = r.fileSize;
    model.value.duration = r.duration;
    model.value.mv = r.mv;
    // 编辑时用后端返回的 URL
    if (r.audioUrl) audioPreviewUrl.value = r.audioUrl;
  }
}

async function handleSubmit() {
  await validate();

  const data = {
    name: model.value.name,
    albumId: model.value.albumId,
    audioKey: model.value.audioKey,
    fileSize: model.value.fileSize ?? undefined,
    duration: model.value.duration ?? undefined,
    lyricKey: model.value.lyricKey,
    lyricFormat: model.value.lyricFormat,
    lyricText: model.value.lyricText,
    mv: model.value.mv ?? undefined,
    artistIds: model.value.artistIds.length ? model.value.artistIds : undefined
  };

  if (props.operateType === 'edit' && props.rowData?.id) {
    await fetchUpdateSong(props.rowData.id, data);
    window.$message?.success($t('common.updateSuccess'));
  } else {
    await fetchCreateSong(data as Api.SongManage.SongCreateRequest);
    window.$message?.success($t('common.addSuccess'));
  }

  visible.value = false;
  emit('submitted');
}

watch(visible, () => {
  if (visible.value) { handleInitModel(); restoreValidation(); }
});
</script>

<template>
  <NDrawer v-model:show="visible" display-directive="show" width="560">
    <NDrawerContent :title="title" :native-scrollbar="false" closable>
      <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" label-width="100">
        <!-- 歌曲名称 -->
        <NFormItem :label="$t('page.song.songName')" path="name">
          <NInput v-model:value="model.name" :placeholder="$t('page.song.form.songName')" />
        </NFormItem>

        <!-- 艺人 -->
        <NFormItem :label="$t('page.song.artistName')" path="artistIds">
          <NSelect
            v-model:value="model.artistIds"
            multiple filterable remote :remote-method="handleSearchArtists"
            :options="artistOptions" :placeholder="$t('page.song.form.searchArtists')"
          />
        </NFormItem>

        <!-- 专辑 -->
        <NFormItem :label="$t('page.song.albumName')" path="albumId">
          <NSelect
            v-model:value="model.albumId"
            filterable remote :remote-method="handleSearchAlbums"
            :options="albumOptions" :placeholder="$t('page.song.form.searchAlbums')"
            clearable
          />
        </NFormItem>

        <!-- 音频上传 -->
        <NFormItem :label="$t('page.song.audioFile')" path="audioKey" required>
          <div class="upload-area">
            <NUpload v-if="!model.audioKey" accept="audio/*" :max="1" :show-file-list="false" :disabled="audioUploading" :before-upload="handleAudioUpload">
              <NButton :loading="audioUploading">{{ audioUploading ? $t('page.song.uploading') : $t('page.song.form.selectAudio') }}</NButton>
            </NUpload>
            <NProgress v-if="audioUploading" type="line" :percentage="audioProgress" style="width:200px;margin-top:8px" />
            <div v-if="model.audioKey && !audioUploading" class="uploaded-info">
              <NTag type="success" closable @close="removeAudio">{{ $t('page.song.uploaded') }}</NTag>
              <div class="file-detail">
                <span v-if="model.fileSize">{{ (model.fileSize / 1024).toFixed(1) }} MB</span>
                <span v-if="model.duration">{{ Math.floor(model.duration / 1000) }}s</span>
              </div>
            </div>
          </div>
        </NFormItem>

        <!-- 音频预览 -->
        <NFormItem v-if="audioPreviewUrl" :label="$t('page.song.preview')">
          <audio :src="audioPreviewUrl" controls class="w-full" style="max-width:100%">
            {{ $t('page.song.browserNoSupport') }}
          </audio>
        </NFormItem>

        <!-- 歌词上传 -->
        <NFormItem :label="$t('page.song.lyricFile')">
          <div class="upload-area">
            <NUpload v-if="!model.lyricKey" accept=".lrc,.yrc,.ttml,.txt" :max="1" :show-file-list="false" :disabled="lyricUploading" :before-upload="handleLyricUpload">
              <NButton :loading="lyricUploading">{{ lyricUploading ? $t('page.song.uploading') : $t('page.song.form.selectLyric') }}</NButton>
            </NUpload>
            <NProgress v-if="lyricUploading" type="line" :percentage="lyricProgress" style="width:200px;margin-top:8px" />
            <div v-if="model.lyricKey && !lyricUploading" class="uploaded-info">
              <NTag type="success" closable @close="removeLyric">
                {{ $t('page.song.lyricUploaded') }} ({{ model.lyricFormat?.toUpperCase() }})
              </NTag>
            </div>
          </div>
        </NFormItem>

        <!-- 歌词预览 -->
        <NFormItem v-if="model.lyricText" :label="$t('page.song.lyricText')">
          <NInput v-model:value="model.lyricText" type="textarea" :rows="8" readonly />
        </NFormItem>

        <!-- MV ID -->
        <NFormItem :label="$t('page.song.mv')">
          <NInputNumber v-model:value="model.mv" :min="0" :placeholder="$t('page.song.form.mvId')" style="width:100%" />
        </NFormItem>
      </NForm>

      <template #footer>
        <NSpace :size="16">
          <NButton @click="visible = false">{{ $t('common.cancel') }}</NButton>
          <NButton type="primary" :loading="audioUploading || lyricUploading" :disabled="audioUploading || lyricUploading" @click="handleSubmit">{{ $t('common.confirm') }}</NButton>
        </NSpace>
      </template>
    </NDrawerContent>
  </NDrawer>
</template>

<style scoped>
.upload-area { width: 100%; }
.uploaded-info { margin-top: 8px; }
.file-detail { margin-top: 4px; font-size: 12px; color: #666; display: flex; gap: 12px; }
</style>
