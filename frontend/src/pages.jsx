import { api } from './api'
import { useData, Form, Table } from './parts'

export function Home({ role }) {
  const notes = useData('/notifications/me')
  const days = useData('/attendance/me')
  return <>
    <h2>Dashboard ({role})</h2>
    <button onClick={() => days.act(() => api('/attendance/check-in', 'POST'))}>Check in today</button>
    <p className="msg">{days.msg && 'Check-in failed. You may have already checked in today.'}</p>
    <h3>My attendance</h3><Table rows={days.rows} cols={['date']} />
    <h3>Notifications</h3><Table rows={notes.rows} cols={['message']} />
  </>
}

export function Leaves({ role }) {
  const boss = role !== 'EMPLOYEE'
  const d = useData(boss ? '/leaves' : '/leaves/me')
  return <>
    <h2>Leaves</h2>
    <Form label="Apply" fields={[['startDate', 'Start date', 'date'], ['endDate', 'End date', 'date'], ['reason', 'Reason']]}
          onSubmit={v => d.act(() => api('/leaves', 'POST', v))} />
    <p className="msg">{d.msg}</p>
    <Table rows={d.rows} cols={['email', 'startDate', 'endDate', 'reason', 'status']}
      actions={boss && (r => r.status === 'PENDING' && ['approve', 'reject'].map(a =>
        <button key={a} onClick={() => d.act(() => api(`/leaves/${r.id}/${a}`, 'PUT'))}>{a}</button>))} />
  </>
}

export function Payslips({ role }) {
  const admin = role === 'ADMIN'
  const d = useData(admin ? '/payroll' : '/payroll/me')
  return <>
    <h2>Payslips</h2>
    {admin && <Form label="Run payroll" fields={[['month', 'Month', 'month']]}
      onSubmit={v => d.act(() => api('/payroll/run?month=' + v.month, 'POST'))} />}
    <p className="msg">{d.msg}</p>
    <Table rows={d.rows} cols={['name', 'payMonth', 'workingDays', 'paidDays', 'basicSalary', 'netSalary']} />
    <button onClick={() => window.print()}>Print</button>
  </>
}

export function Manage({ role, title, path, fields, cols }) {
  const d = useData(path)
  const admin = role === 'ADMIN'
  return <>
    <h2>{title}</h2>
    {admin && <Form label="Add" fields={fields} onSubmit={v => d.act(() => api(path, 'POST', v))} />}
    <p className="msg">{d.msg}</p>
    <Table rows={d.rows} cols={cols}
      actions={admin && (r => <button onClick={() => confirm('Delete this record?') && d.act(() => api(path + '/' + r.id, 'DELETE'))}>Delete</button>)} />
  </>
}
