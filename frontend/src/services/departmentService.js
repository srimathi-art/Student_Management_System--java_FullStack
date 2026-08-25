import api from '../api/axiosInstance'

export const getDepartments = () => api.get('/departments').then((r) => r.data.data)
export const createDepartment = (dto) => api.post('/departments', dto).then((r) => r.data.data)
export const updateDepartment = (id, dto) => api.put(`/departments/${id}`, dto).then((r) => r.data.data)
export const deleteDepartment = (id) => api.delete(`/departments/${id}`).then((r) => r.data)
