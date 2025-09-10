import React, { useState } from 'react'
import api from '../api/api'
import RoomList from './RoomList'

export default function HotelSearch(){
  const [zip,setZip]=useState('20147')
  const [hotels,setHotels]=useState([])
  const [rooms,setRooms]=useState([])

  const search = async () => {
    const { data } = await api.get('/api/hotels/search', { params: { zipcode: zip }})
    setHotels(data); setRooms([])
  }
  const selectHotel = async (id) => {
    const { data } = await api.get(`/api/hotels/${id}/rooms`)
    setRooms(data)
  }
  return (<div style={{marginTop:12}}>
    <div><input value={zip} onChange={e=>setZip(e.target.value)} /><button onClick={search}>Search</button></div>
    <ul>{hotels.map(h => <li key={h.id}><button onClick={()=>selectHotel(h.id)}>{h.name} - {h.city}</button></li>)}</ul>
    {rooms.length>0 && <RoomList rooms={rooms}/>}
  </div>)
}
