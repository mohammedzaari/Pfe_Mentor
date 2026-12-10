import { authHeaders } from './auth.service'

// GET /api/reports/{nom} : télécharge le rapport original
export function downloadReport(name) {
  return fetch('/api/reports/' + encodeURIComponent(name), {
    headers: authHeaders(),
  }).then(r => {
    if (!r.ok) throw new Error('Téléchargement impossible (' + r.status + ')')
    return r.blob()
  }).then(blob => {
    let url = URL.createObjectURL(blob)
    let a = document.createElement('a')
    a.href = url
    a.download = name
    a.click()
    URL.revokeObjectURL(url)
  })
}
