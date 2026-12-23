import { http, unwrap } from '../http'

export type Notice = {
  id: number
  topic: string
  content: string
  author: string
  createDate: string
}

export async function listNotices(params: { pageNum: number; limit: number; topic?: string }) {
  return http.get('/notices', { params }).then((res) => res.data)
}

export async function noticeDetail(id: number): Promise<Notice | null> {
  return http.get(`/notices/${id}`).then(unwrap)
}

export async function createNotice(payload: Pick<Notice, 'topic' | 'content'>) {
  await http.post('/notices', payload).then(unwrap)
}

export async function deleteNotices(ids: number[]) {
  await http.delete('/notices', { params: { ids: ids.join(',') } }).then(unwrap)
}

