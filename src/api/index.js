import request from './request'

/**
 * 接口按业务域分组，页面里按需引入：
 *   import { deviceApi } from '@/api'
 *   const res = await deviceApi.page({ pageNum: 1, pageSize: 10 })
 */
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  profile: () => request.get('/auth/profile'),
}

export const deviceApi = {
  page: (params) => request.get('/devices', { params }),
  all: () => request.get('/devices/all'),
  detail: (id) => request.get(`/devices/${id}`),
  create: (data) => request.post('/devices', data),
  update: (id, data) => request.put(`/devices/${id}`, data),
  remove: (id) => request.delete(`/devices/${id}`),
  categories: () => request.get('/categories'),
}

export const bookingApi = {
  create: (data) => request.post('/bookings', data),
  page: (params) => request.get('/bookings', { params }),
  detail: (id) => request.get(`/bookings/${id}`),
  logs: (id) => request.get(`/bookings/${id}/logs`),
  /** 该设备已被占用的时段，用于预约前提示 */
  occupied: (deviceId) => request.get('/bookings/occupied', { params: { deviceId } }),
  audit: (data) => request.post('/bookings/audit', data),
  cancel: (id) => request.put(`/bookings/${id}/cancel`),
  finish: (id) => request.put(`/bookings/${id}/finish`),
}

export const statsApi = {
  overview: () => request.get('/stats/overview'),
}
