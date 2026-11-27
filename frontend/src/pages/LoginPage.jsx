import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Repeat } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const [isRegister, setIsRegister] = useState(false);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [location, setLocation] = useState('');
  const [bio, setBio] = useState('');
  const [error, setError] = useState('');

  const { login, register, loading } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (isRegister) {
        await register({ name, email, password, location, bio });
      } else {
        await login(email, password);
      }
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Error al autenticar. Verifica tus datos.');
    }
  };

  const fillDemo = (demoEmail) => {
    setIsRegister(false);
    setEmail(demoEmail);
    setPassword('password');
  };

  return (
    <div className="auth-wrapper">
      <div className="card auth-card">
        <div style={{ textAlign: 'center', marginBottom: '1.5rem' }}>
          <div className="brand" style={{ justifyContent: 'center', fontSize: '1.5rem', marginBottom: '0.35rem' }}>
            <Repeat size={28} />
            <span>SkillSwap</span>
          </div>
          <p className="page-subtitle">
            {isRegister ? 'Crea tu cuenta y comparte lo que sabes' : 'Inicia sesión para intercambiar habilidades'}
          </p>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          {isRegister && (
            <>
              <div className="form-group">
                <label className="form-label">Nombre completo</label>
                <input
                  type="text"
                  className="form-control"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                  placeholder="Ej. Laura Méndez"
                />
              </div>
              <div className="form-group">
                <label className="form-label">Ubicación</label>
                <input
                  type="text"
                  className="form-control"
                  value={location}
                  onChange={(e) => setLocation(e.target.value)}
                  placeholder="Ciudad, País"
                />
              </div>
            </>
          )}

          <div className="form-group">
            <label className="form-label">Correo electrónico</label>
            <input
              type="email"
              className="form-control"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              placeholder="usuario@skillswap.dev"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Contraseña</label>
            <input
              type="password"
              className="form-control"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              minLength={6}
              placeholder="••••••••"
            />
          </div>

          {isRegister && (
            <div className="form-group">
              <label className="form-label">Biografía breve</label>
              <textarea
                className="form-control"
                rows={2}
                value={bio}
                onChange={(e) => setBio(e.target.value)}
                placeholder="Cuéntanos qué enseñas o qué quieres aprender..."
              />
            </div>
          )}

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
            {loading ? 'Procesando...' : isRegister ? 'Crear cuenta' : 'Iniciar sesión'}
          </button>
        </form>

        <div style={{ textAlign: 'center', marginTop: '1rem', fontSize: '0.88rem' }}>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            style={{ width: '100%' }}
            onClick={() => {
              setIsRegister(!isRegister);
              setError('');
            }}
          >
            {isRegister ? '¿Ya tienes cuenta? Inicia sesión' : '¿No tienes cuenta? Regístrate'}
          </button>
        </div>

        <div style={{ marginTop: '1.25rem', paddingTop: '1rem', borderTop: '1px solid var(--border)' }}>
          <p style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginBottom: '0.5rem', textAlign: 'center' }}>
            Accesos rápidos demo (contraseña: <code>password</code>)
          </p>
          <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', justifyContent: 'center' }}>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => fillDemo('laura@skillswap.dev')}>
              Laura (User)
            </button>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => fillDemo('carlos@skillswap.dev')}>
              Carlos (User)
            </button>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => fillDemo('admin@skillswap.dev')}>
              Admin
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
