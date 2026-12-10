import { Link, Navigate, Outlet, useNavigate } from 'react-router-dom'
import { getCurrentUser, logout } from './services/auth.service'

export default function MentorLayout() {
  let navigate = useNavigate()
  let user = getCurrentUser()

  // Page protégée : sans utilisateur connecté, retour à la connexion
  if (!user) return <Navigate to='/login' replace />

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <div className='mentor-layout'>
      <header>
        <h1>PFE Mentor</h1>
        <nav>
          <Link to='.'>Rechercher</Link>
          {user.role === 'admin' && <Link to='context'>Contexte</Link>}
          <span className='user'>{user.username} ({user.role})</span>
          <button onClick={handleLogout}>Déconnexion</button>
        </nav>
      </header>
      <main>
        <Outlet />
      </main>
      <footer></footer>
    </div>
  )
}
