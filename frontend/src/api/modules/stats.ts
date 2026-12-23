import { http, unwrap } from '../http'

export type BooksByTypeRow = { name: string; counts: number }

export async function booksByType(): Promise<BooksByTypeRow[]> {
  return http.get('/stats/books-by-type').then(unwrap)
}

