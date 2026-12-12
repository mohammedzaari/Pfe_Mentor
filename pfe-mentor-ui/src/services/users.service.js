import { authHeaders } from './auth.service'
import { checkResponse } from './http'

// GET /api/users  ->  [{ id, username, role }]
export function listUsers() {
  return fetch('/api/users', { headers: authHeaders() })
    .then(r => checkResponse(r, 'Liste des utilisateurs impossible'))
    .then(r => r.json())
}

// POST /api/users  { username, password, role }
export function createUser(user) {
  return fetch('/api/users', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...authHeaders() },
    body: JSON.stringify(user),
  }).then(r => checkResponse(r, 'Création impossible'))
    .then(r => r.json())
}

// DELETE /api/users/{id}
export function deleteUser(id) {
  return fetch('/api/users/' + id, {
    method: 'DELETE',
    headers: authHeaders(),
  }).then(r => checkResponse(r, 'Suppression impossible'))
}
