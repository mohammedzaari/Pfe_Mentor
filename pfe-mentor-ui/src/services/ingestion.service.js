import { authHeaders } from './auth.service'

// GET /api/sources  ->  ['rapport1.pdf', ...]
export function listSources() {
  return fetch('/api/sources', { headers: authHeaders() }).then(r => {
    if (!r.ok) throw new Error('Liste impossible (' + r.status + ')')
    return r.json()
  })
}

// POST /api/ingest (multipart, champ "files")  ->  [{ source, chunks }]
export function ingestFiles(files) {
  let form = new FormData()
  files.forEach(f => form.append('files', f))
  return fetch('/api/ingest', {
    method: 'POST',
    headers: authHeaders(),
    body: form,
  }).then(r => {
    if (!r.ok) throw new Error('Indexation impossible (' + r.status + ')')
    return r.json()
  })
}

// DELETE /api/ingest?source=nom.pdf
export function removeSource(source) {
  return fetch('/api/ingest?source=' + encodeURIComponent(source), {
    method: 'DELETE',
    headers: authHeaders(),
  }).then(r => {
    if (!r.ok) throw new Error('Suppression impossible (' + r.status + ')')
  })
}
