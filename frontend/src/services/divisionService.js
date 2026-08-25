import api from '../api/axiosInstance'

export const getDivisions = (departmentId) =>
  api.get('/divisions', { params: { departmentId } }).then((r) => r.data.data)
export const createDivision = (dto) => api.post('/divisions', dto).then((r) => r.data.data)
export const updateDivision = (id, dto) => api.put(`/divisions/${id}`, dto).then((r) => r.data.data)
export const deleteDivision = (id) => api.delete(`/divisions/${id}`).then((r) => r.data)
