export async function api(path, method = 'GET', body) {
  const token = sessionStorage.getItem('token')
  const res = await fetch('/api' + path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token && { Authorization: 'Bearer ' + token }) },
    body: body && JSON.stringify(body)
  })
  const text = await res.text()
  let data = null
  try { data = text ? JSON.parse(text) : null } catch { /* not JSON */ }
  if (res.status === 401 && token) { sessionStorage.clear(); location.href = '/' }
  if (!res.ok) throw new Error(data?.detail || data?.message || data?.error || 'Request failed (' + res.status + ')')
  return data
}
