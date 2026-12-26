import { useState } from "react"

function ReservaForm({ sala }) {
    const [titulo, setTitulo] = useState('')
    const [inicio, setInicio] = useState('')
    const [fin, setFin] = useState('')
    
    return (
        <form>
            <label htmlFor="titulo">Título</label>
            <input id="titulo" type="text" value={titulo} onChange={e => setTitulo(e.target.value)} />
            <label htmlFor="inicio">Inicio</label>
            <input id="inicio" type="datetime-local" value={inicio} onChange={e => setInicio(e.target.value)} />
            <label htmlFor="fin">Fin</label>
            <input id="fin" type="datetime-local" value={fin} onChange={e => setFin(e.target.value)} />
            <button type="submit">Reservar</button>
        </form>
    )
}

export default ReservaForm