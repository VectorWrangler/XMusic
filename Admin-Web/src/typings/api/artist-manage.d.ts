declare namespace Api {
  namespace ArtistManage {
    /** 艺人实体 */
    interface Artist {
      id: number;
      name: string;
      avatarUrl: string | null;
      intro: string | null;
      createTime: string;
    }

    /** 艺人查询参数 */
    type ArtistSearchParams = CommonType.RecordNullable<
      { name?: string | null } & Common.CommonSearchParams
    >;

    /** 艺人列表响应 */
    type ArtistList = Common.PaginatingQueryRecord<Artist>;

    /** 创建艺人请求 */
    interface ArtistCreateRequest {
      name: string;
      avatarUrl?: string | null;
      intro?: string | null;
    }

    /** 更新艺人请求 */
    interface ArtistUpdateRequest {
      name?: string | null;
      avatarUrl?: string | null;
      intro?: string | null;
    }
  }
}
