import { useState } from 'react'
import { api } from './api'
import { Form, Icon } from './ui'

export default function Visit({ a, role, reload }) {
  const [record, setRecord] = useState(null)
  const [writing, setWriting] = useState(false)
  const [message, setMessage] = useState('')
  const url = `/appointments/${a.id}`
  const run = fn => fn().catch(e => setMessage(e.message))
  const view = () => run(async () => { setMessage(''); setRecord(await api(url + '/record')) })
  const cancel = () => run(async () => { await api(url, { method: 'DELETE' }); reload() })
  const save = async v => {
    await api(url + '/record', { method: 'POST', body: { diagnosis: v.diagnosis,
      prescriptions: [{ medicine: v.medicine, dosage: v.dosage, duration: v.duration }] } })
    setWriting(false); setMessage('Record saved')
  }
  const past = new Date(a.startTime) <= new Date()

  return (
    <li className="panel space-y-2">
      <p className="font-semibold">{new Date(a.startTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</p>
      <p className="text-sm">{role === 'DOCTOR' ? a.patient : a.doctor}, {a.status.toLowerCase()}</p>
      {a.status === 'BOOKED' && (
        <div className="flex gap-4 text-sm text-teal">
          <button onClick={view}><Icon name="description" /> View record</button>
          {role === 'DOCTOR' && past && <button onClick={() => setWriting(!writing)}><Icon name="edit" /> Add record</button>}
          {!past && <button onClick={cancel}><Icon name="event_busy" /> Cancel visit</button>}
        </div>
      )}
      {record && <p className="text-sm">{record.diagnosis}: {record.prescriptions.map(p => `${p.medicine}, ${p.dosage}, ${p.duration}`).join('; ')}</p>}
      {writing && <Form label="Save record" onSubmit={save} fields={[['diagnosis', 'Diagnosis'], ['medicine', 'Medicine'], ['dosage', 'Dosage'], ['duration', 'Duration']]} />}
      <p role="status" className="text-sm">{message}</p>
    </li>
  )
}
