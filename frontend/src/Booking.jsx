import { useEffect, useState } from 'react'
import { api } from './api'

// 09:00 to 16:30, matching the backend rule
const SLOTS = Array.from({ length: 16 }, (_, i) => `${String(9 + Math.floor(i / 2)).padStart(2, '0')}:${i % 2 ? '30' : '00'}`)

export default function Booking({ onBooked }) {
  const [doctors, setDoctors] = useState([])
  const [doctorId, setDoctorId] = useState('')
  const [date, setDate] = useState('')
  const [message, setMessage] = useState('')
  const [search, setSearch] = useState('')

  useEffect(() => { setDoctorId(''); api('/doctors?q=' + encodeURIComponent(search)).then(setDoctors).catch(e => setMessage(e.message)) }, [search])

  async function book(time) {
    try {
      await api('/appointments', { method: 'POST', body: { doctorId: Number(doctorId), startTime: `${date}T${time}:00` } })
      setMessage(`Booked ${date} at ${time}`); onBooked()
    } catch (e) { setMessage(e.message) }
  }

  return (
    <section className="panel space-y-3">
      <h2 className="text-xl font-semibold">Book a visit</h2>
      <input aria-label="Search doctors" placeholder="Search by name or specialisation" className="field" value={search} onChange={e => setSearch(e.target.value)} />
      <select aria-label="Doctor" className="field" value={doctorId} onChange={e => setDoctorId(e.target.value)}>
        <option value="">Choose a doctor</option>
        {doctors.map(d => <option key={d.id} value={d.id}>{d.name}, {d.specialisation}</option>)}
      </select>
      <input aria-label="Date" type="date" className="field" value={date} onChange={e => setDate(e.target.value)} />
      <div className="grid grid-cols-4 gap-2">
        {SLOTS.map(t => (
          <button key={t} disabled={!doctorId || !date} onClick={() => book(t)}
            className="rounded-lg border border-teal py-2 text-sm hover:bg-teal hover:text-white disabled:opacity-40">{t}</button>
        ))}
      </div>
      <p role="status" className="text-sm">{message}</p>
    </section>
  )
}
