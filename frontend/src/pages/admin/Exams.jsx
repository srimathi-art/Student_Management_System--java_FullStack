import React, { useEffect, useState } from 'react'
import { getExams, createExam, updateExam, deleteExam } from '../../services/examService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import Modal from '../../components/Modal.jsx'
import { useToast } from '../../components/Toast.jsx'

const EMPTY_FORM = { name: '', examDate: '', maxMarks: 20 }

export default function Exams() {
  const [exams, setExams] = useState([])
  const [loading, setLoading] = useState(true)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [saving, setSaving] = useState(false)
  const { push } = useToast()

  const load = () => {
    setLoading(true)
    getExams().then(setExams).catch(() => push('Failed to load exams', 'error')).finally(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => {
    setEditing(null)
    setForm(EMPTY_FORM)
    setModalOpen(true)
  }

  const openEdit = (exam) => {
    setEditing(exam)
    setForm({ name: exam.name, examDate: exam.examDate, maxMarks: exam.maxMarks })
    setModalOpen(true)
  }

  const handleSave = async () => {
    if (!form.name.trim() || !form.examDate || !form.maxMarks) return
    setSaving(true)
    try {
      const payload = { ...form, maxMarks: Number(form.maxMarks) }
      if (editing) {
        await updateExam(editing.id, payload)
        push('Exam updated', 'success')
      } else {
        await createExam(payload)
        push('Exam created', 'success')
      }
      setModalOpen(false)
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to save exam', 'error')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (exam) => {
    if (!window.confirm(`Delete exam "${exam.name}"?`)) return
    try {
      await deleteExam(exam.id)
      push('Exam deleted', 'success')
      load()
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to delete exam', 'error')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-end">
        <button className="btn-primary" onClick={openCreate}>+ Add Exam</button>
      </div>

      <div className="panel p-2">
        {loading ? (
          <Loader />
        ) : exams.length === 0 ? (
          <EmptyState title="No exams yet" description="Define exams like Internal Assessment 1, Model Exam, etc." />
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Name</th>
                <th>Date</th>
                <th>Max Marks</th>
                <th className="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {exams.map((e) => (
                <tr key={e.id}>
                  <td className="text-slate-200 font-medium">{e.name}</td>
                  <td>{e.examDate}</td>
                  <td>{e.maxMarks}</td>
                  <td className="text-right space-x-2">
                    <button className="btn-secondary !px-3 !py-1.5" onClick={() => openEdit(e)}>Edit</button>
                    <button className="btn-danger" onClick={() => handleDelete(e)}>Delete</button>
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
        title={editing ? 'Edit Exam' : 'Add Exam'}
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
            <label className="label-eyebrow block mb-2">Exam Name</label>
            <input className="input-field" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="e.g. Internal Assessment 1" />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="label-eyebrow block mb-2">Exam Date</label>
              <input type="date" className="input-field" value={form.examDate} onChange={(e) => setForm({ ...form, examDate: e.target.value })} />
            </div>
            <div>
              <label className="label-eyebrow block mb-2">Max Marks</label>
              <input type="number" className="input-field" value={form.maxMarks} onChange={(e) => setForm({ ...form, maxMarks: e.target.value })} />
            </div>
          </div>
        </div>
      </Modal>
    </div>
  )
}
