import React, { useEffect, useState } from 'react'
import api from '../api/api'

export default function ReservationsTabs(){
  const [res,setRes] = useState({active:[],inactive:[]})
  const load = async () => { const { data } = await api.get('/api/me/reservations'); setRes(data) }
  useEffect(()=>{ load() }, [])
  const cancel = async (id) => { await api.post(`/api/me/reservations/${id}/cancel`); load() }
  return (<div style={{marginTop:12}}>
    <h3>My Reservations</h3>
    <h4>Active</h4>
    <ul>{res.active.map(r => <li key={r.id}>{r.hotelName} · {r.roomType} · {r.checkIn}→{r.checkOut} · {r.status} <button onClick={()=>cancel(r.id)}>Cancel</button></li>)}</ul>
    <h4>Inactive</h4>
    <ul>{res.inactive.map(r => <li key={r.id}>{r.hotelName} · {r.roomType} · {r.checkIn}→{r.checkOut} · {r.status}</li>)}</ul>
  </div>)
}
