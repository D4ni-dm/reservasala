import { useContext, useState } from "react"
import { AuthContext } from "../AuthContext"

function LoginForm() {
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [enviando, setEnviando] = useState(false)
    const [registro, setRegistro] = useState(false)
    const [nombre, setNombre] = useState('')
    const [campos, setCampos] = useState({})

    const auth = useContext(AuthContext)

    async function enviar(e) {
        e.preventDefault()
        setError('')
        setCampos({})
        setEnviando(true)
        try {
            if (registro) {
                await auth.registrar(email, password, nombre)
            } else {
                await auth.login(email, password)
            }
        } catch (err) {
            setError(err.message)
            setCampos(err.campos ?? {})
        } finally {
            setEnviando(false)
        }
    }

    function cambiarRegistro() {
        setRegistro(!registro)
        setError('')
        setCampos({})
    }

    return (
        <div className="mt-6 grid overflow-hidden rounded-2xl bg-white shadow-md lg:grid-cols-2">
            <section className="bg-blue-900 p-8 text-white">
                <h2 className="mt-0 text-3xl">Gestiona tus salas sin complicaciones</h2>
                <p>Reserva en segundos y olvídate de los solapes</p>
                <ul className="mt-6 hidden space-y-2 lg:block">
                    <li>✓ Consulta la disponibilidad de cada sala</li>
                    <li>✓ Reserva sin que dos reuniones coincidan</li>
                    <li>✓ Cancela tus reservas cuando lo necesites</li>
                </ul>
            </section>
            <form onSubmit={enviar} className="flex flex-col gap-2 p-8">
                <h2 className="mt-0">{registro ? "Crea tu cuenta" : "Inicia sesión"}</h2>
                {registro && (
                    <>
                        <label htmlFor="nombre">Nombre</label>
                        <input id="nombre" type="text" autoComplete="name" value={nombre} onChange={e => setNombre(e.target.value)} />
                        {campos.nombre && <p role="alert">{campos.nombre}</p>}
                    </>
                )}
                <label htmlFor="email">Correo electrónico</label>
                <input id="email" type="email" autoComplete="email" value={email} onChange={e => setEmail(e.target.value)} />
                {campos.email && <p role="alert">{campos.email}</p>}
                <label htmlFor="password">Contraseña</label>
                <input id="password" type="password" autoComplete={registro ? 'new-password' : 'current-password'} value={password} onChange={e => setPassword(e.target.value)} />
                {campos.password && <p role="alert">{campos.password}</p>}
                {error && <p role="alert">{error}</p>}
                <button type="submit" disabled={enviando} className="mt-2">{registro ? 'Registrarse' : 'Entrar'}</button>
                <button type="button" onClick={cambiarRegistro} className="bg-transparent text-blue-700 hover:bg-transparent hover:underline">{registro ? 'Ya tengo cuenta' : 'Crear cuenta'}</button>
            </form>
        </div>
    )
}

export default LoginForm