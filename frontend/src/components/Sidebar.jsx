import React from 'react'
import { NavLink } from 'react-router-dom'

export default function Sidebar({ items, footer }) {
  return (
    <aside className="w-64 shrink-0 h-screen sticky top-0 flex flex-col border-r border-white/5 bg-ink-900/60 backdrop-blur-sm">
      <div className="px-6 py-6 flex items-center gap-2">
        <div className="h-8 w-8 rounded-lg bg-signal-teal/15 border border-signal-teal/30 flex items-center justify-center text-signal-teal font-display font-bold">
          S
        </div>
        <div>
          <p className="font-display font-semibold text-slate-50 leading-tight text-sm">Smart Attendance</p>
          <p className="text-[11px] text-slate-500 leading-tight">Academic Analytics</p>
        </div>
      </div>

      <nav className="flex-1 px-3 space-y-1 overflow-y-auto">
        {items.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.end}
            className={({ isActive }) =>
              `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                isActive
                  ? 'bg-signal-teal/10 text-signal-teal'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-white/5'
              }`
            }
          >
            <span className="text-base leading-none">{item.icon}</span>
            {item.label}
          </NavLink>
        ))}
      </nav>

      <div className="p-4 border-t border-white/5">{footer}</div>
    </aside>
  )
}
