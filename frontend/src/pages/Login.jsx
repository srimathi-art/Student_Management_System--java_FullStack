import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { useToast } from '../components/Toast.jsx'

export default function Login() {
  const [email, setEmail] = useState('admin@example.com')
  const [password, setPassword] = useState('Admin@123')
  const [loading, setLoading] = useState(false)
  const { login } = useAuth()
  const { push } = useToast()
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      const data = await login(email, password)
      push(`Welcome back, ${data.name}`, 'success')
      navigate(data.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard')
    } catch (err) {
      push(err?.response?.data?.message || 'Invalid email or password', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center px-4">
      <div className="w-full max-w-md">
        <div className="flex flex-col items-center mb-8">
          <div className="h-12 w-12 rounded-xl bg-signal-teal/15 border border-signal-teal/30 flex items-center justify-center text-signal-teal font-display font-bold text-xl mb-4">
            S
          </div>
          <h1 className="text-2xl font-semibold text-slate-50">Smart Attendance</h1>
          <p className="text-sm text-slate-500 mt-1">Academic Analytics System</p>
        </div>

        <form onSubmit={handleSubmit} className="panel-glow p-7 space-y-4">
          <div>
            <label className="label-eyebrow block mb-2">Email</label>
            <input
              type="email"
              required
              className="input-field"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
            />
          </div>
          <div>
            <label className="label-eyebrow block mb-2">Password</label>
            <input
              type="password"
              required
              className="input-field"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
            />
          </div>
          <button type="submit" disabled={loading} className="btn-primary w-full mt-2">
            {loading ? 'Signing in...' : 'Sign in'}
          </button>

          <div className="pt-4 border-t border-white/5 text-xs text-slate-500 space-y-1">
            <p><span className="text-slate-400">Admin:</span> admin@example.com / Admin@123</p>
            <p><span className="text-slate-400">Student:</span> student1@example.com / Student@123</p>
          </div>
        </form>
      </div>
    </div>
  )
}
