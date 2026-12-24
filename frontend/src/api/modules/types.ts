import { http, unwrap } from '../http'

export type TypeInfo = { id: number; name: string; remarks: string }

export async function listTypes(params: { pageNum: number; limit: number; name?: string }) {
  return http.get('/types', { params }).then((res) => res.data)
}

export async function typeOptions(): Promise<TypeInfo[]> {
  return http.get('/types/options').then(unwrap)
}

export async function createType(payload: Partial<TypeInfo>) {
  await http.post('/types', payload).then(unwrap)
}

export async function updateType(id: number, payload: Partial<TypeInfo>) {
  await http.put(`/types/${id}`, payload).then(unwrap)
}

export async function deleteTypes(ids: number[]) {
  await http.delete('/types', { params: { ids: ids.join(',') } }).then(unwrap)
}

