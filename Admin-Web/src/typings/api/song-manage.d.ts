declare namespace Api {
  namespace SongManage {
    /** 艺人简单信息 */
    interface ArtistSimple {
      id: number;
      name: string;
      avatarUrl: string | null;
    }

    /** 专辑简单信息 */
    interface AlbumSimple {
      id: number;
      name: string;
      coverUrl: string | null;
    }

    /** 歌曲实体 */
    interface Song {
      id: number;
      name: string;
      albumId: number | null;
      albumName: string | null;
      artists: ArtistSimple[] | null;
      audioKey: string;
      audioUrl: string | null;
      fileSize: number | null;
      duration: number | null;
      mv: number | null;
      playCount: number;
      createTime: string;
      updateTime: string;
    }

    /** 歌曲查询参数 */
    type SongSearchParams = CommonType.RecordNullable<
      { name?: string | null; artistId?: number | null; albumId?: number | null; keyword?: string | null } & Common.CommonSearchParams
    >;

    /** 歌曲列表响应 */
    type SongList = Common.PaginatingQueryRecord<Song>;

    /** 创建歌曲请求 */
    interface SongCreateRequest {
      name: string;
      albumId?: number | null;
      audioKey: string;
      fileSize?: number | null;
      duration?: number | null;
      lyricKey?: string | null;
      lyricFormat?: string | null;
      lyricText?: string | null;
      mv?: number | null;
      artistIds?: number[] | null;
    }

    /** 更新歌曲请求 */
    interface SongUpdateRequest {
      name?: string | null;
      albumId?: number | null;
      audioKey?: string | null;
      fileSize?: number | null;
      duration?: number | null;
      lyricKey?: string | null;
      lyricFormat?: string | null;
      lyricText?: string | null;
      mv?: number | null;
      artistIds?: number[] | null;
    }

    /** 艺人列表（分页） */
    type ArtistList = Common.PaginatingQueryRecord<ArtistSimple>;

    /** 专辑列表（分页） */
    type AlbumList = Common.PaginatingQueryRecord<AlbumSimple>;

    /** 文件上传URL响应 */
    interface FileUploadUrlResponse {
      fileKey: string;
      uploadUrl: string;
      accessUrl: string;
      expiresIn: number;
    }

    /** 文件验证响应 */
    interface FileVerifyResponse {
      exists: boolean;
      fileSize: number;
      contentType: string;
      lastModified: string;
    }
  }
}
