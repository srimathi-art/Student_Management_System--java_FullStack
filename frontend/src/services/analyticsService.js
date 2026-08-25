import api from '../api/axiosInstance'

export const getDashboardStats = () => api.get('/analytics/dashboard').then((r) => r.data.data)

export const getAttendanceAnalytics = (filters = {}) =>
  api.get('/analytics/attendance', { params: filters }).then((r) => r.data.data)

export const getMarksAnalytics = (filters = {}) =>
  api.get('/analytics/marks', { params: filters }).then((r) => r.data.data)

export const getPerformanceAnalytics = (filters = {}) =>
  api.get('/analytics/performance', { params: filters }).then((r) => r.data.data)

export const getAttendanceVsMarks = (filters = {}) =>
  api.get('/analytics/attendance-vs-marks', { params: filters }).then((r) => r.data.data)

export const getMyAnalytics = () => api.get('/analytics/me').then((r) => r.data.data)

export const getStudentAnalytics = (studentId) =>
  api.get(`/analytics/student/${studentId}`).then((r) => r.data.data)
