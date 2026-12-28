import { useEffect, useState } from "react"
import { api } from "../api.js"
import Reservas from "./Reservas.jsx"

function Salas() {
    const [salas, setSalas] = useState(null)
    const [error, setError] = useState('')
    const [elegida, setElegida] = useState(null)

    useEffect(() => {api('/salas').then(setSalas).catch(e => setError(e.message))}, [])

    if (error) return <p role="alert">{error}</p>
    if (!salas) return <p>Cargando...</p>
    if (salas.length === 0) return <p>No hay salas todavía</p>

    return (
        <>
            <h2>Salas</h2>
            <ul className="space-y-2">
                {salas.map(sala => 
                    <li key={sala.id} className="flex flex-wrap items-center justify-between gap-2 rounded-lg bg-white p-3 shadow">
                        <span>
                            {sala.nombre} - {sala.capacidad} personas
                            {sala.ubicacion && <span> · {sala.ubicacion}</span>}
                        </span>
                        <button onClick={() => setElegida(sala)}>Ver reservas</button>
                    </li>
                )}
            </ul>
            {elegida && <Reservas key={elegida.id} sala={elegida} />    }
        </>
    )
}

export default Salas