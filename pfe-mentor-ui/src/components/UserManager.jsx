import { useEffect, useState } from 'react'
import { createUser, deleteUser, listUsers } from '../services/users.service'
import { getCurrentUser } from '../services/auth.service'

// Panneau réservé à l'admin : créer, lister et supprimer les utilisateurs
export default function UserManager() {
  let [users, setUsers] = useState([])
  let [form, setForm] = useState({ username: '', password: '', role: 'user' })
  let [error, setError] = useState('')
  let [message, setMessage] = useState('')
  let me = getCurrentUser()

  function refresh() {
    listUsers()
      .then(data => setUsers(data))
      .catch(err => setError(err.message))
  }

  useEffect(() => {
    listUsers()
      .then(data => setUsers(data))
      .catch(err => setError(err.message))
  }, [])

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  function handleCreate() {
    setError('')
    setMessage('')
    createUser(form)
      .then(u => {
        setMessage('Utilisateur « ' + u.username + ' » créé')
        setForm({ username: '', password: '', role: 'user' })
        refresh()
      })
      .catch(err => setError(err.message))
  }

  function handleDelete(id) {
    setError('')
    setMessage('')
    deleteUser(id)
      .then(() => refresh())
      .catch(err => setError(err.message))
  }

  let list = users.map(u => (
    <li key={u.id}>
      <span>{u.username} <em className='muted'>({u.role})</em></span>
      <span className='actions'>
        <button className='danger' disabled={u.username === me?.username}
          onClick={() => handleDelete(u.id)}>Supprimer</button>
      </span>
    </li>
  ))

  return (
    <section className='context'>
      <h2>Utilisateurs (admin)</h2>
      <div className='row'>
        <input name='username' placeholder='Nom d’utilisateur'
          value={form.username} onChange={handleChange} />
        <input name='password' type='password' placeholder='Mot de passe'
          value={form.password} onChange={handleChange} />
        <select name='role' value={form.role} onChange={handleChange}>
          <option value='user'>user</option>
          <option value='admin'>admin</option>
        </select>
        <button onClick={handleCreate}>Ajouter</button>
      </div>
      {error && <p className='error'>{error}</p>}
      {message && <p className='success'>{message}</p>}
      <ul className='files'>{list}</ul>
    </section>
  )
}
