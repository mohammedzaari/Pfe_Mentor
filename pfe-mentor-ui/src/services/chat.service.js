import { authHeaders } from './auth.service'

// POST /api/chat  ->  { answer, sources }
export function askQuestion(question) {
  return fetch('/api/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...authHeaders() },
    body: JSON.stringify({ question }),
  }).then(r => {
    if (!r.ok) throw new Error('Erreur du serveur (' + r.status + ')')
    return r.json()
  })
}
