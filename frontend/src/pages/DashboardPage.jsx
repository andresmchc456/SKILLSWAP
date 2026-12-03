import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Sparkles, ArrowLeftRight, Calendar, ArrowRight, Clock, History, Star } from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { user } = useAuth();
  const [stats, setStats] = useState({ mySkills: 0, pendingSwaps: 0, upcomingSessions: 0 });
  const [scheduledSessions, setScheduledSessions] = useState([]);
  const [completedSessions, setCompletedSessions] = useState([]);
  const [reviewedSessionIds, setReviewedSessionIds] = useState([]);
  const [recentSkills, setRecentSkills] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadDashboard = async () => {
      try {
        const [mySkillsRes, swapsRes, sessionsRes, allSkillsRes, reviewedRes] = await Promise.all([
          axiosClient.get('/skills/mine'),
          axiosClient.get('/swaps'),
          axiosClient.get('/sessions'),
          axiosClient.get('/skills'),
          axiosClient.get('/reviews/my-reviewed-sessions'),
        ]);

        const pendingSwaps = swapsRes.data.filter((s) => s.status === 'PENDING').length;
        const upcoming = sessionsRes.data.filter((s) => s.status === 'SCHEDULED');
        const completed = sessionsRes.data.filter((s) => s.status === 'COMPLETED');

        setStats({
          mySkills: mySkillsRes.data.length,
          pendingSwaps,
          upcomingSessions: upcoming.length,
        });
        setScheduledSessions(upcoming.slice(0, 4));
        setCompletedSessions(completed.slice(0, 4));
        setReviewedSessionIds(reviewedRes.data);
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

      <div className="grid grid-2" style={{ marginBottom: '2rem' }}>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h2 style={{ fontSize: '1.1rem', fontWeight: 700, display: 'flex', alignItems: 'center', gap: 6 }}>
              <Clock size={18} color="var(--primary)" /> Próximas sesiones
            </h2>
            <Link to="/agenda" style={{ fontSize: '0.82rem', color: 'var(--primary)' }}>
              Ver todas
            </Link>
          </div>
          {scheduledSessions.length === 0 ? (
            <p className="page-subtitle" style={{ fontSize: '0.88rem' }}>No tienes sesiones próximas agendadas.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
              {scheduledSessions.map((s) => (
                <div key={s.id} style={{ padding: '0.75rem', background: 'var(--surface-alt)', borderRadius: 8 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.25rem' }}>
                    <strong style={{ fontSize: '0.92rem' }}>{s.skillTitle}</strong>
                    <span className="badge badge-neutral">
                      {s.modality === 'IN_PERSON' ? 'Presencial' : 'Virtual'}
                    </span>
                  </div>
                  <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                    {s.requesterName} ↔ {s.providerName}
                  </div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--primary)', marginTop: '0.25rem' }}>
                    {new Date(s.scheduledAt).toLocaleString()} ({s.durationMinutes} min)
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h2 style={{ fontSize: '1.1rem', fontWeight: 700, display: 'flex', alignItems: 'center', gap: 6 }}>
              <History size={18} color="var(--success)" /> Historial reciente
            </h2>
            <Link to="/agenda" style={{ fontSize: '0.82rem', color: 'var(--primary)' }}>
              Ir a Agenda
            </Link>
          </div>
          {completedSessions.length === 0 ? (
            <p className="page-subtitle" style={{ fontSize: '0.88rem' }}>Aún no tienes sesiones completadas.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
              {completedSessions.map((s) => {
                const isReviewed = reviewedSessionIds.includes(s.id);
                return (
                  <div key={s.id} style={{ padding: '0.75rem', background: 'var(--surface-alt)', borderRadius: 8, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
                    <div>
                      <strong style={{ fontSize: '0.92rem' }}>{s.skillTitle}</strong>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                        {s.requesterName} ↔ {s.providerName} • {new Date(s.scheduledAt).toLocaleDateString()}
                      </div>
                    </div>
                    {isReviewed ? (
                      <span className="badge badge-primary">
                        <Star size={12} style={{ marginRight: 4 }} /> Calificada
                      </span>
                    ) : (
                      <Link to="/agenda" className="btn btn-primary btn-sm">
                        <Star size={13} /> Calificar
                      </Link>
                    )}
                  </div>
                );
              })}
            </div>
          )}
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
              Publicado por{' '}
              <Link to={`/usuarios/${skill.userId}`} style={{ color: 'var(--primary)', fontWeight: 600 }}>
                {skill.userName}
              </Link>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
