import { authHeaders } from './auth.service'
import { checkResponse } from './http'

// POST /api/ingest : multipart avec un ou plusieurs PDF dans le champ files.
export function ingestFiles(files) {
  const form = new FormData()
  files.forEach(file => form.append('files', file))
  return fetch('/api/ingest', { method: 'POST', headers: authHeaders(), body: form })
    .then(response => checkResponse(response, 'Indexation impossible'))
    .then(response => response.json())
}
