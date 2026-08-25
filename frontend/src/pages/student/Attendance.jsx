import React, { useEffect, useState } from 'react'
import { getMyAttendance } from '../../services/attendanceService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function StudentAttendance() {
  const [records, setRecords] = useState([])
  const [loading, setLoading] = useState(true)
  const { push } = useToast()

  useEffect(() => {
    getMyAttendance()
      .then(setRecords)
      .catch(() => push('Failed to load attendance history', 'error'))
      .finally(() => setLoading(false))
  }, [])

  const presentCount = records.filter((r) => r.status === 'PRESENT').length
  const totalCount = records.length
  const pct = totalCount === 0 ? 0 : Math.round((presentCount / totalCount) * 1000) / 10

  if (loading) return <Loader />

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-3 gap-4">
        <div className="panel p-5">
          <span className="label-eyebrow">Attendance %</span>
          <p className="stat-figure text-signal-teal mt-2">{pct}%</p>
        </div>
        <div className="panel p-5">
          <span className="label-eyebrow">Present</span>
          <p className="stat-figure text-slate-100 mt-2">{presentCount}</p>
        </div>
        <div className="panel p-5">
          <span className="label-eyebrow">Total Days</span>
          <p className="stat-figure text-slate-100 mt-2">{totalCount}</p>
        </div>
      </div>

      <div className="panel p-2">
        {records.length === 0 ? (
          <EmptyState title="No attendance records yet" />
        ) : (
          <table className="table-shell">
            <thead>
              <tr><th>Date</th><th>Scan Time</th><th>Status</th></tr>
            </thead>
            <tbody>
              {records.map((r) => (
                <tr key={r.id}>
                  <td className="text-slate-200 font-medium">{r.attendanceDate}</td>
                  <td>{r.scanTime ? new Date(r.scanTime).toLocaleTimeString() : '-'}</td>
                  <td>
                    <span className={`badge ${r.status === 'PRESENT' ? 'badge-good' : 'badge-critical'}`}>{r.status}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
