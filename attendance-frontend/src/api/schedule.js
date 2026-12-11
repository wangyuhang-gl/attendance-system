import request from './request'

export const batchSaveSchedule = (list) =>
  request.post('/schedules/batch', list)

export const listSchedule = (employeeId, startDate, endDate) =>
  request.get('/schedules', { params: { employeeId, startDate, endDate } })
