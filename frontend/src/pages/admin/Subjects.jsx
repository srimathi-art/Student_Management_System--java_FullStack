import React, { useEffect, useState } from 'react'
import { getSubjects, createSubject, updateSubject, deleteSubject } from '../../services/subjectService'
import { getDepartments } from '../../services/departmentService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import Modal from '../../components/Modal.jsx'
import { useToast } from '../../components/Toast.jsx'

const EMPTY_FORM = { code: '', name: '', departmentId: '', semester: 1 }

export default function Subjects() {
  const [subjects, setSubjects] = useState([])
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [saving, setSaving] = useState(false)
  const { push } = useToast()

  const load = () => {
    setLoading(true)
    Promise.all([getSubjects(), getDepartments()])
      .then(([subs, depts]) => {
        setSubjects(subs)
        setDepartments(depts)
      })
      .catch(() => push('Failed to load subjects', 'error'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => {
    setEditing(null)
    setForm({ ...EMPTY_FORM, departmentId: departments[0]?.id || '' })
    setModalOpen(true)
  }

  const openEdit = (s) => {
    setEditing(s)
    setForm({ code: s.code, name: s.name, departmentId: s.departmentId, semester: s.semester })
    setModalOpen(true)
  }

  const handleSave = async () => {
    if (!form.code.trim() || !form.name.trim() || !form.departmentId) return
    setSaving(true)
    try {
      const payload = { ...form, departmentId: Number(form.departmentId), semester: Number(form.semester) }
      if (editing) {
        await updateSubject(editing.id, payload)
        push('Subject updated', 'success')
      } else {
        await createSubject(payload)
        push('Subject created', 'success')
      }
      setModalOpen(false)
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to save subject', 'error')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (s) => {
    if (!window.confirm(`Delete subject "${s.name}"?`)) return
    try {
      await deleteSubject(s.id)
      push('Subject deleted', 'success')
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to delete subject', 'error')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-end">
        <button className="btn-primary" onClick={openCreate} disabled={departments.length === 0}>
          + Add Subject
        </button>
      </div>

      <div className="panel p-2">
        {loading ? (
          <Loader />
        ) : subjects.length === 0 ? (
          <EmptyState title="No subjects yet" description="Add subjects for each department and semester." />
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Code</th>
                <th>Name</th>
                <th>Department</th>
                <th>Semester</th>
                <th className="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {subjects.map((s) => (
                <tr key={s.id}>
                  <td className="font-mono text-slate-400">{s.code}</td>
                  <td className="text-slate-200 font-medium">{s.name}</td>
                  <td>{s.departmentName}</td>
                  <td>{s.semester}</td>
                  <td className="text-right space-x-2">
                    <button className="btn-secondary !px-3 !py-1.5" onClick={() => openEdit(s)}>Edit</button>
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
        title={editing ? 'Edit Subject' : 'Add Subject'}
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={handleSave} disabled={saving}>
              {saving ? 'Saving...' : 'Save'}
            </button>
          </>
        }
      >
        <div className="space-y-4">
          <div>
            <label className="label-eyebrow block mb-2">Subject Code</label>
            <input className="input-field" value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} placeholder="e.g. IT501" />
          </div>
          <div>
            <label className="label-eyebrow block mb-2">Subject Name</label>
            <input className="input-field" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="e.g. Database Management Systems" />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="label-eyebrow block mb-2">Department</label>
              <select className="input-field" value={form.departmentId} onChange={(e) => setForm({ ...form, departmentId: e.target.value })}>
                {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
            </div>
            <div>
              <label className="label-eyebrow block mb-2">Semester</label>
              <select className="input-field" value={form.semester} onChange={(e) => setForm({ ...form, semester: e.target.value })}>
                {[1, 2, 3, 4, 5, 6, 7, 8].map((n) => <option key={n} value={n}>{n}</option>)}
              </select>
            </div>
          </div>
        </div>
      </Modal>
    </div>
  )
}
