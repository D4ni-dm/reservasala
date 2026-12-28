import { useContext } from "react"
import { AuthContext } from "./AuthContext"
import LoginForm from "./components/LoginForm"
import Salas from "./components/Salas"

function App() {
  const auth = useContext(AuthContext)
  return (
    <div className="flex min-h-screen flex-col">
      <header className="border-b border-slate-200 bg-white">
        <div className="flex items-center justify-between p-4">
          <h1 className="text-xl">ReservaSala</h1>
          {auth.usuario && (
            <div className="flex items-center gap-3">
              <p>{auth.usuario.nombre}</p> 
              <button onClick={() => auth.logout()} className="border border-slate-300 bg-white text-slate-700 hover:bg-slate-100">Salir </button>
            </div>
          )}
        </div>
      </header>

      <main className="mx-auto w-full max-w-2xl flex-1 p-4">   
        {!auth.usuario && <LoginForm />} 
        {auth.usuario && (
            <Salas />
        )}
        
      </main>

      <footer className="border-t border-slate-200 p-4 text-center text-sm text-slate-600">
        ReservaSala · Proyecto de Daniel Díaz Millán
      </footer>
    </div>
  )
}

export default App
