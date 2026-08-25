import React from 'react'

const MAP = {
  Excellent: 'badge-excellent',
  Good: 'badge-good',
  Warning: 'badge-warning',
  Critical: 'badge-critical',
  Safe: 'badge-good',
  'At Risk': 'badge-critical',
}

export default function Badge({ status }) {
  const cls = MAP[status] || 'badge-good'
  return <span className={`badge ${cls}`}>{status}</span>
}
