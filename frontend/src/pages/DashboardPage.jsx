import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Sparkles, ArrowLeftRight, Calendar, ArrowRight } from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { user } = useAuth();
  const [stats, setStats] = useState({ mySkills: 0, pendingSwaps: 0, upcomingSessions: 0 });
  const [recentSkills, setRecentSkills] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadDashboard = async () => {
      try {
        const [mySkillsRes, swapsRes, sessionsRes, allSkillsRes] = await Promise.all([
          axiosClient.get('/skills/mine'),
          axiosClient.get('/swaps'),
          axiosClient.get('/sessions'),
          axiosClient.get('/skills'),
        ]);

        const pendingSwaps = swapsRes.data.filter((s) => s.status === 'PENDING').length;
        const upcomingSessions = sessionsRes.data.filter((s) => s.status === 'SCHEDULED').length;

        setStats({
          mySkills: mySkillsRes.data.length,
          pendingSwaps,
          upcomingSessions,
        });
        setRecentSkills(allSkillsRes.data.slice(0, 4));
      } catch (err) {
        console.error('Error cargando dashboard:', err);
      } finally {
        setLoading(false);
      }
    };
    loadDashboard();
  }, []);

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Hola, {user?.name}</h1>
          <p className="page-subtitle">Resumen de tus intercambios de habilidades y actividad reciente.</p>
        </div>
        <Link to="/habilidades" className="btn btn-primary">
          <Sparkles size={16} />
          Explorar habilidades
        </Link>
      </div>

      <div className="grid grid-3" style={{ marginBottom: '2rem' }}>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
            <span className="page-subtitle">Mis Habilidades</span>
            <Sparkles size={20} color="var(--primary)" />
          </div>
          <div style={{ fontSize: '2rem', fontWeight: 700 }}>{loading ? '...' : stats.mySkills}</div>
          <Link to="/habilidades" style={{ fontSize: '0.85rem', color: 'var(--primary)', display: 'inline-flex', alignItems: 'center', gap: 4, marginTop: '0.5rem' }}>
            Gestionar <ArrowRight size={14} />
          </Link>
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
            <span className="page-subtitle">Solicitudes Pendientes</span>
            <ArrowLeftRight size={20} color="var(--warning)" />
          </div>
          <div style={{ fontSize: '2rem', fontWeight: 700 }}>{loading ? '...' : stats.pendingSwaps}</div>
          <Link to="/solicitudes" style={{ fontSize: '0.85rem', color: 'var(--primary)', display: 'inline-flex', alignItems: 'center', gap: 4, marginTop: '0.5rem' }}>
            Ver solicitudes <ArrowRight size={14} />
          </Link>
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
            <span className="page-subtitle">Sesiones Agendadas</span>
            <Calendar size={20} color="var(--success)" />
          </div>
          <div style={{ fontSize: '2rem', fontWeight: 700 }}>{loading ? '...' : stats.upcomingSessions}</div>
          <Link to="/agenda" style={{ fontSize: '0.85rem', color: 'var(--primary)', display: 'inline-flex', alignItems: 'center', gap: 4, marginTop: '0.5rem' }}>
            Ir a la agenda <ArrowRight size={14} />
          </Link>
        </div>
      </div>

      <h2 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1rem' }}>Publicaciones recientes de la comunidad</h2>
      <div className="grid grid-2">
        {recentSkills.map((skill) => (
          <div key={skill.id} className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.4rem' }}>
              <span className={`badge ${skill.type === 'OFFER' ? 'badge-success' : 'badge-warning'}`}>
                {skill.type === 'OFFER' ? 'Ofrece' : 'Busca'}
              </span>
              <span className="badge badge-neutral">{skill.categoryName}</span>
            </div>
            <h3 style={{ fontSize: '1.05rem', fontWeight: 600 }}>{skill.title}</h3>
            <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)', margin: '0.35rem 0 0.75rem' }}>
              {skill.description}
            </p>
            <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
              Publicado por <strong>{skill.userName}</strong>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
