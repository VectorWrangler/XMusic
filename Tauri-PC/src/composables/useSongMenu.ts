import type { SongType } from "@/typings/main"
import type { DropdownOption } from "naive-ui"
import SvgIcon from "@/components/global/SvgIcon.vue"
import { showMessage } from "@/utils/appEvents"
import { useAudioManager } from "@/service/audio-player/AudioManager"

/** 渲染 Naive UI 图标 */
const icon = (name: string, size = 18) => () => h(SvgIcon, { name, size })

/** 未实现的功能占位 */
const todo = (label: string) => {
  showMessage("info", `${label} — 敬请期待`)
}

/** 歌曲右键菜单 */
export const useSongMenu = () => {
  const router = useRouter()
  const { addNextSong, replacePlaylist } = useAudioManager()

  /**
   * 生成右键菜单选项
   * @param song      当前右键的歌曲
   * @param index     在列表中的索引
   * @param playListId 所属歌单 ID（0 = 无歌单上下文）
   * @param isDailyRecommend 是否每日推荐
   * @param emit       用于向上层抛出 removeSong 事件
   */
  const getMenuOptions = (
    song: SongType,
    index: number,
    playListId: number = 0,
    isDailyRecommend: boolean = false,
    emit?: (event: "removeSong", args: any[]) => void,
  ): DropdownOption[] => {
    const hasMv = !!song?.mv && song.mv !== 0

    const options: DropdownOption[] = [
      {
        key: "play",
        label: "立即播放",
        icon: icon("Play"),
        props: {
          onClick: () => addNextSong(song, true),
        },
      },
      {
        key: "play-next",
        label: "下一首播放",
        icon: icon("PlayNext"),
        props: {
          onClick: () => addNextSong(song, false),
        },
      },
      {
        key: "playlist-add",
        label: "添加到歌单",
        icon: icon("AddList"),
        props: {
          onClick: () => todo("添加到歌单"),
        },
      },
      {
        key: "mv",
        label: "观看 MV",
        icon: icon("Video"),
        show: hasMv,
        props: {
          onClick: () => todo("观看 MV"),
        },
      },
      {
        key: "comment",
        label: "查看评论",
        icon: icon("Message"),
        props: {
          onClick: () => todo("查看评论"),
        },
      },
      {
        key: "divider-1",
        type: "divider" as const,
      },
      {
        key: "dislike",
        label: "不感兴趣",
        icon: icon("HeartBroken"),
        show: isDailyRecommend,
        props: {
          onClick: () => todo("不感兴趣"),
        },
      },
      {
        key: "divider-2",
        type: "divider" as const,
      },
      {
        key: "delete-playlist",
        label: "从歌单中删除",
        icon: icon("Delete"),
        show: playListId > 0,
        props: {
          onClick: () => emit?.("removeSong", [index]),
        },
      },
      {
        key: "delete-cloud",
        label: "从云盘中删除",
        icon: icon("Delete"),
        show: false, // XMusic 暂无云盘
        props: {
          onClick: () => todo("从云盘中删除"),
        },
      },
      {
        key: "delete-local",
        label: "从本地磁盘中删除",
        icon: icon("Delete"),
        show: !!song?.path,
        props: {
          onClick: () => todo("从本地磁盘中删除"),
        },
      },
      {
        key: "open-folder",
        label: "打开歌曲所在目录",
        icon: icon("SnippetFolder"),
        show: !!song?.path,
        props: {
          onClick: () => todo("打开歌曲所在目录"),
        },
      },
      {
        key: "retry-download",
        label: "重试下载",
        icon: icon("Refresh"),
        show: false, // XMusic 暂无下载
        props: {
          onClick: () => todo("重试下载"),
        },
      },
    ]

    return options.filter((opt) => opt.show !== false)
  }

  return { getMenuOptions }
}
