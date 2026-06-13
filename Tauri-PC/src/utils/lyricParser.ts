/**
 * 歌词解析与合并工具
 *
 * ## 两个对齐函数
 *
 * ### alignLyricLines — 单数组合并（本地/嵌入式歌词，原文译文交错）
 *
 * 输入：一个包含原文行和译文行的数组，原文和译文通过**相同时间戳**关联。
 * 例如本地 LRC 文件：
 *   [00:10.00] 原文第一行
 *   [00:10.00] 译文第一行    ← 与上行 startTime 相同，被归为同一组
 *   [00:20.00] 原文第二行
 *   [00:20.00] 译文第二行
 *
 * 算法：按 startTime 分组，group[0]=主句，group[1]=译文，group[2]=音译。
 * 默认 maxTimeDiff=0（严格匹配），用于同一文件内相同时间戳的精确合并。
 *
 * ### alignLyrics — 双数组对齐（在线歌词，原文和译文来自不同字段）
 *
 * 输入：两个独立数组（原文 + 译文），按**相近时间戳**双指针 O(N) 匹配。
 * 例如后端 API 返回：
 *   original: "..."     → parse → [{startTime:10000, ...}, {startTime:20000, ...}]
 *   translated: "..."   → parse → [{startTime:10050, ...}, {startTime:20030, ...}]
 *
 * 算法：双指针遍历，|base.startTime - other.startTime| ≤ 300ms 即匹配。
 * 容差 300ms 是因为原文和译文可能来自不同解析器/格式，时间戳不会精确相等。
 *
 * ### 两种格式可以共存
 *
 * 后端可能同时返回交错的原文（original.content 内含译文行）和独立翻译字段（translated.content）。
 * 处理顺序：先 alignLyricLines 合并交错译文，再 alignLyrics 补充独立译文。两者幂等，不会冲突。
 */
import { cloneDeep } from 'lodash-es'
import type { LyricLine } from '@applemusic-like-lyrics/lyric'

/** 双数组对齐的时间容差（毫秒）。
 *  原文和译文通常来自不同解析器，时间戳误差在 100-200ms 之间，300ms 能覆盖绝大多数情况。 */
const ALIGN_TOLERANCE_MS = 300

export interface AlignLyricLinesOptions {
  /**
   * 如何处理附加行的结束时间
   * - "ignore": 保持主行原有 endTime
   * - "match": 要求附加行与主行的 endTime 也匹配（在 maxTimeDiff 内）
   * - "set": 取主行和附加行 endTime 的较大值（默认）
   */
  endTime: 'ignore' | 'match' | 'set'
  /** 允许匹配的最大时间差（毫秒），超过该时间差的行不会被视为同一组 */
  maxTimeDiff: number
  /** 跳过排序步骤，仅对齐相邻行（适用于已知有序的输入） */
  skipSort: boolean
}

const defaultOptions: AlignLyricLinesOptions = {
  endTime: 'set',
  maxTimeDiff: 0,
  skipSort: false,
}

/** 获取行的开始时间 */
const toStartTime = (line: LyricLine): number =>
  Number(line?.startTime ?? line?.words?.[0]?.startTime ?? 0)

/** 获取行的结束时间 */
const toEndTime = (line: LyricLine): number =>
  Number(line?.endTime ?? line?.words?.[line?.words?.length - 1]?.endTime ?? 0)

/** 获取行的文本内容 */
const toText = (line: LyricLine): string =>
  String(line?.words?.map((w) => w.word).join('') || '').trim()

/**
 * 双数组歌词对齐（在线歌词场景）
 * 原文和译文来自两个独立数组，用双指针 O(N) 按时间戳匹配
 *
 * @param lyrics 原文歌词数组 (Readonly)
 * @param otherLyrics 译文/音译数组 (Readonly)
 * @param key 对齐类型：translatedLyric 或 romanLyric
 * @returns 对齐后的歌词数据（新副本，仅修改匹配行的 key 字段）
 */
