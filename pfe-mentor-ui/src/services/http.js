// Vérifie une réponse HTTP et lève une erreur avec un message lisible
export function checkResponse(r, fallback) {
  if (r.ok) return r
  return r.text().then(text => {
    let message
    try { message = JSON.parse(text).message } catch { message = undefined }
    if (!message) {
      if (r.status === 401) message = 'Session expirée : reconnectez-vous'
      else if (r.status === 403) message = 'Action réservée à l’administrateur'
      else if (r.status === 413) message = 'Fichier trop volumineux'
      else if (r.status === 502 || r.status === 504) message = 'Le serveur ne répond pas (indexation trop longue ou backend arrêté)'
      else message = fallback + ' (' + r.status + ')'
    }
    throw new Error(message)
  })
}
