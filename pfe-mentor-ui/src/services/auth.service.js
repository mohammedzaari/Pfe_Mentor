const KEY = 'pfe-mentor-user'

// Connexion : le backend valide les identifiants (HTTP Basic) et renvoie le rôle
export function login(username, password) {
  let token = btoa(unescape(encodeURIComponent(username + ':' + password)))
  return fetch('/api/auth/me', {
    headers: { Authorization: 'Basic ' + token },
  }).then(r => {
    if (r.status === 401) throw new Error('Identifiants incorrects')
    if (!r.ok) throw new Error('Serveur indisponible (' + r.status + ')')
    return r.json()
  }).then(me => {
    let user = { username: me.username, role: me.role, token }
    sessionStorage.setItem(KEY, JSON.stringify(user))
    return user
  })
}

export function logout() {
  sessionStorage.removeItem(KEY)
}

export function getCurrentUser() {
  let s = sessionStorage.getItem(KEY)
  return s ? JSON.parse(s) : null
}

// En-tête à joindre à chaque appel de l'API
export function authHeaders() {
  let user = getCurrentUser()
  return user ? { Authorization: 'Basic ' + user.token } : {}
}
