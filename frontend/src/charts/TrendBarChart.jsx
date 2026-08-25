import React from 'react'
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell } from 'recharts'

const PALETTE = ['#2dd4bf', '#818cf8', '#f59e0b', '#fb7185', '#34d399', '#60a5fa']

export default function TrendBarChart({ data, dataKeyX = 'label', dataKeyY = 'value', height = 260, multiColor = false, color = '#818cf8' }) {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <BarChart data={data} margin={{ top: 10, right: 20, left: 0, bottom: 0 }}>
        <CartesianGrid stroke="rgba(255,255,255,0.06)" vertical={false} />
        <XAxis dataKey={dataKeyX} tick={{ fill: '#64748b', fontSize: 12 }} axisLine={{ stroke: 'rgba(255,255,255,0.08)' }} tickLine={false} />
        <YAxis tick={{ fill: '#64748b', fontSize: 12 }} axisLine={false} tickLine={false} />
        <Tooltip
          contentStyle={{ background: '#0f172a', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 8, fontSize: 12 }}
          cursor={{ fill: 'rgba(255,255,255,0.04)' }}
        />
        <Bar dataKey={dataKeyY} radius={[6, 6, 0, 0]}>
          {multiColor && data.map((_, i) => <Cell key={i} fill={PALETTE[i % PALETTE.length]} />)}
          {!multiColor && <Cell fill={color} />}
        </Bar>
      </BarChart>
    </ResponsiveContainer>
  )
}
