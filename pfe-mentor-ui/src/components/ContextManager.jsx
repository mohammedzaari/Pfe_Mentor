import { useEffect, useState } from 'react'
import { ingestFiles } from '../services/ingestion.service'
import { listReports, downloadReport, archiveReport } from '../services/report.service'
export default function ContextManager(){
 const [files,setFiles]=useState([]),[reports,setReports]=useState([]),[loading,setLoading]=useState(false),[error,setError]=useState(''),[message,setMessage]=useState('')
 const refresh=()=>listReports('ACTIVE').then(setReports).catch(e=>setError(e.message))
 useEffect(()=>{refresh()},[])
 const choose=list=>{const all=Array.from(list);const pdf=all.filter(f=>f.name.toLowerCase().endsWith('.pdf'));setFiles(pdf);setError(pdf.length!==all.length?'Seuls les fichiers PDF sont acceptés':'')}
 const upload=()=>{if(!files.length)return;setLoading(true);setError('');ingestFiles(files).then(r=>{setMessage('Indexation terminée : '+r.map(x=>`${x.source} (${x.chunks} chunks)`).join(', '));setFiles([]);refresh()}).catch(e=>setError(e.message)).finally(()=>setLoading(false))}
 const archive=name=>archiveReport(name).then(refresh).catch(e=>setError(e.message))
 return <section className="context"><h2>Gestion des rapports actifs</h2><input type="file" multiple accept="application/pdf,.pdf" onChange={e=>choose(e.target.files)}/><p>{files.map(f=>f.name).join(' · ')}</p><button disabled={!files.length||loading} onClick={upload}>{loading?'Indexation en cours…':`Indexer ${files.length} fichier(s)`}</button>{error&&<p className="error">{error}</p>}{message&&<p className="success">{message}</p>}<h3>Rapports utilisés par le RAG ({reports.length})</h3><ul className="files">{reports.map(r=><li key={r.filename}><span>{r.originalName}</span><span className="actions"><button onClick={()=>downloadReport(r.filename,r.originalName)}>Télécharger</button><button onClick={()=>archive(r.filename)}>Archiver</button></span></li>)}</ul></section>
}
