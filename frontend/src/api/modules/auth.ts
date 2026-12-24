import { http, unwrap } from '../http'

export type Role = 'admin' | 'reader'

export type AdminUser = { id: number; username: string; adminType: number }
export type ReaderUser = {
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

export type MeResponse = {
  role: Role
  user: AdminUser | ReaderUser
}

export async function login(payload: { username: string; password: string; role: Role }) {
  await http.post('/auth/login', payload).then(unwrap)
}

export async function logout() {
  await http.post('/auth/logout').then(unwrap)
}

export async function me(): Promise<MeResponse> {
  return http.get('/auth/me').then(unwrap)
}

