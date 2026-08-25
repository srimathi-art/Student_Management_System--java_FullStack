import React, { useEffect, useState } from 'react'
import {
  getAttendanceAnalytics,
  getMarksAnalytics,
  getPerformanceAnalytics,
  getAttendanceVsMarks,
} from '../../services/analyticsService'
import { getDepartments } from '../../services/departmentService'
import { getDivisions } from '../../services/divisionService'
import Loader from '../../components/Loader.jsx'
import Badge from '../../components/Badge.jsx'
import TrendLineChart from '../../charts/TrendLineChart.jsx'
import TrendBarChart from '../../charts/TrendBarChart.jsx'
import PerformancePieChart from '../../charts/PerformancePieChart.jsx'
import AttendanceMarksScatter from '../../charts/AttendanceMarksScatter.jsx'
import { useToast } from '../../components/Toast.jsx'

const TABS = ['Attendance', 'Marks', 'Performance', 'Attendance vs Marks']

export default function Analytics() {
  const [tab, setTab] = useState('Attendance')
  const [departments, setDepartments] = useState([])
  const [divisions, setDivisions] = useState([])
  const [filters, setFilters] = useState({ departmentId: '', divisionId: '', academicYear: '', semester: '' })

  const [attendanceData, setAttendanceData] = useState(null)
  const [marksData, setMarksData] = useState(null)
  const [performanceData, setPerformanceData] = useState(null)
  const [scatterData, setScatterData] = useState(null)
  const [loading, setLoading] = useState(true)
  const { push } = useToast()

  useEffect(() => {
    getDepartments().then(setDepartments)
    getDivisions().then(setDivisions)
  }, [])

  useEffect(() => {
    const cleaned = Object.fromEntries(Object.entries(filters).filter(([, v]) => v !== ''))
    setLoading(true)

    const loaders = {
      Attendance: () => getAttendanceAnalytics(cleaned).then(setAttendanceData),
      Marks: () => getMarksAnalytics(cleaned).then(setMarksData),
      Performance: () => getPerformanceAnalytics(cleaned).then(setPerformanceData),
      'Attendance vs Marks': () => getAttendanceVsMarks(cleaned).then(setScatterData),
    }

    loaders[tab]()
      .catch(() => push('Failed to load analytics', 'error'))
      .finally(() => setLoading(false))
  }, [tab, filters])

  const handleFilterChange = (key, value) => setFilters((f) => ({ ...f, [key]: value }))

  return (
    <div className="space-y-6">
      <div className="panel p-4 flex flex-wrap items-center gap-3">
        <select className="input-field !w-auto" value={filters.departmentId} onChange={(e) => handleFilterChange('departmentId', e.target.value)}>
          <option value="">All Departments</option>
          {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
        <select className="input-field !w-auto" value={filters.divisionId} onChange={(e) => handleFilterChange('divisionId', e.target.value)}>
          <option value="">All Divisions</option>
          {divisions.map((d) => <option key={d.id} value={d.id}>{d.name} ({d.departmentName})</option>)}
        </select>
        <select className="input-field !w-auto" value={filters.semester} onChange={(e) => handleFilterChange('semester', e.target.value)}>
          <option value="">All Semesters</option>
          {[1, 2, 3, 4, 5, 6, 7, 8].map((n) => <option key={n} value={n}>Semester {n}</option>)}
        </select>
      </div>

      <div className="flex gap-2 border-b border-white/5">
        {TABS.map((t) => (
          <button
            key={t}
            onClick={() => setTab(t)}
            className={`px-4 py-2.5 text-sm font-medium border-b-2 transition-colors ${
              tab === t ? 'border-signal-teal text-signal-teal' : 'border-transparent text-slate-500 hover:text-slate-300'
            }`}
          >
            {t}
          </button>
        ))}
      </div>

      {loading ? (
        <Loader />
      ) : tab === 'Attendance' && attendanceData ? (
        <AttendanceTab data={attendanceData} />
      ) : tab === 'Marks' && marksData ? (
        <MarksTab data={marksData} />
      ) : tab === 'Performance' && performanceData ? (
        <PerformanceTab data={performanceData} />
      ) : tab === 'Attendance vs Marks' && scatterData ? (
        <ScatterTab data={scatterData} />
      ) : null}
    </div>
  )
}

function AttendanceTab({ data }) {
  return (
    <div className="space-y-6">
      <div className="grid md:grid-cols-3 gap-4">
        <div className="panel p-5">
          <span className="label-eyebrow">Overall Attendance</span>
          <p className="stat-figure text-signal-teal mt-2">{data.overallAttendancePercentage}%</p>
        </div>
        <div className="panel p-5">
          <span className="label-eyebrow">Lowest Attendance Dept.</span>
          <p className="text-lg font-semibold mt-2 text-slate-200">{data.lowestAttendanceDepartment}</p>
        </div>
        <div className="panel p-5">
          <span className="label-eyebrow">Lowest Attendance Division</span>
          <p className="text-lg font-semibold mt-2 text-slate-200">{data.lowestAttendanceDivision}</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Daily Attendance Trend (14 days)</h3>
          <TrendLineChart data={data.dailyTrend} />
        </div>
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Weekly Attendance Trend</h3>
          <TrendLineChart data={data.weeklyTrend} color="#818cf8" />
        </div>
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Monthly Attendance Trend</h3>
          <TrendBarChart data={data.monthlyTrend} color="#f59e0b" />
        </div>
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Department-wise Attendance</h3>
          <TrendBarChart data={data.departmentWise} multiColor />
        </div>
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Division-wise Attendance</h3>
          <TrendBarChart data={data.divisionWise} multiColor />
        </div>
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Semester-wise Attendance %</h3>
          <TrendBarChart data={data.semesterWise} color="#2dd4bf" />
        </div>
      </div>

      <div className="panel p-2">
        <h3 className="text-base font-semibold px-4 pt-4 mb-2">Low Attendance Students</h3>
        {data.lowAttendanceStudents.length === 0 ? (
          <p className="text-sm text-slate-500 px-4 pb-4">No students currently below the warning threshold. 🎉</p>
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Student ID</th><th>Name</th><th>Present</th><th>Working Days</th><th>Attendance %</th><th>Status</th>
              </tr>
            </thead>
            <tbody>
              {data.lowAttendanceStudents.map((s) => (
                <tr key={s.studentId}>
                  <td className="font-mono text-slate-400">{s.studentId}</td>
                  <td className="text-slate-200 font-medium">{s.name}</td>
                  <td>{s.presentDays}</td>
                  <td>{s.totalWorkingDays}</td>
                  <td>{s.attendancePercentage}%</td>
                  <td><Badge status={s.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}

function MarksTab({ data }) {
  return (
    <div className="space-y-6">
      <div className="panel p-5 w-fit">
        <span className="label-eyebrow">Overall Average Marks</span>
        <p className="stat-figure text-signal-amber mt-2">{data.overallAverageMarksPercentage}%</p>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Subject-wise Average Marks</h3>
          <TrendBarChart data={data.subjectWiseAverage} multiColor />
        </div>
        <div className="panel p-6">
          <h3 className="text-base font-semibold mb-4">Exam-wise Average Marks</h3>
          <TrendBarChart data={data.examWiseAverage} color="#f59e0b" />
        </div>
        <div className="panel p-6 lg:col-span-2">
          <h3 className="text-base font-semibold mb-4">Performance Level Distribution</h3>
          <PerformancePieChart data={data.performanceDistribution} />
        </div>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="panel p-2">
          <h3 className="text-base font-semibold px-4 pt-4 mb-2">Top Performers</h3>
          <SimpleStudentTable rows={data.topPerformers} />
        </div>
        <div className="panel p-2">
          <h3 className="text-base font-semibold px-4 pt-4 mb-2">At-Risk Students</h3>
          <SimpleStudentTable rows={data.atRiskStudents} />
        </div>
      </div>
    </div>
  )
}

function SimpleStudentTable({ rows }) {
  if (!rows || rows.length === 0) {
    return <p className="text-sm text-slate-500 px-4 pb-4">No data available.</p>
  }
  return (
    <table className="table-shell">
      <thead><tr><th>Student ID</th><th>Name</th><th>Attendance %</th><th>Marks %</th></tr></thead>
      <tbody>
        {rows.map((r) => (
          <tr key={r.studentId}>
            <td className="font-mono text-slate-400">{r.studentId}</td>
            <td className="text-slate-200 font-medium">{r.name}</td>
            <td>{r.attendancePercentage}%</td>
            <td>{r.averageMarksPercentage}%</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

function PerformanceTab({ data }) {
  return (
    <div className="panel p-2">
      <table className="table-shell">
        <thead>
          <tr>
            <th>Student ID</th><th>Name</th><th>Attendance %</th><th>Marks %</th><th>Performance Level</th><th>Risk Status</th>
          </tr>
        </thead>
        <tbody>
          {data.map((p) => (
            <tr key={p.studentId}>
              <td className="font-mono text-slate-400">{p.studentId}</td>
              <td className="text-slate-200 font-medium">{p.name}</td>
              <td>{p.attendancePercentage}%</td>
              <td>{p.averageMarksPercentage}%</td>
              <td className="text-slate-300">{p.performanceLevel}</td>
              <td><Badge status={p.riskStatus} /></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function ScatterTab({ data }) {
  return (
    <div className="space-y-6">
      <div className="grid md:grid-cols-2 gap-4">
        <div className="panel p-5">
          <span className="label-eyebrow">Correlation Coefficient</span>
          <p className="stat-figure text-signal-violet mt-2">{data.correlationCoefficient}</p>
        </div>
        <div className="panel p-5 flex items-center">
          <p className="text-sm text-slate-400">{data.interpretation}</p>
        </div>
      </div>
      <div className="panel p-6">
        <h3 className="text-base font-semibold mb-4">Attendance % vs Marks %</h3>
        <AttendanceMarksScatter points={data.points} />
      </div>
    </div>
  )
}
