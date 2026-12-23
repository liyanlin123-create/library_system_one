import { http, unwrap } from '../http'
import type { TypeInfo } from './types'

export type BookInfo = {
  id: number
  name: string
  author: string
  publish: string
  isbn: string
  introduction: string
  language: string
  price: number
  publishDate: string
  typeId: number
  status: number
  typeInfo?: TypeInfo
}

export async function listBooks(params: {
  pageNum: number
  limit: number
  isbn?: string
  name?: string
  typeId?: number
}) {
  return http.get('/books', { params }).then((res) => res.data)
}

export async function createBook(payload: Partial<BookInfo>) {
  await http.post('/books', payload).then(unwrap)
}

export async function updateBook(id: number, payload: Partial<BookInfo>) {
  await http.put(`/books/${id}`, payload).then(unwrap)
}

export async function deleteBooks(ids: number[]) {
  await http.delete('/books', { params: { ids: ids.join(',') } }).then(unwrap)
}

