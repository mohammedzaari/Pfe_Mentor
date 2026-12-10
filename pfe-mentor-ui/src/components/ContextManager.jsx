import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import { getCurrentUser } from '../services/auth.service'
import { ingestFiles, listSources, removeSource } from '../services/ingestion.service'

export default function ContextManager() {
  let [files, setFiles] = useState([])
  let [indexed, setIndexed] = useState([])   // noms des rapports du contexte
  let [loading, setLoading] = useState(false)
  let [error, setError] = useState('')
  let user = getCurrentUser()

  function refresh() {
    listSources()
      .then(data => setIndexed(data))
      .catch(err => setError(err.message))
  }

  useEffect(() => {
    listSources()
      .then(data => setIndexed(data))
      .catch(err => setError(err.message))
  }, [])

  // Réservé au rôle admin
  if (user?.role !== 'admin') return <Navigate to='/mentor' replace />

  function handleUpload() {
    if (files.length === 0) return
    setLoading(true)
    setError('')
    ingestFiles(files)
      .then(() => {
        setFiles([])
        refresh()
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }

  function handleRemove(source) {
    removeSource(source)
      .then(() => refresh())
      .catch(err => setError(err.message))
  }

  let list = indexed.map(name => (
    <li key={name}>
      {name}
      <button onClick={() => handleRemove(name)}>Supprimer</button>
    </li>
  ))

  return (
    <div className='context'>
      <h2>Ajouter du contexte</h2>
      <div className='row'>
        <input type='file' multiple accept='.pdf'
          onChange={e => setFiles(Array.from(e.target.files))} />
        <button onClick={handleUpload} disabled={loading || files.length === 0}>
          {loading ? 'Indexation...' : 'Indexer'}
        </button>
      </div>
      {error && <p className='error'>{error}</p>}
      <ul>{list}</ul>
    </div>
  )
}
