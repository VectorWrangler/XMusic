declare namespace Api {


  namespace Playlist {

    enum PlaylistPrivacy {
      /** 公开 */
      PUBLIC = 0,
      /** 仅自己可见 */
      PRIVATE = 1,
      /** 仅粉丝可见 */
      FOLLOWER_ONLY = 2,
    }

    // 歌单创建参数
    interface CreatePlaylistParams {
      name: string;
      description?: string;
      privacy: Api.Playlist.PlaylistPrivacy;
    }
  }
}