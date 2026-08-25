import React, { useState } from 'react'
import QrScanner from '../../components/QrScanner.jsx'
import { scanAttendance } from '../../services/attendanceService'
import { useToast } from '../../components/Toast.jsx'

export default function Scanner() {
  const [active, setActive] = useState(true)
  const [lastResult, setLastResult] = useState(null)
  const [busy, setBusy] = useState(false)
  const { push } = useToast()

  const handleScan = async (studentId) => {
    if (busy) return
    setBusy(true)
    setActive(false)
    try {
      const result = await scanAttendance(studentId)
      setLastResult(result)
      push(result.message, result.success ? 'success' : 'info')
    } catch (err) {
      setLastResult({ success: false, message: 'Scan failed. Please try again.' })
      push('Scan failed. Please try again.', 'error')
    } finally {
      setBusy(false)
    }
  }

  const scanAgain = () => {
    setLastResult(null)
    setActive(true)
  }

  return (
    <div className="max-w-md mx-auto space-y-6">
      {active ? (
        <div className="panel p-6 flex justify-center">
          <QrScanner active={active} onScan={handleScan} />
        </div>
      ) : (
        <div className="panel-glow p-8 flex flex-col items-center text-center gap-4">
          <div
            className={`h-16 w-16 rounded-full flex items-center justify-center text-3xl ${
              lastResult?.success ? 'bg-emerald-400/10 text-emerald-300' : 'bg-signal-coral/10 text-signal-coral'
            }`}
          >
            {lastResult?.success ? '✓' : '!'}
          </div>
          <div>
            <p className="text-lg font-semibold text-slate-100">
              {lastResult?.success ? 'Attendance Marked' : 'Not Marked'}
            </p>
            <p className="text-sm text-slate-400 mt-1">{lastResult?.message}</p>
            {lastResult?.studentName && (
              <p className="text-xs text-slate-500 mt-2 font-mono">
                {lastResult.studentId} · {lastResult.studentName}
              </p>
            )}
          </div>
          <button className="btn-primary mt-2" onClick={scanAgain}>Scan Again</button>
        </div>
      )}
    </div>
  )
}
