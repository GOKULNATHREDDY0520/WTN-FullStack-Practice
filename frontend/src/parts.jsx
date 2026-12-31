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

export const title = c => c.replace(/([A-Z])/g, ' $1').replace(/^./, x => x.toUpperCase())
export const money = n => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(n)
const show = (c, v) => c === 'status' ? <span className={'badge ' + v}>{v}</span>
  : c.endsWith('Salary') ? money(v) : v

export function Form({ fields, label, onSubmit }) {
  const submit = e => {
    e.preventDefault()
    onSubmit(Object.fromEntries(new FormData(e.target)))
  }
  return <form onSubmit={submit}>
    {fields.map(([name, placeholder, type = 'text']) =>
      <label key={name}>{placeholder}<input name={name}
             type={type} required minLength={type === 'password' ? 8 : undefined}
             min={type === 'number' ? 1 : undefined} /></label>)}
    <button>{label}</button>
  </form>
}

export function Table({ rows, cols, actions }) {
  if (!rows.length) return <p>No records yet.</p>
  return <div className="wrap"><table>
    <thead><tr>{cols.map(c => <th key={c}>{title(c)}</th>)}{actions && <th />}</tr></thead>
    <tbody>{rows.map(r => <tr key={r.id}>
      {cols.map(c => <td key={c}>{show(c, r[c])}</td>)}{actions && <td>{actions(r)}</td>}
    </tr>)}</tbody>
  </table></div>
}
