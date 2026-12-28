import { useContext, useState } from "react"
import { AuthContext } from "../AuthContext.js"

function ReservaForm({ sala, onCreada }) {
    const [titulo, setTitulo] = useState('')
    const [inicio, setInicio] = useState('')
    const [fin, setFin] = useState('')
    const [error, setError] = useState('')
    const [enviando, setEnviando] = useState(false)
    const [campos, setCampos] = useState({})

    const auth = useContext(AuthContext)
    
    async function enviar(e) {
        e.preventDefault()
        setError('')
        setEnviando(true)
        setCampos({})
        try {
            const nueva = await auth.apiAuth('/reservas', {
                method: 'POST',
                body: { salaId: sala.id, titulo, inicio, fin },
            })
            onCreada(nueva)
            setTitulo('')
            setInicio('')
            setFin('')
        } catch (err) {
            setError(err.message)
            setCampos(err.campos ?? {})
        } finally {
            setEnviando(false)
        }
    }

    return (
        <form onSubmit={enviar} className="flex flex-col gap-2 rounded-xl bg-white p-4 shadow-sm">
            <h3 className="m-0">Nueva reserva</h3>
            <label htmlFor="titulo">Título</label>
            <input id="titulo" type="text" value={titulo} onChange={e => setTitulo(e.target.value)} />
            {campos.titulo && <p role="alert">{campos.titulo}</p>}
            <label htmlFor="inicio">Inicio</label>
            <input id="inicio" type="datetime-local" value={inicio} onChange={e => setInicio(e.target.value)} />
            {campos.inicio && <p role="alert">{campos.inicio}</p>}
            <label htmlFor="fin">Fin</label>
            <input id="fin" type="datetime-local" value={fin} onChange={e => setFin(e.target.value)} />
            {campos.fin && <p role="alert">{campos.fin}</p>}
            {error && <p role="alert">{error}</p>}
            <button type="submit" disabled={enviando} className="mt-2">Reservar</button>
        </form>
    )
}

export default ReservaForm