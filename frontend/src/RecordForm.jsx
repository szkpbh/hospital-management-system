import { useState } from 'react'

const blank = () => ({ key: crypto.randomUUID(), medicine: '', dosage: '', duration: '' })

export default function RecordForm({ onSave }) {
  const [diagnosis, setDiagnosis] = useState('')
  const [notes, setNotes] = useState('')
  const [rows, setRows] = useState([blank()])
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  const change = (key, field, value) => setRows(rows.map(r => r.key === key ? { ...r, [field]: value } : r))

  async function submit(e) {
    e.preventDefault()
    setBusy(true); setMessage('')
    try {
      await onSave({ diagnosis, notes, prescriptions: rows.map(({ key, ...p }) => p) })
    } catch (err) { setMessage(err.message); setBusy(false) }
  }

  return (
    <form onSubmit={submit} className="space-y-2 text-sm">
      <input className="field" aria-label="Diagnosis" placeholder="Diagnosis" required maxLength={500}
        value={diagnosis} onChange={e => setDiagnosis(e.target.value)} />
      <textarea className="field" aria-label="Notes" placeholder="Notes (optional)" maxLength={2000}
        value={notes} onChange={e => setNotes(e.target.value)} />
      {rows.map(r => (
        <fieldset key={r.key} className="space-y-1 rounded-lg border border-slate-300 p-2">
          {['medicine', 'dosage', 'duration'].map(f => (
            <input key={f} className="field" aria-label={f} placeholder={f} required maxLength={255}
              value={r[f]} onChange={e => change(r.key, f, e.target.value)} />
          ))}
          {rows.length > 1 && (
            <button type="button" className="text-red-700" onClick={() => setRows(rows.filter(x => x.key !== r.key))}>Remove medicine</button>
          )}
        </fieldset>
      ))}
      <button type="button" className="text-teal underline" onClick={() => setRows([...rows, blank()])}>Add another medicine</button>
      <button className="btn w-full" disabled={busy}>Save record</button>
      <p role="status">{message}</p>
    </form>
  )
}
