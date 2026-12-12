import { authHeaders } from './auth.service'
import { checkResponse } from './http'
export function listReports(status='ACTIVE') { return fetch('/api/reports?status='+status,{headers:authHeaders()}).then(r=>checkResponse(r,'Liste impossible')).then(r=>r.json()) }
export function downloadReport(name, downloadName=name) { return fetch('/api/reports/'+encodeURIComponent(name)+'/download',{headers:authHeaders()}).then(r=>checkResponse(r,'Téléchargement impossible')).then(r=>r.blob()).then(blob=>{const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download=downloadName;a.click();URL.revokeObjectURL(url)}) }
export function archiveReport(name){return fetch('/api/reports/'+encodeURIComponent(name)+'/archive',{method:'POST',headers:authHeaders()}).then(r=>checkResponse(r,'Archivage impossible'))}
export function restoreReport(name){return fetch('/api/reports/'+encodeURIComponent(name)+'/restore',{method:'POST',headers:authHeaders()}).then(r=>checkResponse(r,'Restauration impossible'))}
export function deleteReport(name){return fetch('/api/reports/'+encodeURIComponent(name),{method:'DELETE',headers:authHeaders()}).then(r=>checkResponse(r,'Suppression impossible'))}
