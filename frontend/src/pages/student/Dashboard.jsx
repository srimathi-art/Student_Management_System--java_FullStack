import React, { useEffect, useState } from 'react'
import { getMyAnalytics } from '../../services/analyticsService'
import StatCard from '../../components/StatCard.jsx'
import Badge from '../../components/Badge.jsx'
import Loader from '../../components/Loader.jsx'
import TrendBarChart from '../../charts/TrendBarChart.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function StudentDashboard() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const { push } = useToast()

  useEffect(() => {
    getMyAnalytics()
      .then(setData)
      .catch(() => push('Failed to load your dashboard', 'error'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Loader label="Loading your dashboard..." />
  if (!data) return null

  return (
    <div className="space-y-8">
      <div className="panel-glow p-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="label-eyebrow mb-1">Performance Level</p>
          <p className="text-2xl font-display font-semibold text-slate-50">{data.performanceLevel}</p>
        </div>
        <Badge status={data.riskStatus} />
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <StatCard label="Attendance %" value={data.attendancePercentage} suffix="%" accent="teal" />
        <StatCard label="Present Days" value={data.presentDays} accent="teal" />
        <StatCard label="Absent Days" value={data.absentDays} accent="coral" />
        <StatCard label="Average Marks" value={data.averageMarks} suffix="%" accent="amber" />
      </div>

      <div className="panel p-6">
        <h3 className="text-base font-semibold mb-4">Subject-wise Marks</h3>
        <TrendBarChart data={data.subjectWiseMarks} multiColor />
      </div>
    </div>
  )
}
