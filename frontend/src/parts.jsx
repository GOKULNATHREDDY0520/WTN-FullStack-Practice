import { useEffect, useState } from 'react'
import { api } from './api'

export function useData(path) {
  const [rows, setRows] = useState([])
  const [msg, setMsg] = useState('')
  const load = () => api(path).then(setRows).catch(e => setMsg(e.message))
  useEffect(() => { load() }, [path])
  const act = async (fn) => {
    setMsg('')
    try { await fn(); await load() } catch (e) { setMsg(e.message) }
  }
  return { rows, msg, act }
}

export function Form({ fields, label, onSubmit }) {
  const submit = e => {
    e.preventDefault()
    onSubmit(Object.fromEntries(new FormData(e.target)))
  }
  return <form onSubmit={submit}>
    {fields.map(([name, placeholder, type = 'text']) =>
      <input key={name} name={name} placeholder={placeholder} aria-label={placeholder} title={placeholder}
             type={type} required minLength={type === 'password' ? 8 : undefined}
             min={type === 'number' ? 1 : undefined} />)}
    <button>{label}</button>
  </form>
}

export function Table({ rows, cols, actions }) {
  if (!rows.length) return <p>No records yet.</p>
  return <div className="wrap"><table>
    <thead><tr>{cols.map(c => <th key={c}>{c}</th>)}{actions && <th />}</tr></thead>
    <tbody>{rows.map(r => <tr key={r.id}>
      {cols.map(c => <td key={c}>{r[c]}</td>)}{actions && <td>{actions(r)}</td>}
    </tr>)}</tbody>
  </table></div>
}
