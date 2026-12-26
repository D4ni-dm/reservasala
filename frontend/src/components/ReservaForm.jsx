import { useContext, useState } from "react"
import { AuthContext } from "../AuthContext.js"
import { api } from "../api.js"

function ReservaForm({ sala, onCreada }) {
    const [titulo, setTitulo] = useState('')
    const [inicio, setInicio] = useState('')
    const [fin, setFin] = useState('')
    const [error, setError] = useState('')

    const auth = useContext(AuthContext)
    
    async function enviar(e) {
        e.preventDefault()
        setError('')
        try {
            const nueva = await api('/reservas', {
                method: 'POST',
                token: auth.token,
                body: { salaId: sala.id, titulo, inicio, fin },
            })
            onCreada(nueva)
            setTitulo('')
            setInicio('')
            setFin('')
        } catch (err) {
            setError(err.message)
        }
    }

    return (
        <form onSubmit={enviar}>
            <label htmlFor="titulo">Título</label>
            <input id="titulo" type="text" value={titulo} onChange={e => setTitulo(e.target.value)} />
            <label htmlFor="inicio">Inicio</label>
            <input id="inicio" type="datetime-local" value={inicio} onChange={e => setInicio(e.target.value)} />
            <label htmlFor="fin">Fin</label>
            <input id="fin" type="datetime-local" value={fin} onChange={e => setFin(e.target.value)} />
            {error && <p role="alert">{error}</p>}
            <button type="submit">Reservar</button>
        </form>
    )
}

export default ReservaForm