export const alignLyrics = (
  lyrics: Readonly<LyricLine[]>,
  otherLyrics: Readonly<LyricLine[]>,
  key: 'translatedLyric' | 'romanLyric',
): LyricLine[] => {
  if (!lyrics.length || !otherLyrics.length) return cloneDeep(lyrics) as LyricLine[]

  const result = cloneDeep(lyrics) as LyricLine[]

  let i = 0
  let j = 0

  while (i < result.length && j < otherLyrics.length) {
    const line = result[i]
    const other = otherLyrics[j]
    const diff = line.startTime - other.startTime

    if (Math.abs(diff) <= ALIGN_TOLERANCE_MS) {
      // 匹配成功：将译文文本合并到当前行
      line[key] = other.words.map((word) => word.word).join('')
      i++
      j++
    } else if (diff < 0) {
      // 当前行时间较早，原文无对应译文，推进原文指针
      i++
    } else {
      // 译文时间较早，推进译文指针
      j++
    }
  }
  return result
}

/**
 * 单数组歌词对齐（本地/嵌入式歌词场景）
 * 根据开始时间将同一时间的多行歌词分为一组，第一行作为主句，第二行作为翻译，第三行作为音译
 *
 * @param lyrics 未设置翻译和音译的歌词数据 (Readonly)
 * @param options 对齐选项
 * @returns 对齐后的歌词数据（全新副本）
 */
export const alignLyricLines = (
  lyrics: Readonly<LyricLine[]>,
  options: Partial<AlignLyricLinesOptions> = {},
): LyricLine[] => {
  if (!lyrics.length) return []

  const { endTime, maxTimeDiff, skipSort } = { ...defaultOptions, ...options }

  /** 判断两行时间是否匹配（在 maxTimeDiff 容差内） */
  const isTimeMatch = (baseLine: LyricLine | undefined, addLine: LyricLine | undefined): boolean => {
    if (!baseLine || !addLine) return false
    const timeDiff = Math.abs(toStartTime(baseLine) - toStartTime(addLine))
    if (!Number.isFinite(timeDiff)) return false
    if (timeDiff > maxTimeDiff) return false
    if (endTime === 'match') {
      const endTimeDiff = Math.abs(toEndTime(baseLine) - toEndTime(addLine))
      if (!Number.isFinite(endTimeDiff)) return false
      if (endTimeDiff > maxTimeDiff) return false
    }
    return true
  }

  // 按开始时间排序后分组
  const sorted: Readonly<LyricLine[]> = skipSort ? lyrics : [...lyrics].sort((a, b) => toStartTime(a) - toStartTime(b))
  const groups: LyricLine[][] = []

  for (const line of sorted) {
    const last = groups[groups.length - 1]?.[0]
    if (isTimeMatch(last, line)) {
      groups[groups.length - 1].push(line)
    } else {
      groups.push([line])
    }
  }

  /** 将附加行的文本合并到主行的指定字段 */
  const mergeAddLine = (
    baseLine: LyricLine,
    addLine: LyricLine | undefined,
    key: 'translatedLyric' | 'romanLyric',
  ): void => {
    if (baseLine[key] || !addLine) return
    const addText = toText(addLine)
    if (!addText) return
    baseLine[key] = addText

    // 如果需要设置主行的结束时间，取主行和附加行结束时间的较大值
    if (endTime !== 'set') return
    const oldEndTime = toEndTime(baseLine)
    const addEndTime = toEndTime(addLine)
    if (!Number.isFinite(addEndTime) || addEndTime <= oldEndTime) return
    baseLine.endTime = addEndTime

    // 同步更新最后一个词的结束时间
    if (baseLine.words?.length) {
      const lastWord = baseLine.words[baseLine.words.length - 1]
      if (lastWord.endTime === oldEndTime) {
        lastWord.endTime = addEndTime
      }
    }
  }

  // 组装：group[0] = 主句，group[1] = 翻译，group[2] = 音译，其余舍去
  const aligned = groups.map((group) => {
    const base = cloneDeep(group[0]) as LyricLine
    mergeAddLine(base, group[1], 'translatedLyric')
    mergeAddLine(base, group[2], 'romanLyric')
    return base
  })

  return aligned
}
