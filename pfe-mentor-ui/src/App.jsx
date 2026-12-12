import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import './css/App.css'
import Login from './components/Login'
import MentorLayout from './MentorLayout'
import Home from './components/Home'
import Archives from './components/Archives'

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path='/' element={<Navigate to='/mentor' replace />} />
        <Route path='/login' element={<Login />} />
        <Route path='/mentor' element={<MentorLayout />}>
          <Route index element={<Home />} />
          <Route path='archives' element={<Archives />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}
