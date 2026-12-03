import { NavLink, useNavigate } from 'react-router-dom';
import { Repeat, LayoutDashboard, Sparkles, ArrowLeftRight, Calendar, User, LogOut, Shield } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (!isAuthenticated) {
    return null;
  }

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to="/dashboard" className="brand">
          <Repeat size={22} />
          <span>SkillSwap</span>
        </NavLink>

        <nav className="nav-links">
          <NavLink to="/dashboard" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <LayoutDashboard size={16} />
            <span>Dashboard</span>
          </NavLink>
          <NavLink to="/habilidades" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <Sparkles size={16} />
            <span>Habilidades</span>
          </NavLink>
          <NavLink to="/solicitudes" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <ArrowLeftRight size={16} />
            <span>Solicitudes</span>
          </NavLink>
          <NavLink to="/agenda" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <Calendar size={16} />
            <span>Agenda</span>
          </NavLink>
          <NavLink to="/perfil" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <User size={16} />
            <span>Perfil</span>
          </NavLink>
          {isAdmin && (
            <NavLink to="/admin" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Shield size={16} />
              <span>Admin</span>
            </NavLink>
          )}
        </nav>

        <div className="nav-actions">
          {isAdmin && (
            <span className="badge badge-primary" title="Administrador">
              <Shield size={12} style={{ marginRight: 4 }} />
              ADMIN
            </span>
          )}
          <span style={{ fontSize: '0.88rem', fontWeight: 500 }}>{user?.name}</span>
          <button type="button" className="btn btn-outline btn-sm" onClick={handleLogout}>
            <LogOut size={15} />
            <span>Salir</span>
          </button>
        </div>
      </div>
    </header>
  );
}
