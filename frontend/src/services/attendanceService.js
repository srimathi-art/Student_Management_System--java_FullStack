import api from '../api/axiosInstance'

export const scanAttendance = (studentId) =>
  api.post('/attendance/scan', { studentId }).then((r) => r.data)
export const getTodayAttendance = () => api.get('/attendance/today').then((r) => r.data.data)
export const getAttendanceByStudent = (studentId) =>
  api.get(`/attendance/student/${studentId}`).then((r) => r.data.data)
export const getMyAttendance = () => api.get('/attendance/me').then((r) => r.data.data)
export const getAttendanceHistory = () => api.get('/attendance/history').then((r) => r.data.data)
