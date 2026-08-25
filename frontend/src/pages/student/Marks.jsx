import React, { useEffect, useState } from 'react'
import { getMyMarks } from '../../services/marksService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import TrendBarChart from '../../charts/TrendBarChart.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function StudentMarks() {
  const [marks, setMarks] = useState([])
  const [loading, setLoading] = useState(true)
  const { push } = useToast()

  useEffect(() => {
    getMyMarks()
      .then(setMarks)
      .catch(() => push('Failed to load marks', 'error'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Loader />

  const bySubject = Object.values(
    marks.reduce((acc, m) => {
      if (!acc[m.subjectName]) acc[m.subjectName] = { label: m.subjectName, total: 0, count: 0 }
      acc[m.subjectName].total += m.percentage
      acc[m.subjectName].count += 1
      return acc
    }, {})
  ).map((s) => ({ label: s.label, value: Math.round((s.total / s.count) * 10) / 10 }))

  return (
    <div className="space-y-6">
      {marks.length === 0 ? (
        <EmptyState title="No marks recorded yet" />
      ) : (
        <>
          <div className="panel p-6">
            <h3 className="text-base font-semibold mb-4">Subject-wise Average</h3>
            <TrendBarChart data={bySubject} multiColor />
          </div>

          <div className="panel p-2">
            <table className="table-shell">
              <thead>
                <tr><th>Subject</th><th>Exam</th><th>Marks</th><th>Max</th><th>Percentage</th></tr>
              </thead>
              <tbody>
                {marks.map((m) => (
                  <tr key={m.id}>
                    <td className="text-slate-200 font-medium">{m.subjectName}</td>
                    <td>{m.examName}</td>
                    <td>{m.marksObtained}</td>
                    <td>{m.maxMarks}</td>
                    <td className="text-signal-teal font-semibold">{m.percentage}%</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  )
}
