import request from './request'

export const applyLeave = (data) =>
  request.post('/leaves', data)

export const approveLeave = (id, approved) =>
  request.post(`/leaves/${id}/approve`, null, { params: { approved } })

export const listLeaves = (params) =>
  request.get('/leaves', { params })
