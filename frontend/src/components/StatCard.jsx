import React from 'react'

export default function StatCard({ label, value, accent = 'teal', suffix = '' }) {
  const accentClasses = {
    teal: 'text-signal-teal',
    amber: 'text-signal-amber',
    coral: 'text-signal-coral',
    violet: 'text-signal-violet',
  }
  return (
    <div className="panel p-5 flex flex-col gap-2">
      <span className="label-eyebrow">{label}</span>
      <span className={`stat-figure ${accentClasses[accent] || accentClasses.teal}`}>
        {value}
        <span className="text-base text-slate-500 ml-1">{suffix}</span>
      </span>
    </div>
  )
}
