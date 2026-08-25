import React from 'react'

export default function Loader({ label = 'Loading...' }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 gap-3 text-slate-400">
      <div className="h-8 w-8 rounded-full border-2 border-signal-teal/30 border-t-signal-teal animate-spin" />
      <span className="text-sm">{label}</span>
    </div>
  )
}
