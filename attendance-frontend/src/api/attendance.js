import request from './request'

export const checkIn = () =>
  request.post('/attendance/check-in')

export const listAttendance = (params) =>
  request.get('/attendance', { params })
