import React, { useEffect, useState } from 'react'
import { getStudents, createStudent, deleteStudent } from '../../services/studentService'
import { getDepartments } from '../../services/departmentService'
import { getDivisions } from '../../services/divisionService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import Modal from '../../components/Modal.jsx'
import { useToast } from '../../components/Toast.jsx'

const EMPTY_FORM = {
  name: '', email: '', password: '', studentId: '', rollNumber: '',
  departmentId: '', divisionId: '', academicYear: 2026, semester: 1, phone: '', address: '',
}

export default function Students() {
  const [students, setStudents] = useState([])
  const [departments, setDepartments] = useState([])
  const [divisions, setDivisions] = useState([])
  const [loading, setLoading] = useState(true)
  const [modalOpen, setModalOpen] = useState(false)
  const [form, setForm] = useState(EMPTY_FORM)
  const [saving, setSaving] = useState(false)
  const [filters, setFilters] = useState({ departmentId: '', divisionId: '', semester: '' })
  const { push } = useToast()

  const load = (activeFilters = filters) => {
    setLoading(true)
    const cleaned = Object.fromEntries(Object.entries(activeFilters).filter(([, v]) => v !== ''))
    getStudents(cleaned)
      .then(setStudents)
      .catch(() => push('Failed to load students', 'error'))
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    load()
    getDepartments().then(setDepartments)
    getDivisions().then(setDivisions)
  }, [])

  const handleFilterChange = (key, value) => {
    const next = { ...filters, [key]: value }
    setFilters(next)
    load(next)
  }

  const openCreate = () => {
    setForm({ ...EMPTY_FORM, departmentId: departments[0]?.id || '', divisionId: divisions[0]?.id || '' })
    setModalOpen(true)
  }

  const handleSave = async () => {
    if (!form.name || !form.email || !form.password || !form.studentId || !form.rollNumber || !form.departmentId || !form.divisionId) {
      push('Please fill in all required fields', 'error')
      return
    }
    setSaving(true)
    try {
      await createStudent({
        ...form,
        departmentId: Number(form.departmentId),
        divisionId: Number(form.divisionId),
        academicYear: Number(form.academicYear),
        semester: Number(form.semester),
      })
      push('Student created', 'success')
      setModalOpen(false)
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to create student', 'error')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (s) => {
    if (!window.confirm(`Delete student ${s.studentId} (${s.name})?`)) return
    try {
      await deleteStudent(s.id)
      push('Student deleted', 'success')
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to delete student', 'error')
    }
  }

  const filteredDivisions = form.departmentId
    ? divisions.filter((d) => d.departmentId === Number(form.departmentId))
    : divisions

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
        <div className="flex-1" />
        <button className="btn-primary" onClick={openCreate}>+ Add Student</button>
      </div>

      <div className="panel p-2">
        {loading ? (
          <Loader />
        ) : students.length === 0 ? (
          <EmptyState title="No students found" description="Try adjusting filters or add a new student." />
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Student ID</th>
                <th>Name</th>
                <th>Roll No.</th>
                <th>Department</th>
                <th>Division</th>
                <th>Sem</th>
                <th className="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {students.map((s) => (
                <tr key={s.id}>
                  <td className="font-mono text-slate-400">{s.studentId}</td>
                  <td className="text-slate-200 font-medium">{s.name}</td>
                  <td>{s.rollNumber}</td>
                  <td>{s.departmentName}</td>
                  <td>{s.divisionName}</td>
                  <td>{s.semester}</td>
                  <td className="text-right">
                    <button className="btn-danger" onClick={() => handleDelete(s)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title="Add Student"
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={handleSave} disabled={saving}>
              {saving ? 'Saving...' : 'Save'}
            </button>
          </>
        }
      >
        <div className="space-y-4 max-h-[60vh] overflow-y-auto pr-1">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="label-eyebrow block mb-2">Full Name</label>
              <input className="input-field" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
            </div>
            <div>
              <label className="label-eyebrow block mb-2">Email</label>
              <input type="email" className="input-field" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="label-eyebrow block mb-2">Password</label>
              <input type="password" className="input-field" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
            </div>
            <div>
              <label className="label-eyebrow block mb-2">Student ID</label>
              <input className="input-field" value={form.studentId} onChange={(e) => setForm({ ...form, studentId: e.target.value })} placeholder="IT2025006" />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="label-eyebrow block mb-2">Roll Number</label>
              <input className="input-field" value={form.rollNumber} onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} />
            </div>
            <div>
              <label className="label-eyebrow block mb-2">Phone</label>
              <input className="input-field" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="label-eyebrow block mb-2">Department</label>
              <select className="input-field" value={form.departmentId} onChange={(e) => setForm({ ...form, departmentId: e.target.value, divisionId: '' })}>
                {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
            </div>
            <div>
              <label className="label-eyebrow block mb-2">Division</label>
              <select className="input-field" value={form.divisionId} onChange={(e) => setForm({ ...form, divisionId: e.target.value })}>
                {filteredDivisions.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="label-eyebrow block mb-2">Academic Year</label>
              <input type="number" className="input-field" value={form.academicYear} onChange={(e) => setForm({ ...form, academicYear: e.target.value })} />
            </div>
            <div>
              <label className="label-eyebrow block mb-2">Semester</label>
              <select className="input-field" value={form.semester} onChange={(e) => setForm({ ...form, semester: e.target.value })}>
                {[1, 2, 3, 4, 5, 6, 7, 8].map((n) => <option key={n} value={n}>{n}</option>)}
              </select>
            </div>
          </div>
          <div>
            <label className="label-eyebrow block mb-2">Address</label>
            <input className="input-field" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
          </div>
        </div>
      </Modal>
    </div>
  )
}
