import { useState } from 'react'
import { AuthContext } from './AuthContext.js'
import { api } from './api.js'

function leerToken(token) {
    try {
        const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
        const bytes = Uint8Array.from(atob(base64), c => c.charCodeAt(0))
        const datos = JSON.parse(new TextDecoder().decode(bytes))
        return datos.exp * 1000 > Date.now() ? datos : null
    } catch {
        return null
    }
}

function AuthProvider({ children }) {
    const [token, setToken] = useState(() => localStorage.getItem('token'))
    const usuario = leerToken(token)
    
    async function login(email, password) {
        const datos = await api('/auth/login', {
            method: 'POST',
            body: { email, password}
        })
        localStorage.setItem('token', datos.token)
        setToken(datos.token)
    }

    function logout() {
        localStorage.removeItem('token')
        setToken(null)
    }

    async function registrar(email, password, nombre) {
        await api('/auth/registro', {
            method: 'POST',
            body: { email, password, nombre }
        })
        await login(email, password)
    }

    async function apiAuth(ruta, opciones) {
        try {
            return await api(ruta, { ...opciones, token })
        } catch (err) {
            if (err.status === 401) logout()
            throw err
        }
    }

    return(
        <AuthContext value={{ token, login, logout, usuario, registrar, apiAuth }}>
            {children}
        </AuthContext>
    )
}   

export default AuthProvider