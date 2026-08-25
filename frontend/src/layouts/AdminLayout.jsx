import React from 'react'
import { Outlet, useNavigate } from 'react-router-dom'
import Sidebar from '../components/Sidebar.jsx'
import Navbar from '../components/Navbar.jsx'
import { useAuth } from '../context/AuthContext.jsx'

const NAV_ITEMS = [
  { to: '/admin/dashboard', label: 'Dashboard', icon: '◆', end: true },
  { to: '/admin/students', label: 'Students', icon: '◇' },
  { to: '/admin/departments', label: 'Departments', icon: '▤' },
  { to: '/admin/divisions', label: 'Divisions', icon: '▥' },
  { to: '/admin/subjects', label: 'Subjects', icon: '▣' },
  { to: '/admin/exams', label: 'Exams', icon: '✎' },
  { to: '/admin/marks', label: 'Marks', icon: '▦' },
  { to: '/admin/attendance', label: 'Attendance', icon: '◈' },
  { to: '/admin/analytics', label: 'Analytics', icon: '◐' },
]

const TITLES = {
  '/admin/dashboard': ['Dashboard', 'Overview of attendance and academic performance'],
  '/admin/students': ['Students', 'Manage student records'],
  '/admin/departments': ['Departments', 'Manage academic departments'],
  '/admin/divisions': ['Divisions', 'Manage divisions within departments'],
  '/admin/subjects': ['Subjects', 'Manage subjects by department and semester'],
  '/admin/exams': ['Exams', 'Manage exam definitions'],
  '/admin/marks': ['Marks', 'Enter and update student marks'],
  '/admin/attendance': ['Attendance', "Today's attendance and QR scanner"],
  '/admin/analytics': ['Analytics', 'Deep-dive attendance, marks and performance analytics'],
}

export default function AdminLayout() {
  const { logout } = useAuth()
  const navigate = useNavigate()
  const path = window.location.pathname
  const [title, subtitle] = TITLES[path] || ['Admin', '']

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="flex min-h-screen">
      <Sidebar
        items={NAV_ITEMS}
        footer={
          <button onClick={handleLogout} className="btn-secondary w-full">
            Sign out
          </button>
        }
      />
      <div className="flex-1 min-w-0">
        <Navbar title={title} subtitle={subtitle} />
        <main className="p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
