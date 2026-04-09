import dayjs from 'dayjs'
import duration from 'dayjs/plugin/duration'

dayjs.extend(duration)

/** 毫秒转为时间字符串 (mm:ss 或 H:mm:ss) */
export const msToTime = (milliseconds: number): string => {
  const format = milliseconds < 3600000 ? "mm:ss" : "H:mm:ss";
  return dayjs.duration(milliseconds, "milliseconds").format(format);
};

/**
 * 将毫秒转换为秒
 * @param milliseconds - 毫秒数
 * @param decimalPlaces - 保留小数位数，默认为 2
 * @returns 转换后的秒数
 */
export const msToS = (milliseconds: number, decimalPlaces: number = 2): number => {
  return Number((milliseconds / 1000).toFixed(decimalPlaces));
};
/**
 * 格式化时间戳，同年省略年份
 * @param timestamp 时间戳（毫秒），为空或 0 时返回空字符串
 * @param format 时间格式，默认 "YYYY-MM-DD"
 * @param keepSameYear 是否保留同年年份，默认为 false（即同年省略年份）
 */
export const formatTimestamp = (
  timestamp: number | undefined,
  format: string = 'YYYY-MM-DD',
  keepSameYear: boolean = false,
): string => {
  if (!timestamp) return ''
  const date = dayjs(timestamp)
  const shouldOmitYear = !keepSameYear && date.year() === dayjs().year()
  return date.format(shouldOmitYear ? format.replace('YYYY-', '') : format)
}
