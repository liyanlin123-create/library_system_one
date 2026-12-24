import axios, { AxiosError } from 'axios'

export const http = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 15000,
})

http.interceptors.response.use(
  (res) => res,
  (err: AxiosError) => {
    return Promise.reject(err)
  },
)

export type DataInfo<T> = {
  code: number
  msg: string
  count?: number
  data: T
}

export function unwrap<T>(resp: { data: DataInfo<T> }): T {
  const d = resp.data
  if (d.code !== 0) throw new Error(d.msg || '请求失败')
  return d.data
}

