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
        <form onSubmit={enviar} className="mt-4 flex flex-col gap-2 rounded-lg bg-white p-4 shadow">
            {registro && (
                <>
                    <label htmlFor="nombre">Nombre</label>
                    <input id="nombre" type="text" value={nombre} onChange={e => setNombre(e.target.value)} />
                    {campos.nombre && <p role="alert">{campos.nombre}</p>}
                </>
            )}
            <label htmlFor="email">Correo electrónico</label>
            <input id="email" type="email" value={email} onChange={e => setEmail(e.target.value)} />
            {campos.email && <p role="alert">{campos.email}</p>}
            <label htmlFor="password">Contraseña</label>
            <input id="password" type="password" value={password} onChange={e => setPassword(e.target.value)} />
            {campos.password && <p role="alert">{campos.password}</p>}
            {error && <p role="alert">{error}</p>}
            <button type="submit" disabled={enviando}>{registro ? 'Registrarse' : 'Entrar'}</button>
            <button type="button" onClick={cambiarRegistro}>{registro ? 'Ya tengo cuenta' : 'Crear cuenta'}</button>
        </form>
    )
}

export default LoginForm