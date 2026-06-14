declare namespace Api {
  namespace SongTag {
    interface Tag {
      id: number;
      tag: string;
      name: string;
      description: string;
      songLimit: number;
      enabled: boolean;
      createTime: number;
      updateTime: number;
      seedSongIds: number[];
    }

    interface CreateRequest {
      tag: string;
      name: string;
      description?: string;
      songLimit?: number;
      enabled?: boolean;
      seedSongIds?: number[];
    }

    interface UpdateRequest {
      name?: string;
      description?: string;
      songLimit?: number;
      enabled?: boolean;
      seedSongIds?: number[];
    }
  }
}
