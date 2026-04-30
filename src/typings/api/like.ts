import { SongType } from '@/typings/main'
import { PaginatingQueryRecord } from '@/typings/api/common'

export type LikeApi = {
  SongList: PaginatingQueryRecord<SongType>
}
