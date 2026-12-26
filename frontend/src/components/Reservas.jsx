import { useEffect, useState } from "react"
import { api } from "../api.js"

function Reservas({ sala }) {
    const [reservas, setReservas] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {api('/reservas').then(setReservas).catch(e => setError(e.message))}, [])

    if (error) return <p role="alert">{error}</p>
    if (!reservas) return <p>Cargando...</p>

    const deLaSala = reservas.filter(c => c.salaId === sala.id)

    if (deLaSala.length === 0) return <p>No hay reservas todavía</p>

    return (
        <>
            <h3>Reservas de la {sala.nombre}</h3>
            <ul>
                {deLaSala.map(reserva =>
                    <li key={reserva.id}>
                        {reserva.titulo}
                    </li>
                )}
            </ul>
        </>
    )
}

export default Reservas