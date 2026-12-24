import { http, unwrap } from '../http'

export type Admin = { id: number; username: string; password?: string; adminType: number }

export async function listAdmins(params: { pageNum: number; limit: number; username?: string; adminType?: number }) {
  return http.get('/admins', { params }).then((res) => res.data)
}

export async function createAdmin(payload: Partial<Admin>) {
  await http.post('/admins', payload).then(unwrap)
}

export async function deleteAdmins(ids: number[]) {
  await http.delete('/admins', { params: { ids: ids.join(',') } }).then(unwrap)
}

