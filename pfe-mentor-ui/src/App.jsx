import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import './css/App.css'
import Login from './components/Login'
import MentorLayout from './MentorLayout'
import Chat from './components/Chat'
import ContextManager from './components/ContextManager'

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path='/' element={<Navigate to='/mentor' replace />} />
        <Route path='/login' element={<Login />} />
        <Route path='/mentor' element={<MentorLayout />}>
          <Route index element={<Chat />} />
          <Route path='context' element={<ContextManager />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}
