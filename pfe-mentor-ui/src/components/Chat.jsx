import { useState } from 'react'
import { askQuestion } from '../services/chat.service'
import SourceList from './SourceList'

export default function Chat() {
  let [question, setQuestion] = useState('')
  let [result, setResult] = useState(null)   // { question, answer, sources }
  let [loading, setLoading] = useState(false)
  let [error, setError] = useState('')

  function handleSearch() {
    if (!question.trim()) return
    setLoading(true)
    setError('')
    askQuestion(question)
      .then(data => setResult({ question, ...data }))
      .catch(err => setError(err.message))
      .finally(() => setLoading(false))
  }

  return (
    <div className='chat'>
      <h2>Rechercher dans le contexte</h2>
      <div className='row'>
        <input value={question} placeholder='Posez votre question...'
          onChange={e => setQuestion(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && handleSearch()} />
        <button onClick={handleSearch} disabled={loading}>
          {loading ? 'Recherche...' : 'Rechercher'}
        </button>
      </div>
      {error && <p className='error'>{error}</p>}
      {result && (
        <div className='answer'>
          <p>{result.answer}</p>
          <SourceList sources={result.sources} onError={setError} />
        </div>
      )}
    </div>
  )
}
