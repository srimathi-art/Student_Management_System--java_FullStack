import React from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function ProtectedRoute({ role, children }) {
  const { isAuthenticated, user } = useAuth()

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }

  if (role && user.role !== role) {
    const fallback = user.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard'
    return <Navigate to={fallback} replace />
  }

  return children
}
