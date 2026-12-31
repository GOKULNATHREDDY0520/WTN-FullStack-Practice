import { useState } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route, NavLink, Navigate } from 'react-router-dom'
import { api } from './api'
import { Form } from './parts'
import { Home, Leaves, Payslips, Manage, Reports } from './pages'
import './styles.css'

function Login({ onLogin }) {
  const [msg, setMsg] = useState('')
  const [isNew, setNew] = useState(false)
  const submit = v => {
    setMsg('')
    const call = isNew
      ? api('/auth/register', 'POST', v).then(() => { setNew(false); setMsg('Account created. Please sign in.') })
      : api('/auth/login', 'POST', v).then(onLogin)
    call.catch(e => setMsg(e.message))
  }
  return <div className="auth">
    <section className="brand">
      <h1>PayrollPro</h1>
      <p>Employees, attendance, leave and salaries in one place.</p>
      <ul><li>Role-based access</li><li>Leave approval workflow</li><li>Monthly payslips</li></ul>
    </section>
    <section className="panel"><div className="card">
      <h2>{isNew ? 'Create your account' : 'Welcome back'}</h2>
      <Form key={String(isNew)} label={isNew ? 'Create account' : 'Sign in'} onSubmit={submit}
        fields={[['email', 'Email address', 'email'], ['password', 'Password (8 or more characters)', 'password']]} />
      <p className="msg" role="status">{msg}</p>
      <button className="link" onClick={() => { setNew(!isNew); setMsg('') }}>
        {isNew ? 'Already registered? Sign in' : 'New employee? Create an account'}</button>
    </div></section>
  </div>
}

function App() {
  const [role, setRole] = useState(sessionStorage.getItem('role'))
  const onLogin = ({ token, role }) => {
    sessionStorage.setItem('token', token); sessionStorage.setItem('role', role); setRole(role)
  }
  if (!role) return <Login onLogin={onLogin} />
  const logout = () => { sessionStorage.clear(); setRole(null) }
  const boss = role !== 'EMPLOYEE'
  return <BrowserRouter><div className="shell">
    <nav>
      <strong>PayrollPro</strong>
      <NavLink to="/">Dashboard</NavLink><NavLink to="/leaves">Leaves</NavLink><NavLink to="/payslips">Payslips</NavLink>
      {boss && <NavLink to="/employees">Employees</NavLink>}
      {boss && <NavLink to="/departments">Departments</NavLink>}
      {boss && <NavLink to="/reports">Reports</NavLink>}
      <small>Signed in as {role}</small>
      <button onClick={logout}>Logout</button>
    </nav>
    <main><Routes>
      <Route path="/" element={<Home role={role} />} />
      <Route path="/leaves" element={<Leaves role={role} />} />
      <Route path="/payslips" element={<Payslips role={role} />} />
      {boss && <Route path="/employees" element={<Manage key="e" role={role} title="Employees" path="/employees"
        cols={['name', 'email', 'departmentId', 'designation', 'basicSalary']}
        fields={[['name', 'Name'], ['email', 'Email', 'email'], ['departmentId', 'Department ID', 'number'],
                 ['designation', 'Designation'], ['basicSalary', 'Basic salary', 'number']]} />} />}
      {boss && <Route path="/departments" element={<Manage key="d" role={role} title="Departments" path="/departments"
        cols={['id', 'name']} fields={[['name', 'Department name']]} />} />}
      {boss && <Route path="/reports" element={<Reports />} />}
      <Route path="*" element={<Navigate to="/" />} />
    </Routes></main>
  </div></BrowserRouter>
}

createRoot(document.getElementById('root')).render(<App />)
