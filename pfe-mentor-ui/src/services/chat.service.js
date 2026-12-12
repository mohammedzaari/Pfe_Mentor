import { authHeaders } from './auth.service'
import { checkResponse } from './http'
export function askQuestion(message,conversationId) { return fetch('/api/chat',{method:'POST',headers:{'Content-Type':'application/json',...authHeaders()},body:JSON.stringify({message,conversationId})}).then(r=>checkResponse(r,'Erreur du serveur')).then(r=>r.json()) }
