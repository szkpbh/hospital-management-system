import { useState } from 'react'

export const Icon = ({ name }) => <span className="material-symbols-rounded" aria-hidden="true">{name}</span>

// One form component for login, register, add doctor and medical record
export function Form({ fields, label, onSubmit }) {
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  async function submit(e) {
    e.preventDefault()
    const form = e.target
    setBusy(true); setMessage('')
    try { await onSubmit(Object.fromEntries(new FormData(form))); form.reset(); setMessage('Done') }
    catch (err) { setMessage(err.message) }
    finally { setBusy(false) }
  }
  return (
    <form onSubmit={submit} className="space-y-3">
      {fields.map(([name, text, type = 'text']) => (
        <label key={name} className="block text-sm">{text}
          <input className="field mt-1" name={name} type={type} required minLength={name === 'password' ? 8 : undefined} />
        </label>
      ))}
      <button className="btn w-full" disabled={busy}>{label}</button>
      <p role="status" className="text-sm">{message}</p>
    </form>
  )
}
