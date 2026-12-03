import { Routes, Route, Navigate } from 'react-router-dom';
import { ProtectedRoute, PublicOnlyRoute } from './ProtectedRoute';
import LoginPage from '../pages/LoginPage';
import DashboardPage from '../pages/DashboardPage';
import HabilidadesPage from '../pages/HabilidadesPage';
import SolicitudesPage from '../pages/SolicitudesPage';
import AgendaPage from '../pages/AgendaPage';
import PerfilPage from '../pages/PerfilPage';
import UsuarioPerfilPage from '../pages/UsuarioPerfilPage';
import AdminPage from '../pages/AdminPage';

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<PublicOnlyRoute />}>
        <Route path="/login" element={<LoginPage />} />
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['ROLE_USER', 'ROLE_ADMIN']} />}>
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/habilidades" element={<HabilidadesPage />} />
        <Route path="/solicitudes" element={<SolicitudesPage />} />
        <Route path="/agenda" element={<AgendaPage />} />
        <Route path="/perfil" element={<PerfilPage />} />
        <Route path="/usuarios/:id" element={<UsuarioPerfilPage />} />
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']} />}>
        <Route path="/admin" element={<AdminPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
