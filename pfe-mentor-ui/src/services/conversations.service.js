import { authHeaders } from './auth.service'
import { checkResponse } from './http'
const api = '/api/conversations'
export const listConversations = () => fetch(api,{headers:authHeaders()}).then(r=>checkResponse(r,'Chargement impossible')).then(r=>r.json())
export const createConversation = () => fetch(api,{method:'POST',headers:authHeaders()}).then(r=>checkResponse(r,'Création impossible')).then(r=>r.json())
export const getMessages = id => fetch(`${api}/${id}/messages`,{headers:authHeaders()}).then(r=>checkResponse(r,'Historique indisponible')).then(r=>r.json())
export const renameConversation = (id,title) => fetch(`${api}/${id}`,{method:'PATCH',headers:{'Content-Type':'application/json',...authHeaders()},body:JSON.stringify({title})}).then(r=>checkResponse(r,'Renommage impossible'))
export const deleteConversation = id => fetch(`${api}/${id}`,{method:'DELETE',headers:authHeaders()}).then(r=>checkResponse(r,'Suppression impossible'))
