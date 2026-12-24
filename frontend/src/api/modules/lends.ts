import { http, unwrap } from '../http'
import type { BookInfo } from './books'
import type { ReaderInfo } from './readers'

export type LendList = {
  id: number
  bookId: number
  readerId: number
  lendDate: string
  backDate: string | null
  backType: number | null
  exceptRemarks: string | null
  bookInfo?: Partial<BookInfo>
  readerInfo?: Partial<ReaderInfo>
}

export async function listLends(params: {
  pageNum: number
  limit: number
  readerNumber?: string
  name?: string
  backType?: number
  status?: number
}) {
  return http.get('/lends', { params }).then((res) => res.data)
}

export async function lendBooks(payload: { readerNumber: string; bookIds: number[] }) {
  await http.post('/lends', payload).then(unwrap)
}

export async function returnBooks(payload: { lendIds: number[]; bookIds: number[] }) {
  await http.post('/lends/return', payload).then(unwrap)
}

export async function returnException(payload: {
  id: number
  bookId: number
  backType: number
  exceptRemarks: string
}) {
  await http.post('/lends/return-exception', payload).then(unwrap)
}

export async function deleteLends(lendIds: number[], bookIds: number[]) {
  await http.delete('/lends', { params: { lendIds: lendIds.join(','), bookIds: bookIds.join(',') } }).then(unwrap)
}

export async function timeline(flag: 'book' | 'user', id: number): Promise<LendList[]> {
  return http.get('/lends/timeline', { params: { flag, id } }).then(unwrap)
}

export async function myTimeline(): Promise<LendList[]> {
  return http.get('/lends/timeline/me').then(unwrap)
}

