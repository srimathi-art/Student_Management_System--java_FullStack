import React, { useEffect, useState } from 'react'
import { getMarksByStudent, createMarks } from '../../services/marksService'
import { getStudents } from '../../services/studentService'
import { getSubjects } from '../../services/subjectService'
import { getExams } from '../../services/examService'
import Loader from '../../components/Loader.jsx'
import EmptyState from '../../components/EmptyState.jsx'
import Modal from '../../components/Modal.jsx'
import { useToast } from '../../components/Toast.jsx'

export default function Marks() {
  const [students, setStudents] = useState([])
  const [subjects, setSubjects] = useState([])
  const [exams, setExams] = useState([])
  const [selectedStudent, setSelectedStudent] = useState('')
  const [marks, setMarks] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [form, setForm] = useState({ subjectId: '', examId: '', marksObtained: '' })
  const [saving, setSaving] = useState(false)
  const { push } = useToast()

  useEffect(() => {
    getStudents().then(setStudents)
    getSubjects().then(setSubjects)
    getExams().then(setExams)
  }, [])

  useEffect(() => {
    if (!selectedStudent) {
      setMarks([])
      return
    }
    setLoading(true)
    getMarksByStudent(selectedStudent)
      .then(setMarks)
      .catch(() => push('Failed to load marks', 'error'))
      .finally(() => setLoading(false))
  }, [selectedStudent])

  const currentStudent = students.find((s) => s.studentId === selectedStudent)

  const openCreate = () => {
    setForm({ subjectId: subjects[0]?.id || '', examId: exams[0]?.id || '', marksObtained: '' })
    setModalOpen(true)
  }

  const handleSave = async () => {
    if (!currentStudent || !form.subjectId || !form.examId || form.marksObtained === '') return
    setSaving(true)
    try {
      await createMarks({
        studentId: currentStudent.id,
        subjectId: Number(form.subjectId),
        examId: Number(form.examId),
        marksObtained: Number(form.marksObtained),
      })
      push('Marks recorded', 'success')
      setModalOpen(false)
      getMarksByStudent(selectedStudent).then(setMarks)
    } catch (err) {
      push(err?.response?.data?.message || 'Failed to record marks', 'error')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="space-y-6">
      <div className="panel p-4 flex flex-wrap items-center gap-3">
        <select className="input-field !w-auto min-w-[240px]" value={selectedStudent} onChange={(e) => setSelectedStudent(e.target.value)}>
          <option value="">Select a student...</option>
          {students.map((s) => (
            <option key={s.id} value={s.studentId}>{s.studentId} - {s.name}</option>
          ))}
        </select>
        <div className="flex-1" />
        <button className="btn-primary" onClick={openCreate} disabled={!selectedStudent}>+ Add Marks</button>
      </div>

      <div className="panel p-2 min-h-[200px]">
        {!selectedStudent ? (
          <EmptyState title="Select a student" description="Choose a student above to view or record their marks." />
        ) : loading ? (
          <Loader />
        ) : marks.length === 0 ? (
          <EmptyState title="No marks recorded" description="Add marks for this student using the button above." />
        ) : (
          <table className="table-shell">
            <thead>
              <tr>
                <th>Subject</th>
                <th>Exam</th>
                <th>Marks</th>
                <th>Max Marks</th>
                <th>Percentage</th>
              </tr>
            </thead>
            <tbody>
              {marks.map((m) => (
                <tr key={m.id}>
                  <td className="text-slate-200 font-medium">{m.subjectName}</td>
                  <td>{m.examName}</td>
                  <td>{m.marksObtained}</td>
                  <td>{m.maxMarks}</td>
                  <td className="text-signal-teal font-semibold">{m.percentage}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title={`Add Marks - ${currentStudent?.name || ''}`}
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
            <label className="label-eyebrow block mb-2">Subject</label>
            <select className="input-field" value={form.subjectId} onChange={(e) => setForm({ ...form, subjectId: e.target.value })}>
              {subjects.map((s) => <option key={s.id} value={s.id}>{s.code} - {s.name}</option>)}
            </select>
          </div>
          <div>
            <label className="label-eyebrow block mb-2">Exam</label>
            <select className="input-field" value={form.examId} onChange={(e) => setForm({ ...form, examId: e.target.value })}>
              {exams.map((e) => <option key={e.id} value={e.id}>{e.name} (max {e.maxMarks})</option>)}
            </select>
          </div>
          <div>
            <label className="label-eyebrow block mb-2">Marks Obtained</label>
            <input type="number" className="input-field" value={form.marksObtained} onChange={(e) => setForm({ ...form, marksObtained: e.target.value })} />
          </div>
        </div>
      </Modal>
    </div>
  )
}
