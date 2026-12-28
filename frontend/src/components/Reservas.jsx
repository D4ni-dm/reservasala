import { useContext, useEffect, useState } from "react"
import { AuthContext } from "../AuthContext.js"
import { api } from "../api.js"
import ReservaForm from "./ReservaForm.jsx"

const formatear = fecha => new Date(fecha).toLocaleString('es-ES', { dateStyle: 'short', timeStyle: 'short' })

function Reservas({ sala }) {
    const [reservas, setReservas] = useState(null)
    const [error, setError] = useState('')

    const auth = useContext(AuthContext)

    async function cancelar(id) {
        setError('')
        try {
            await auth.apiAuth(`/reservas/${id}`, { method: 'DELETE' })
            setReservas(reservas.filter(r => r.id !== id))
        } catch (err) {
            setError(err.message)
            if (err.status === 404) {
                setReservas(reservas.filter(r => r.id !== id))
            }
        }
    }

    useEffect(() => {api('/reservas').then(setReservas).catch(e => setError(e.message))}, [])

    if (!reservas) return <p role={error ? 'alert' : undefined}>{error || 'Cargando...'}</p>

    const deLaSala = reservas.filter(c => c.salaId === sala.id).sort((a, b) => a.inicio.localeCompare(b.inicio))

    return (
        <div className="mt-6 grid items-start gap-6 lg:grid-cols-[3fr_2fr]">
            <section className="rounded-xl bg-white p-5 shadow-sm">
                <h3 className="m-0">Reservas de la {sala.nombre}</h3>
                {error && <p role="alert">{error}</p>}
                {deLaSala.length === 0 
                    ? <p>No hay reservas todavía</p>
                    : <ul className="divide-y divide-slate-200">
                        {deLaSala.map(reserva =>                  
                            <li key={reserva.id} className="flex items-center justify-between gap-3 py-3">
                                <span>
                                    <span className="block font-medium">{reserva.titulo}</span>
                                    <span className="block text-sm text-slate-600">{reserva.responsable}: de {formatear(reserva.inicio)} a {formatear(reserva.fin)}</span>
                                </span>
                                {String(reserva.usuarioId) === auth.usuario.sub && <button onClick={() => cancelar(reserva.id)} className="border border-red-300 bg-white text-red-700 hover:bg-red-50">Cancelar</button>}
                            </li>
                        )}
                    </ul>
                }
                </section>
            <ReservaForm sala={sala} onCreada={nueva => setReservas([...reservas, nueva])} />
        </div>
    )
}

export default Reservas