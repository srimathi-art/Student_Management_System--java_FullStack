import React, { useEffect, useState } from 'react'
import { getMyProfile } from '../../services/studentService'
import Loader from '../../components/Loader.jsx'
import { useToast } from '../../components/Toast.jsx'

function InfoRow({ label, value }) {
  return (
    <div className="flex items-center justify-between py-3 border-b border-white/5 last:border-b-0">
      <span className="text-sm text-slate-500">{label}</span>
      <span className="text-sm font-medium text-slate-200">{value || '-'}</span>
    </div>
  )
}

export default function Profile() {
  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const { push } = useToast()

  useEffect(() => {
    getMyProfile()
      .then(setProfile)
      .catch(() => push('Failed to load profile', 'error'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Loader />
  if (!profile) return null

  const initials = profile.name.split(' ').map((p) => p[0]).slice(0, 2).join('').toUpperCase()

  return (
    <div className="max-w-2xl space-y-6">
      <div className="panel-glow p-6 flex items-center gap-4">
        <div className="h-16 w-16 rounded-2xl bg-signal-teal/15 border border-signal-teal/30 flex items-center justify-center text-signal-teal text-2xl font-display font-bold">
          {initials}
        </div>
        <div>
          <h2 className="text-xl font-semibold text-slate-50">{profile.name}</h2>
          <p className="text-sm text-slate-500 font-mono">{profile.studentId}</p>
        </div>
      </div>

      <div className="panel p-6">
        <h3 className="text-base font-semibold mb-2">Academic Information</h3>
        <InfoRow label="Email" value={profile.email} />
        <InfoRow label="Roll Number" value={profile.rollNumber} />
        <InfoRow label="Department" value={profile.departmentName} />
        <InfoRow label="Division" value={profile.divisionName} />
        <InfoRow label="Academic Year" value={profile.academicYear} />
        <InfoRow label="Semester" value={profile.semester} />
      </div>

      <div className="panel p-6">
        <h3 className="text-base font-semibold mb-2">Contact Information</h3>
        <InfoRow label="Phone" value={profile.phone} />
        <InfoRow label="Address" value={profile.address} />
      </div>
    </div>
  )
}
