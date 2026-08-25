import React, { useEffect, useState } from 'react'
import { getDivisions, createDivision, updateDivision, deleteDivision } from '../../services/divisionService'
import { getDepartments } from '../../services/departmentService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import Modal from '../../components/Modal.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function Divisions() {
  const [divisions, setDivisions] = useState([])
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState({ name: '', departmentId: '' })
  const [saving, setSaving] = useState(false)
  const { push } = useToast()

  const load = () => {
    setLoading(true)
    Promise.all([getDivisions(), getDepartments()])
      .then(([divs, depts]) => {
        setDivisions(divs)
        setDepartments(depts)
      })
      .catch(() => push('Failed to load divisions', 'error'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => {
    setEditing(null)
    setForm({ name: '', departmentId: departments[0]?.id || '' })
    setModalOpen(true)
  }

  const openEdit = (div) => {
    setEditing(div)
    setForm({ name: div.name, departmentId: div.departmentId })
    setModalOpen(true)
  }

  const handleSave = async () => {
    if (!form.name.trim() || !form.departmentId) return
    setSaving(true)
    try {
      const payload = { name: form.name, departmentId: Number(form.departmentId) }
      if (editing) {
        await updateDivision(editing.id, payload)
        push('Division updated', 'success')
      } else {
        await createDivision(payload)
        push('Division created', 'success')
      }
      setModalOpen(false)
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to save division', 'error')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (div) => {
    if (!window.confirm(`Delete division "${div.name}"?`)) return
    try {
      await deleteDivision(div.id)
      push('Division deleted', 'success')
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to delete division', 'error')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-end">
        <button className="btn-primary" onClick={openCreate} disabled={departments.length === 0}>
          + Add Division
        </button>
      </div>

      <div className="panel p-2">
        {loading ? (
          <Loader />
        ) : divisions.length === 0 ? (
          <EmptyState title="No divisions yet" description="Add a division within a department." />
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Name</th>
                <th>Department</th>
                <th className="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {divisions.map((d) => (
                <tr key={d.id}>
                  <td className="text-slate-200 font-medium">{d.name}</td>
                  <td>{d.departmentName}</td>
                  <td className="text-right space-x-2">
                    <button className="btn-secondary !px-3 !py-1.5" onClick={() => openEdit(d)}>Edit</button>
                    <button className="btn-danger" onClick={() => handleDelete(d)}>Delete</button>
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
        title={editing ? 'Edit Division' : 'Add Division'}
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
            <label className="label-eyebrow block mb-2">Division Name</label>
            <input
              className="input-field"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              placeholder="e.g. A"
            />
          </div>
          <div>
            <label className="label-eyebrow block mb-2">Department</label>
            <select
              className="input-field"
              value={form.departmentId}
              onChange={(e) => setForm({ ...form, departmentId: e.target.value })}
            >
              {departments.map((d) => (
                <option key={d.id} value={d.id}>{d.name}</option>
              ))}
            </select>
          </div>
        </div>
      </Modal>
    </div>
  )
}
