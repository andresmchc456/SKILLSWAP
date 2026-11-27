import { useEffect, useState, useCallback } from 'react';
import { Check, X, Ban } from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

const STATUS_BADGE = {
  PENDING: 'badge-warning',
  ACCEPTED: 'badge-success',
  REJECTED: 'badge-danger',
  CANCELLED: 'badge-neutral',
  COMPLETED: 'badge-primary',
};

export default function SolicitudesPage() {
  const { user } = useAuth();
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadRequests = useCallback(async () => {
    try {
      const { data } = await axiosClient.get('/swaps');
      setRequests(data);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadRequests();
  }, [loadRequests]);

  const updateStatus = async (id, status) => {
    await axiosClient.patch(`/swaps/${id}/status`, { status });
    loadRequests();
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Solicitudes de Intercambio</h1>
          <p className="page-subtitle">Gestiona las propuestas recibidas y enviadas.</p>
        </div>
      </div>

      {loading ? (
        <p>Cargando solicitudes...</p>
      ) : requests.length === 0 ? (
        <div className="card">No tienes solicitudes de intercambio registradas.</div>
      ) : (
        <div className="grid">
          {requests.map((req) => {
            const isProvider = req.providerId === user?.id;
            return (
              <div key={req.id} className="card" style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '1rem', alignItems: 'center' }}>
                <div style={{ flex: 1, minWidth: 260 }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.4rem' }}>
                    <span className={`badge ${STATUS_BADGE[req.status]}`}>{req.status}</span>
                    <span className="badge badge-neutral">
                      {isProvider ? 'Recibida' : 'Enviada'}
                    </span>
                  </div>
                  <h3 style={{ fontSize: '1.05rem', fontWeight: 600 }}>{req.requestedSkillTitle}</h3>
                  <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)', margin: '0.25rem 0' }}>
                    De <strong>{req.requesterName}</strong> para <strong>{req.providerName}</strong>
                    {req.offeredSkillTitle ? ` • Ofrece a cambio: ${req.offeredSkillTitle}` : ''}
                  </p>
                  {req.message && (
                    <p style={{ fontSize: '0.88rem', marginTop: '0.35rem', fontStyle: 'italic' }}>
                      &ldquo;{req.message}&rdquo;
                    </p>
                  )}
                </div>

                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  {isProvider && req.status === 'PENDING' && (
                    <>
                      <button type="button" className="btn btn-success btn-sm" onClick={() => updateStatus(req.id, 'ACCEPTED')}>
                        <Check size={14} /> Aceptar
                      </button>
                      <button type="button" className="btn btn-danger btn-sm" onClick={() => updateStatus(req.id, 'REJECTED')}>
                        <X size={14} /> Rechazar
                      </button>
                    </>
                  )}
                  {!isProvider && req.status === 'PENDING' && (
                    <button type="button" className="btn btn-outline btn-sm" onClick={() => updateStatus(req.id, 'CANCELLED')}>
                      <Ban size={14} /> Cancelar
                    </button>
                  )}
                  {req.status === 'ACCEPTED' && (
                    <button type="button" className="btn btn-primary btn-sm" onClick={() => updateStatus(req.id, 'COMPLETED')}>
                      Marcar completado
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
