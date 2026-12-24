const BASE = import.meta.env.VITE_API_URL

export async function api(ruta, { method = 'GET', body, token } = {}) {
    const res = await fetch(`${BASE}${ruta}`, {
        method,
        headers: { 
            'Content-Type': 'application/json',
            ...(token && { 'Authorization': `Bearer ${token}`}),
        },
        body: body && JSON.stringify(body),
    })
    const datos = await res.json().catch(() => null)
    if (!res.ok) {
        const error = new Error(datos?.message ?? 'No se pudo cargar')
        error.status = res.status
        error.campos = datos?.campos
        throw error
    }
    return datos
}
