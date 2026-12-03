import { Link } from 'react-router-dom';
import { MapPin, ArrowLeftRight, Trash2, Flag, Pencil } from 'lucide-react';

const LEVEL_LABELS = {
  BEGINNER: 'Principiante',
  INTERMEDIATE: 'Intermedio',
  ADVANCED: 'Avanzado',
};

export default function SkillCard({ skill, isOwner, onRequestSwap, onEdit, onDelete, onReport }) {
  const isOffer = skill.type === 'OFFER';

  return (
    <div className="card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', gap: '0.85rem' }}>
      <div>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.6rem', gap: '0.5rem' }}>
          <span className={`badge ${isOffer ? 'badge-success' : 'badge-warning'}`}>
            {isOffer ? 'Ofrece' : 'Busca'}
          </span>
          <span className="badge badge-neutral">{skill.categoryName}</span>
        </div>

        <h3 style={{ fontSize: '1.08rem', fontWeight: 600, marginBottom: '0.35rem' }}>{skill.title}</h3>
        <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)', marginBottom: '0.5rem' }}>
          {skill.description}
        </p>
        {skill.availability && (
          <p style={{ fontSize: '0.8rem', color: 'var(--primary)', marginBottom: '0.75rem' }}>
            Disponibilidad: {skill.availability}
          </p>
        )}
      </div>

      <div>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', paddingTop: '0.75rem', borderTop: '1px solid var(--border)', marginBottom: '0.75rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.55rem' }}>
            <img
              src={skill.userAvatarUrl || `https://api.dicebear.com/7.x/avataaars/svg?seed=${skill.userName}`}
              alt={skill.userName}
              className="avatar"
              style={{ width: 32, height: 32 }}
            />
            <div>
              <Link
                to={`/usuarios/${skill.userId}`}
                style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--primary)', textDecoration: 'underline' }}
                title="Ver perfil público"
              >
                {skill.userName}
              </Link>
              {skill.userLocation && (
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: 3 }}>
                  <MapPin size={11} />
                  {skill.userLocation}
                </div>
              )}
            </div>
          </div>
          <span className="badge badge-primary">{LEVEL_LABELS[skill.level] || skill.level}</span>
        </div>

        {isOwner ? (
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              style={{ flex: 1 }}
              onClick={() => onEdit?.(skill)}
            >
              <Pencil size={14} />
              Editar
            </button>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              style={{ flex: 1, color: 'var(--danger)' }}
              onClick={() => onDelete?.(skill.id)}
            >
              <Trash2 size={14} />
              Eliminar
            </button>
          </div>
        ) : (
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              type="button"
              className="btn btn-primary btn-sm"
              style={{ flex: 1 }}
              onClick={() => onRequestSwap?.(skill)}
            >
              <ArrowLeftRight size={14} />
              Solicitar intercambio
            </button>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              title="Reportar publicación"
              onClick={() => onReport?.(skill)}
              style={{ color: 'var(--warning)' }}
            >
              <Flag size={14} />
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
