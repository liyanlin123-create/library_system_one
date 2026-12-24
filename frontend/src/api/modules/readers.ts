import { http, unwrap } from '../http'

export type ReaderInfo = {
  id: number
  username: string
  realName: string
  sex: string
  birthday: string
  address: string
  tel: string
  email: string
  registerDate: string
  readerNumber: string
}

export async function listReaders(params: {
  pageNum: number
  limit: number
  readerNumber?: string
  username?: string
  tel?: string
}) {
  return http.get('/readers', { params }).then((res) => res.data)
}

export async function createReader(payload: Partial<ReaderInfo>) {
  await http.post('/readers', payload).then(unwrap)
}

export async function updateReader(id: number, payload: Partial<ReaderInfo>) {
  await http.put(`/readers/${id}`, payload).then(unwrap)
}

export async function deleteReaders(ids: number[]) {
  await http.delete('/readers', { params: { ids: ids.join(',') } }).then(unwrap)
}

