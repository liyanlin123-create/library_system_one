import { http, unwrap } from '../http'

export async function changePassword(payload: { oldPwd: string; newPwd: string }) {
  await http.post('/account/password', payload).then(unwrap)
}

