import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
// The proxy sends /api calls to the API gateway, so no CORS setup is needed
export default defineConfig({ plugins: [react()], server: { proxy: { '/api': { target: 'http://localhost:8080' } } } })
