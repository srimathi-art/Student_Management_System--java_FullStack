import React from 'react'
import { useAuth } from '../context/AuthContext.jsx'

export default function Navbar({ title, subtitle }) {
  const { user } = useAuth()
  const initials = (user?.name || '?')
    .split(' ')
    .map((p) => p[0])
    .slice(0, 2)
    .join('')
    .toUpperCase()

  return (
    <header className="sticky top-0 z-20 flex items-center justify-between px-8 py-5 border-b border-white/5 bg-ink-950/80 backdrop-blur-md">
      <div>
        <h1 className="text-xl font-semibold">{title}</h1>
        {subtitle && <p className="text-sm text-slate-500 mt-0.5">{subtitle}</p>}
      </div>
      <div className="flex items-center gap-3">
        <div className="text-right hidden sm:block">
          <p className="text-sm font-medium text-slate-200 leading-tight">{user?.name}</p>
          <p className="text-xs text-slate-500 leading-tight">{user?.role}</p>
        </div>
        <div className="h-9 w-9 rounded-full bg-signal-violet/15 border border-signal-violet/30 flex items-center justify-center text-signal-violet text-sm font-semibold">
          {initials}
        </div>
      </div>
    </header>
  )
}
