import { useEffect, useState } from "react"
import { api } from "../api.js"

function Salas() {
    const [salas, setSalas] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {api('/salas').then(setSalas).catch(e => setError(e.message))}, [])

    if (error) return <p role="alert">{error}</p>
    if (!salas) return <p>Cargando...</p>
    if (salas.length === 0) return <p>No hay salas todavía</p>

    return (
        <>
            <h2>Salas</h2>
            <ul>{salas.map(sala => <li key={sala.id}>{sala.nombre}</li>)}</ul>
        </>
    )
}

export default Salas