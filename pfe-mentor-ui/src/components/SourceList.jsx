import { downloadReport } from '../services/report.service'

// Une source du backend a la forme « rapport.pdf (p. 3) »
function fileName(source) {
  return source.replace(/ \(p\. .*\)$/, '')
}

export default function SourceList({ sources, onError }) {
  if (sources.length === 0) return null

  function handleDownload(source) {
    downloadReport(fileName(source)).catch(err => onError(err.message))
  }

  let list = sources.map(s => (
    <li key={s}>
      {s}
      <button onClick={() => handleDownload(s)}>Télécharger le rapport</button>
    </li>
  ))
  return (
    <div className='sources'>
      <strong>Sources</strong>
      <ul>{list}</ul>
    </div>
  )
}
