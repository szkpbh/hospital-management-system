import { useCallback, useEffect, useState } from 'react'
import { api, roleOf } from './api'
import { Form, Icon } from './ui'
import Booking from './Booking'
import Visit from './Visit'

const LOGIN = [['email', 'Email', 'email'], ['password', 'Password', 'password']]
const NAMED = [['name', 'Full name'], ...LOGIN]

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const [joining, setJoining] = useState(false)
  const [visits, setVisits] = useState([])
  const [error, setError] = useState('')
  const role = token && roleOf(token)

  const load = useCallback(() => {
    api('/appointments').then(setVisits).catch(e => setError(e.message))
  }, [])
  useEffect(() => { if (token) load() }, [token, load])

  async function enter(values) {
    if (joining) await api('/auth/register', { method: 'POST', body: values })
    const { token } = await api('/auth/login', { method: 'POST', body: values })
    localStorage.setItem('token', token); setToken(token)
  }
  const logout = () => { localStorage.removeItem('token'); setToken(null); setVisits([]) }
  const brand = <h1 className="flex items-center gap-2 text-2xl font-semibold text-teal"><Icon name="local_hospital" /> CareSlot</h1>

  if (!token) return (
    <main className="mx-auto max-w-sm space-y-4 p-6 pt-16">
      {brand}
      <div className="panel">
        <Form key={joining} fields={joining ? NAMED : LOGIN} label={joining ? 'Create account' : 'Log in'} onSubmit={enter} />
        <button className="text-sm text-teal underline" onClick={() => setJoining(!joining)}>
          {joining ? 'I already have an account' : 'Register as a patient'}
        </button>
      </div>
    </main>
  )

  return (
    <main className="mx-auto max-w-4xl space-y-5 p-4">
      <header className="flex justify-between">{brand}<button onClick={logout}><Icon name="logout" /> Log out</button></header>
      {error && <p role="alert">{error}</p>}
      {role === 'ADMIN' ? (
        <section className="panel max-w-sm">
          <h2 className="mb-3 text-xl font-semibold">Add a doctor</h2>
          <Form fields={NAMED} label="Add doctor" onSubmit={v => api('/admin/doctors', { method: 'POST', body: v })} />
        </section>
      ) : (
        <div className="grid items-start gap-5 md:grid-cols-2">
          {role === 'PATIENT' && <Booking onBooked={load} />}
          <section className="space-y-3">
            <h2 className="text-xl font-semibold">Your appointments</h2>
            {!visits.length && <p>No appointments yet.</p>}
            <ul className="space-y-3">
              {[...visits].sort((x, y) => x.startTime.localeCompare(y.startTime))
                .map(a => <Visit key={a.id} a={a} role={role} reload={load} />)}
            </ul>
          </section>
        </div>
      )}
    </main>
  )
}
