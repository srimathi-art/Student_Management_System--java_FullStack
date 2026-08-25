import api from '../api/axiosInstance'

export const getSubjects = () => api.get('/subjects').then((r) => r.data.data)
export const createSubject = (dto) => api.post('/subjects', dto).then((r) => r.data.data)
export const updateSubject = (id, dto) => api.put(`/subjects/${id}`, dto).then((r) => r.data.data)
export const deleteSubject = (id) => api.delete(`/subjects/${id}`).then((r) => r.data)
