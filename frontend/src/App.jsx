import { useContext } from "react"
import { AuthContext } from "./AuthContext"
import LoginForm from "./components/LoginForm"
import Salas from "./components/Salas"

function App() {
  const auth = useContext(AuthContext)
  return (
    <main className="mx-auto max-w-2xl p-4">
      <h1>ReservaSala</h1>
      {!auth.usuario && <LoginForm />} 
      
      {auth.usuario && (
        <>
          <div className="flex items-center justify-between">
            <p>Hola {auth.usuario.nombre}</p>
            <button onClick={() => auth.logout()}>Salir</button>
          </div>
          <Salas />
        </>
      )}
      
    </main>
  )
}

export default App
