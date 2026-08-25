import React, { useEffect, useState } from 'react'
import { getTodayAttendance, scanAttendance } from '../../services/attendanceService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import QrScanner from '../../components/QrScanner.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function AdminAttendance() {
  const [records, setRecords] = useState([])
  const [loading, setLoading] = useState(true)
  const [scannerOpen, setScannerOpen] = useState(false)
  const [scanning, setScanning] = useState(false)
  const { push } = useToast()

  const load = () => {
    setLoading(true)
    getTodayAttendance()
      .then(setRecords)
      .catch(() => push('Failed to load attendance', 'error'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const handleScan = async (studentId) => {
    if (scanning) return
    setScanning(true)
    try {
      const result = await scanAttendance(studentId)
      if (result.success) {
        push(`${result.studentName} (${result.studentId}) marked present`, 'success')
      } else {
        push(result.message, result.message.includes('already') ? 'info' : 'error')
      }
      load()
    } catch (err) {
      push('Scan failed. Please try again.', 'error')
    } finally {
      setScanning(false)
    }
  }

  const presentCount = records.filter((r) => r.status === 'PRESENT').length

  return (
    <div className="space-y-6">
      <div className="panel p-4 flex items-center justify-between">
        <div className="flex items-center gap-6">
          <div>
            <span className="label-eyebrow block">Present Today</span>
            <span className="stat-figure text-signal-teal">{presentCount}</span>
          </div>
        </div>
        <button className="btn-primary" onClick={() => setScannerOpen((v) => !v)}>
          {scannerOpen ? 'Close Scanner' : 'Open QR Scanner'}
        </button>
      </div>

      {scannerOpen && (
        <div className="panel p-6 flex justify-center">
          <QrScanner active={scannerOpen} onScan={handleScan} />
        </div>
      )}

      <div className="panel p-2">
        {loading ? (
          <Loader />
        ) : records.length === 0 ? (
          <EmptyState title="No attendance marked yet today" description="Use the QR scanner to mark students present." />
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Student ID</th>
                <th>Name</th>
                <th>Scan Time</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {records.map((r) => (
                <tr key={r.id}>
                  <td className="font-mono text-slate-400">{r.studentId}</td>
                  <td className="text-slate-200 font-medium">{r.studentName}</td>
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
