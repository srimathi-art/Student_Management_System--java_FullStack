import React, { useEffect, useState } from 'react'
import { getDashboardStats } from '../../services/analyticsService'
import StatCard from '../../components/StatCard.jsx'
import Loader from '../../components/Loader.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function AdminDashboard() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)
  const { push } = useToast()

  useEffect(() => {
    getDashboardStats()
      .then(setStats)
      .catch(() => push('Failed to load dashboard stats', 'error'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Loader label="Loading dashboard..." />
  if (!stats) return null

  return (
    <div className="space-y-8">
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <StatCard label="Total Students" value={stats.totalStudents} accent="violet" />
        <StatCard label="Present Today" value={stats.presentToday} accent="teal" />
        <StatCard label="Absent Today" value={stats.absentToday} accent="coral" />
        <StatCard label="Attendance %" value={stats.attendancePercentageToday} suffix="%" accent="teal" />
        <StatCard label="Average Marks" value={stats.averageMarksPercentage} suffix="%" accent="amber" />
        <StatCard label="Below Threshold" value={stats.studentsBelowThreshold} accent="coral" />
        <StatCard label="At Risk Students" value={stats.studentsAtRisk} accent="coral" />
        <StatCard label="Top Performers" value={stats.topPerformers?.length || 0} accent="violet" />
      </div>

      <div className="panel p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-base font-semibold">Top Performing Students</h3>
          <span className="label-eyebrow">By average marks</span>
        </div>
        <table className="table-shell">
          <thead>
            <tr>
              <th>Student ID</th>
              <th>Name</th>
              <th>Attendance %</th>
              <th>Avg. Marks %</th>
            </tr>
          </thead>
          <tbody>
            {stats.topPerformers?.map((s) => (
              <tr key={s.studentId}>
                <td className="font-mono text-slate-400">{s.studentId}</td>
                <td className="text-slate-200 font-medium">{s.name}</td>
                <td>{s.attendancePercentage}%</td>
                <td className="text-signal-teal font-semibold">{s.averageMarksPercentage}%</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
