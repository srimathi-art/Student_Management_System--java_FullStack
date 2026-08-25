import React, { useEffect, useState } from 'react'
import { getDepartments, createDepartment, updateDepartment, deleteDepartment } from '../../services/departmentService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import Modal from '../../components/Modal.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function Departments() {
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [name, setName] = useState('')
  const [saving, setSaving] = useState(false)
  const { push } = useToast()

  const load = () => {
    setLoading(true)
    getDepartments()
      .then(setDepartments)
      .catch(() => push('Failed to load departments', 'error'))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => {
    setEditing(null)
    setName('')
    setModalOpen(true)
  }

  const openEdit = (dept) => {
    setEditing(dept)
    setName(dept.name)
    setModalOpen(true)
  }

  const handleSave = async () => {
    if (!name.trim()) return
    setSaving(true)
    try {
      if (editing) {
        await updateDepartment(editing.id, { name })
        push('Department updated', 'success')
      } else {
        await createDepartment({ name })
        push('Department created', 'success')
      }
      setModalOpen(false)
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to save department', 'error')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (dept) => {
    if (!window.confirm(`Delete department "${dept.name}"? This cannot be undone.`)) return
    try {
      await deleteDepartment(dept.id)
      push('Department deleted', 'success')
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to delete department', 'error')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-end">
        <button className="btn-primary" onClick={openCreate}>+ Add Department</button>
      </div>

      <div className="panel p-2">
        {loading ? (
          <Loader />
        ) : departments.length === 0 ? (
          <EmptyState title="No departments yet" description="Add your first department to get started." />
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Name</th>
                <th>Divisions</th>
                <th>Students</th>
                <th className="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {departments.map((d) => (
                <tr key={d.id}>
                  <td className="text-slate-200 font-medium">{d.name}</td>
                  <td>{d.divisionCount ?? 0}</td>
                  <td>{d.studentCount ?? 0}</td>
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
        title={editing ? 'Edit Department' : 'Add Department'}
        footer={
          <>
            <button className="btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button className="btn-primary" onClick={handleSave} disabled={saving}>
              {saving ? 'Saving...' : 'Save'}
            </button>
          </>
        }
      >
        <div>
          <label className="label-eyebrow block mb-2">Department Name</label>
          <input
            className="input-field"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="e.g. Information Technology"
          />
        </div>
      </Modal>
    </div>
  )
}
