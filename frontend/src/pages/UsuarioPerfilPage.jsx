import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { MapPin, Star, ArrowLeft, Clock, Monitor } from 'lucide-react';
import axiosClient from '../api/axiosClient';

export default function UsuarioPerfilPage() {
  const { id } = useParams();
  const [profile, setProfile] = useState(null);
  const [reviewsSummary, setReviewsSummary] = useState({ averageRating: 0, totalReviews: 0, reviews: [] });
  const [skills, setSkills] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadPublicProfile = async () => {
      try {
        const [userRes, reviewsRes, skillsRes] = await Promise.all([
          axiosClient.get(`/users/${id}`),
          axiosClient.get(`/reviews/user/${id}`),
          axiosClient.get(`/skills/user/${id}`),
        ]);
        setProfile(userRes.data);
        setReviewsSummary(reviewsRes.data);
        setSkills(skillsRes.data);
      } finally {
        setLoading(false);
      }
    };
    loadPublicProfile();
  }, [id]);

  if (loading) {
    return <div className="container">Cargando perfil...</div>;
  }

  if (!profile) {
    return <div className="container">Usuario no encontrado.</div>;
  }

  return (
    <div className="container">
      <div style={{ marginBottom: '1rem' }}>
        <Link to="/habilidades" className="btn btn-outline btn-sm">
          <ArrowLeft size={14} /> Volver a Habilidades
        </Link>
      </div>

      <div className="grid grid-2" style={{ marginBottom: '1.5rem' }}>
        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1rem' }}>
            <img
              src={profile.avatarUrl || `https://api.dicebear.com/7.x/avataaars/svg?seed=${profile.name}`}
              alt={profile.name}
              className="avatar"
              style={{ width: 72, height: 72 }}
            />
            <div>
              <h1 style={{ fontSize: '1.4rem', fontWeight: 700 }}>{profile.name}</h1>
              {profile.location && (
                <div style={{ fontSize: '0.88rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: 4 }}>
                  <MapPin size={14} /> {profile.location}
                </div>
              )}
              <span className="badge badge-primary" style={{ marginTop: 6 }}>
                <Star size={12} style={{ marginRight: 4 }} />
                {reviewsSummary.averageRating.toFixed(1)} / 5 ({reviewsSummary.totalReviews} reseñas)
              </span>
            </div>
          </div>

          {profile.bio && <p style={{ fontSize: '0.92rem', marginBottom: '0.85rem' }}>{profile.bio}</p>}

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.4rem', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
            {profile.interests && (
              <div><strong>Intereses:</strong> {profile.interests}</div>
            )}
            {profile.availability && (
              <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                <Clock size={14} /> <strong>Disponibilidad:</strong> {profile.availability}
              </div>
            )}
            {profile.preferredModality && (
              <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                <Monitor size={14} /> <strong>Modalidad preferida:</strong> {profile.preferredModality}
              </div>
            )}
          </div>
        </div>

        <div className="card">
          <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>
            Reseñas recibidas ({reviewsSummary.totalReviews})
          </h2>
          {reviewsSummary.reviews.length === 0 ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
              Este usuario aún no ha recibido calificaciones.
            </p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
              {reviewsSummary.reviews.map((rev) => (
                <div key={rev.id} style={{ padding: '0.85rem', background: 'var(--surface-alt)', borderRadius: 8 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.25rem' }}>
                    <strong>{rev.authorName}</strong>
                    <span className="badge badge-warning">★ {rev.rating} / 5</span>
                  </div>
                  <div style={{ fontSize: '0.78rem', color: 'var(--primary)', marginBottom: '0.25rem' }}>
                    {rev.skillTitle}
                  </div>
                  {rev.comment && <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>{rev.comment}</p>}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <h2 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1rem' }}>
        Habilidades publicadas por {profile.name}
      </h2>
      {skills.length === 0 ? (
        <div className="card">No tiene habilidades publicadas.</div>
      ) : (
        <div className="grid grid-3">
          {skills.map((skill) => (
            <div key={skill.id} className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <span className={`badge ${skill.type === 'OFFER' ? 'badge-success' : 'badge-warning'}`}>
                  {skill.type === 'OFFER' ? 'Ofrece' : 'Busca'}
                </span>
                <span className="badge badge-neutral">{skill.categoryName}</span>
              </div>
              <h3 style={{ fontSize: '1.05rem', fontWeight: 600, marginBottom: '0.35rem' }}>{skill.title}</h3>
              <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>{skill.description}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
