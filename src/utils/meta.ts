/**
 * 排序字段选项
 */
export const sortFieldOptions = {
  default: { name: '默认' },
  title: { name: '标题' },
  artist: { name: '歌手' },
  album: { name: '专辑' },
  trackNumber: { name: '曲目序号' },
  filename: { name: '文件名' },
  duration: { name: '时长' },
  size: { name: '大小' },
  createTime: { name: '添加时间' },
  updateTime: { name: '更改时间' },
} as const

/**
 * 排序方式选项
 */
export const sortOrderOptions = {
  default: { name: "默认" },
  asc: { name: "升序" },
  desc: { name: "降序" },
} as const;