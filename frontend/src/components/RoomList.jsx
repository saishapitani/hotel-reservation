import React, { useState } from 'react'
import api from '../api/api'

export default function RoomList({ rooms }){
  const [checkIn, setIn] = useState('2025-12-20')
  const [checkOut, setOut] = useState('2025-12-22')
  const [guests, setGuests] = useState(2)

  const reserve = async (hotelRoomId) => {
    try {
      await api.post('/api/me/reservations', { hotelRoomId, noOfGuests: guests, checkIn, checkOut })
      alert('Reserved! Open My Reservations below.')
    } catch { alert('Reserve failed') }
  }
  return (<div>
    <div style={{display:'flex', gap:8}}>
      <input type='date' value={checkIn} onChange={e=>setIn(e.target.value)} />
      <input type='date' value={checkOut} onChange={e=>setOut(e.target.value)} />
      <input type='number' min={1} value={guests} onChange={e=>setGuests(parseInt(e.target.value||'1'))} />
    </div>
    <table border='1' cellPadding='6' style={{marginTop:8}}>
      <thead><tr><th>Type</th><th>Price</th><th>Total</th><th>Action</th></tr></thead>
      <tbody>
        {rooms.map(r => <tr key={r.hotelRoomId}>
          <td>{r.roomType}</td><td>${r.price}</td><td>{r.totalRooms}</td>
          <td><button onClick={()=>reserve(r.hotelRoomId)}>Reserve</button></td>
        </tr>)}
      </tbody>
    </table>
  </div>)
}
