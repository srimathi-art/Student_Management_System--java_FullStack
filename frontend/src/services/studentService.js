import api from '../api/axiosInstance'

export const getStudents = (filters = {}) =>
  api.get('/students', { params: filters }).then((r) => r.data.data)
export const getMyProfile = () => api.get('/students/me').then((r) => r.data.data)
export const getStudentById = (id) => api.get(`/students/${id}`).then((r) => r.data.data)
export const createStudent = (payload) => api.post('/students', payload).then((r) => r.data.data)
export const updateStudent = (id, payload) => api.put(`/students/${id}`, payload).then((r) => r.data.data)
export const deleteStudent = (id) => api.delete(`/students/${id}`).then((r) => r.data)
