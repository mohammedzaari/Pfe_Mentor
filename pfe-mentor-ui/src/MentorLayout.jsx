import { Navigate, Outlet, useNavigate, NavLink } from 'react-router-dom'
import { getCurrentUser, logout } from './services/auth.service'

export default function MentorLayout() {
  const navigate = useNavigate()
  const user = getCurrentUser()

  if (!user) return <Navigate to='/login' replace />

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <div className='mentor-layout'>
      <aside className='app-sidebar'>
        <div className='brand-mark'>
          <span className='brand-icon'>✦</span>
          <div><h1>PFE Mentor</h1><p>Votre copilote académique</p></div>
        </div>
        <div className='nav-caption'>ESPACE DE TRAVAIL</div>
        <nav className='side-nav' aria-label='Navigation principale'>
          <NavLink to='/mentor' end><span className='nav-icon'>⌂</span>Assistant IA</NavLink>
          <NavLink to='/mentor/archives'><span className='nav-icon'>▤</span>Archives</NavLink>
        </nav>
        <div className='sidebar-bottom'>
          <div className='help-card'><span>✧</span><div><strong>Un coup de main ?</strong><small>Votre espace de travail PFE</small></div></div>
          <div className='sidebar-user'><div className='avatar'>{(user.username || 'U').slice(0, 1).toUpperCase()}</div><div className='user-meta'><strong>{user.username}</strong><small>{user.role}</small></div><button className='logout-button' onClick={handleLogout} title='Déconnexion' aria-label='Déconnexion'>↗</button></div>
        </div>
      </aside>
      <div className='app-main'>
        <header className='topbar'><div className='breadcrumb'><span>Workspace</span><b>/</b><strong>PFE Mentor</strong></div><div className='topbar-status'><span className='status-dot'></span>Services disponibles</div></header>
        <main><Outlet /></main>
        <footer className='app-footer'>PFE Mentor <span>·</span> Un meilleur accompagnement pour votre mémoire.</footer>
      </div>
    </div>
  )
}
