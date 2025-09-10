import React, { useState } from 'react'
import api from '../api/api'

export default function LoginForm({ onSuccess }){
  const [email,setEmail] = useState('user@example.com')
  const [password,setPassword] = useState('password')
  const [register,setRegister] = useState(false)
  const submit = async () => {
    try {
      const path = register? '/api/auth/register' : '/api/auth/login'
      const { data } = await api.post(path, { email, password })
      localStorage.setItem('token', data.token); onSuccess()
    } catch { alert('Auth failed') }
  }
  return (<div style={{display:'flex', gap:8}}>
    <input value={email} onChange={e=>setEmail(e.target.value)} placeholder='email' />
    <input type='password' value={password} onChange={e=>setPassword(e.target.value)} placeholder='password' />
    <label><input type='checkbox' checked={register} onChange={e=>setRegister(e.target.checked)} /> Register</label>
    <button onClick={submit}>{register? 'Sign Up' : 'Login'}</button>
  </div>)
}
