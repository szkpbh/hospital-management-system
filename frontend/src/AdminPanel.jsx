import { useEffect, useState } from 'react'
import { api } from './api'
import { Form } from './ui'

export default function AdminPanel() {
  const [users, setUsers] = useState([])
  const [message, setMessage] = useState('')
  const load = () => api('/admin/users').then(setUsers).catch(e => setMessage(e.message))
  useEffect(() => { load() }, [])

  async function add(v) {
    await api('/admin/doctors', { method: 'POST', body: v })
    load()
  }
  async function specialise(e, id) {
    e.preventDefault()
    const specialisation = new FormData(e.target).get('s')
    try {
      await api(`/admin/doctors/${id}/specialisation`, { method: 'PUT', body: { specialisation } })
      setMessage('Specialisation saved')
    } catch (err) { setMessage(err.message) }
  }

  return (
    <div className="grid items-start gap-5 md:grid-cols-2">
      <section className="panel">
        <h2 className="mb-3 text-xl font-semibold">Add a doctor</h2>
        <Form label="Add doctor" onSubmit={add}
          fields={[['name', 'Full name'], ['email', 'Email', 'email'], ['password', 'Password', 'password']]} />
      </section>
      <section className="panel space-y-3">
        <h2 className="text-xl font-semibold">Users ({users.length})</h2>
        <p role="status" className="text-sm">{message}</p>
        {users.map(u => (
          <div key={u.id} className="text-sm">
            <p>{u.name}, {u.role.toLowerCase()}, {u.email}</p>
            {u.role === 'DOCTOR' && (
              <form className="mt-1 flex gap-2" onSubmit={e => specialise(e, u.id)}>
                <input name="s" required maxLength={80} aria-label={`Specialisation for ${u.name}`} placeholder="Specialisation" className="field" />
                <button className="btn">Save</button>
              </form>
            )}
          </div>
        ))}
      </section>
    </div>
  )
}
