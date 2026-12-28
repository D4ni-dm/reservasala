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
            <h2 className="mt-2">Salas</h2>
            <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                {salas.map(sala => {
                    const activa = elegida?.id === sala.id
                    return (
                        <li key={sala.id} className={`rounded-xl border-2 bg-white p-5 shadow-sm ${activa ? 'border-blue-700' : 'border-transparent'}`}>
                            <h3 className="m-0">{sala.nombre}</h3>
                            <p className="text-sm text-slate-600">{sala.capacidad} personas{sala.ubicacion && <span> · {sala.ubicacion}</span>}</p>
                            
                            <button aria-pressed={activa} onClick={() => setElegida(sala)} className="mt-3 w-full">{activa ? "Seleccionada" : "Ver reservas"}</button>
                        </li>
                    )
                })}
            </ul>
            {elegida && <Reservas key={elegida.id} sala={elegida} />    }
        </>
    )
}

export default Salas