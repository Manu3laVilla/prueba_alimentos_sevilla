import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { RequireAuth } from './auth/RequireAuth'
import { LoginPage } from './pages/LoginPage'
import { EditarSolicitudPage } from './pages/EditarSolicitudPage'
import { NuevaSolicitudPage } from './pages/NuevaSolicitudPage'
import { SolicitudDetallePage } from './pages/SolicitudDetallePage'
import { SolicitudesPage } from './pages/SolicitudesPage'

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/solicitudes"
            element={
              <RequireAuth>
                <SolicitudesPage />
              </RequireAuth>
            }
          />
          <Route
            path="/solicitudes/nueva"
            element={
              <RequireAuth>
                <NuevaSolicitudPage />
              </RequireAuth>
            }
          />
          <Route
            path="/solicitudes/:id/editar"
            element={
              <RequireAuth>
                <EditarSolicitudPage />
              </RequireAuth>
            }
          />
          <Route
            path="/solicitudes/:id"
            element={
              <RequireAuth>
                <SolicitudDetallePage />
              </RequireAuth>
            }
          />
          <Route path="/" element={<Navigate to="/solicitudes" replace />} />
          <Route path="*" element={<Navigate to="/solicitudes" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App