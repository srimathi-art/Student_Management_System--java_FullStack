import api from '../api/axiosInstance'

export const getMarksByStudent = (studentId) =>
  api.get(`/marks/student/${studentId}`).then((r) => r.data.data)
export const getMyMarks = () => api.get('/marks/me').then((r) => r.data.data)
export const createMarks = (payload) => api.post('/marks', payload).then((r) => r.data.data)
export const updateMarks = (id, payload) => api.put(`/marks/${id}`, payload).then((r) => r.data.data)
