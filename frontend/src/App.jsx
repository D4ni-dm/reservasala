import { useContext } from "react"
import { AuthContext } from "./AuthContext"
import LoginForm from "./components/LoginForm"
import Salas from "./components/Salas"

function App() {
  const auth = useContext(AuthContext)
  return (
    <div className="flex min-h-screen flex-col">
      <header className="border-b border-slate-200 bg-white">
        <div className="flex items-center justify-between p-4 mx-auto max-w-5xl gap-3">
          <h1 className="text-xl">ReservaSala</h1>
          {auth.usuario && (
            <div className="flex items-center gap-3">
              <p>{auth.usuario.nombre}</p> 
              <button onClick={() => auth.logout()} className="border border-slate-300 bg-white text-slate-700 hover:bg-slate-100">Salir </button>
            </div>
          )}
        </div>
      </header>
      
      {auth.usuario && (
        <section className="bg-blue-900 text-white">
          <div className="mx-auto max-w-5xl px-4 py-8">
            <h2 className="mt-0 text-2xl">Reserva tu sala en segundos</h2>
            <p>Consulta la disponibilidad y evita solapes</p>
          </div>
        </section>
      )}

      <main className="mx-auto w-full max-w-5xl flex-1 p-4">   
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
