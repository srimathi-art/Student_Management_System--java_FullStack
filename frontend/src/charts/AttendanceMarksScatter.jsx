import React from 'react'
import { ScatterChart, Scatter, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, ZAxis } from 'recharts'

export default function AttendanceMarksScatter({ points, height = 320 }) {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <ScatterChart margin={{ top: 10, right: 20, left: 0, bottom: 10 }}>
        <CartesianGrid stroke="rgba(255,255,255,0.06)" />
        <XAxis
          type="number"
          dataKey="attendancePercentage"
          name="Attendance %"
          domain={[0, 100]}
          tick={{ fill: '#64748b', fontSize: 12 }}
          axisLine={{ stroke: 'rgba(255,255,255,0.08)' }}
          label={{ value: 'Attendance %', position: 'insideBottom', offset: -5, fill: '#64748b', fontSize: 12 }}
        />
        <YAxis
          type="number"
          dataKey="marksPercentage"
          name="Marks %"
          domain={[0, 100]}
          tick={{ fill: '#64748b', fontSize: 12 }}
          axisLine={{ stroke: 'rgba(255,255,255,0.08)' }}
          label={{ value: 'Marks %', angle: -90, position: 'insideLeft', fill: '#64748b', fontSize: 12 }}
        />
        <ZAxis range={[80, 80]} />
        <Tooltip
          cursor={{ strokeDasharray: '3 3' }}
          contentStyle={{ background: '#0f172a', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 8, fontSize: 12 }}
          formatter={(value, name) => [`${value}%`, name]}
          labelFormatter={() => ''}
        />
        <Scatter data={points} fill="#2dd4bf" />
      </ScatterChart>
    </ResponsiveContainer>
  )
}
