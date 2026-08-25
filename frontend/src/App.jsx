import React from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import { ToastProvider } from './components/Toast.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import { useAuth } from './context/AuthContext.jsx'

import Login from './pages/Login.jsx'

import AdminLayout from './layouts/AdminLayout.jsx'
import AdminDashboard from './pages/admin/Dashboard.jsx'
import AdminStudents from './pages/admin/Students.jsx'
import AdminDepartments from './pages/admin/Departments.jsx'
import AdminDivisions from './pages/admin/Divisions.jsx'
import AdminSubjects from './pages/admin/Subjects.jsx'
import AdminExams from './pages/admin/Exams.jsx'
import AdminMarks from './pages/admin/Marks.jsx'
import AdminAttendance from './pages/admin/Attendance.jsx'
import AdminAnalytics from './pages/admin/Analytics.jsx'

import StudentLayout from './layouts/StudentLayout.jsx'
import StudentDashboard from './pages/student/Dashboard.jsx'
import StudentProfile from './pages/student/Profile.jsx'
import StudentAttendance from './pages/student/Attendance.jsx'
import StudentMarks from './pages/student/Marks.jsx'
import StudentScanner from './pages/student/Scanner.jsx'

function RootRedirect() {
  const { isAuthenticated, isAdmin } = useAuth()
  if (!isAuthenticated) return <Navigate to="/login" replace />
  return <Navigate to={isAdmin ? '/admin/dashboard' : '/student/dashboard'} replace />
}

export default function App() {
  return (
    <ToastProvider>
      <Routes>
        <Route path="/" element={<RootRedirect />} />
        <Route path="/login" element={<Login />} />

        <Route
          path="/admin"
          element={
            <ProtectedRoute role="ADMIN">
              <AdminLayout />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<AdminDashboard />} />
          <Route path="students" element={<AdminStudents />} />
          <Route path="departments" element={<AdminDepartments />} />
          <Route path="divisions" element={<AdminDivisions />} />
          <Route path="subjects" element={<AdminSubjects />} />
          <Route path="exams" element={<AdminExams />} />
          <Route path="marks" element={<AdminMarks />} />
          <Route path="attendance" element={<AdminAttendance />} />
          <Route path="analytics" element={<AdminAnalytics />} />
        </Route>

        <Route
          path="/student"
          element={
            <ProtectedRoute role="STUDENT">
              <StudentLayout />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<StudentDashboard />} />
          <Route path="profile" element={<StudentProfile />} />
          <Route path="attendance" element={<StudentAttendance />} />
          <Route path="marks" element={<StudentMarks />} />
          <Route path="scanner" element={<StudentScanner />} />
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </ToastProvider>
  )
}
