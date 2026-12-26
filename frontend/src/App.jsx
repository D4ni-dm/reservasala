import { useContext } from "react"
import { AuthContext } from "./AuthContext"
import LoginForm from "./components/LoginForm"
import Salas from "./components/Salas"

function App() {
  const auth = useContext(AuthContext)
  return (
    <>
      {!auth.usuario && <LoginForm />} 
      
      {auth.usuario && (
        <>
          <p>Hola {auth.usuario.nombre}</p>
          <button onClick={() => auth.logout()}>Salir</button>
          <Salas />
        </>
      )}
      
    </>
  )
}

export default App
