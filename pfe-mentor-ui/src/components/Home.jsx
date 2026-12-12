import { getCurrentUser } from '../services/auth.service'
import Chat from './Chat'
import ContextManager from './ContextManager'
import UserManager from './UserManager'

// Page principale : l'admin voit en plus le panneau d'ajout de contexte
export default function Home() {
  let user = getCurrentUser()
  return (
    <>
      {user?.role === 'admin' && <ContextManager />}
      {user?.role === 'admin' && <UserManager />}
      <Chat />
    </>
  )
}
