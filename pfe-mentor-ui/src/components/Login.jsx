import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { login } from '../services/auth.service'

export default function Login() {
  let [form, setForm] = useState({ username: '', password: '' })
  let [error, setError] = useState('')
  let navigate = useNavigate()

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  function handleSubmit() {
    login(form.username, form.password)
      .then(() => navigate('/mentor'))
      .catch(err => setError(err.message))
  }

  return (
    <div className='login'>
      <h1>PFE Mentor</h1>
      <input name='username' placeholder='Utilisateur'
        value={form.username} onChange={handleChange} />
      <input name='password' type='password' placeholder='Mot de passe'
        value={form.password} onChange={handleChange} />
      <button onClick={handleSubmit}>Se connecter</button>
      {error && <p className='error'>{error}</p>}
    </div>
  )
}
