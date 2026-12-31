import { useState } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route, NavLink, Navigate } from 'react-router-dom'
import { api } from './api'
import { Form } from './parts'
import { Home, Leaves, Payslips, Manage } from './pages'
import './styles.css'

function Login({ onLogin }) {
  const [msg, setMsg] = useState('')
  const fields = [['email', 'Email', 'email'], ['password', 'Password', 'password']]
  const login = v => api('/auth/login', 'POST', v).then(onLogin).catch(e => setMsg(e.message))
  const register = v => api('/auth/register', 'POST', v)
    .then(() => setMsg('Registered. You can log in now.')).catch(e => setMsg(e.message))
  return <main>
    <h2>Login</h2><Form fields={fields} label="Login" onSubmit={login} />
    <h3>New employee?</h3><Form fields={fields} label="Register" onSubmit={register} />
    <p className="msg">{msg}</p>
  </main>
}

function App() {
  const [role, setRole] = useState(sessionStorage.getItem('role'))
  const onLogin = ({ token, role }) => {
    sessionStorage.setItem('token', token); sessionStorage.setItem('role', role); setRole(role)
  }
  if (!role) return <Login onLogin={onLogin} />
  const logout = () => { sessionStorage.clear(); setRole(null) }
  const boss = role !== 'EMPLOYEE'
  return <BrowserRouter>
    <nav>
      <NavLink to="/">Dashboard</NavLink><NavLink to="/leaves">Leaves</NavLink><NavLink to="/payslips">Payslips</NavLink>
      {boss && <NavLink to="/employees">Employees</NavLink>}
      {boss && <NavLink to="/departments">Departments</NavLink>}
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
      <Route path="*" element={<Navigate to="/" />} />
    </Routes></main>
  </BrowserRouter>
}

createRoot(document.getElementById('root')).render(<App />)
