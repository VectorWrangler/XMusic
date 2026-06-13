import { request } from '@/service/request';

/** 获取文件上传预签名URL */
export function fetchGetUploadUrl(filename: string, type: 'audio' | 'lyric' | 'cover' = 'audio') {
  return request<Api.SongManage.FileUploadUrlResponse>({
    url: `/upload/${type}`,
    method: 'POST',
    params: { filename }
  });
}

/** 验证文件是否上传成功 */
export function fetchVerifyUpload(fileKey: string) {
  return request<Api.SongManage.FileVerifyResponse>({
    url: '/upload/verify',
    method: 'POST',
    params: { fileKey }
  });
}
