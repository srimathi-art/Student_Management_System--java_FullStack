import api from '../api/axiosInstance'

export const getExams = () => api.get('/exams').then((r) => r.data.data)
export const createExam = (dto) => api.post('/exams', dto).then((r) => r.data.data)
export const updateExam = (id, dto) => api.put(`/exams/${id}`, dto).then((r) => r.data.data)
export const deleteExam = (id) => api.delete(`/exams/${id}`).then((r) => r.data)
