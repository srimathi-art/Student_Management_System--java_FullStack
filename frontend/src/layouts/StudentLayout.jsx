import React from 'react'
import { Outlet, useNavigate } from 'react-router-dom'
import Sidebar from '../components/Sidebar.jsx'
import Navbar from '../components/Navbar.jsx'
import { useAuth } from '../context/AuthContext.jsx'

const NAV_ITEMS = [
  { to: '/student/dashboard', label: 'Dashboard', icon: '◆', end: true },
  { to: '/student/profile', label: 'Profile', icon: '◇' },
  { to: '/student/attendance', label: 'Attendance', icon: '◈' },
  { to: '/student/marks', label: 'Marks', icon: '▦' },
  { to: '/student/scanner', label: 'QR Scanner', icon: '▣' },
]

const TITLES = {
  '/student/dashboard': ['Dashboard', 'Your attendance and academic snapshot'],
  '/student/profile': ['Profile', 'Your personal and academic information'],
  '/student/attendance': ['Attendance', 'Your attendance history'],
  '/student/marks': ['Marks', 'Your subject-wise performance'],
  '/student/scanner': ['QR Scanner', 'Scan the classroom QR to mark attendance'],
}

export default function StudentLayout() {
  const { logout } = useAuth()
  const navigate = useNavigate()
  const path = window.location.pathname
  const [title, subtitle] = TITLES[path] || ['Student', '']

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
