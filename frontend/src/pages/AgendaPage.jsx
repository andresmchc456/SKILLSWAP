import { useEffect, useState, useCallback } from 'react';
import { CalendarPlus, Video, Clock, CheckCircle, Star } from 'lucide-react';
import axiosClient from '../api/axiosClient';
import Modal from '../components/Modal';

const SESSION_BADGE = {
  SCHEDULED: 'badge-primary',
  COMPLETED: 'badge-success',
  CANCELLED: 'badge-danger',
};

export default function AgendaPage() {
  const [sessions, setSessions] = useState([]);
  const [acceptedSwaps, setAcceptedSwaps] = useState([]);
  const [reviewedSessionIds, setReviewedSessionIds] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [reviewTarget, setReviewTarget] = useState(null);
  const [reviewForm, setReviewForm] = useState({ rating: 5, comment: '' });
  const [feedback, setFeedback] = useState('');
  const [form, setForm] = useState({
    swapRequestId: '',
    scheduledAt: '',
    durationMinutes: 60,
    modality: 'VIRTUAL',
    meetingLink: '',
    notes: '',
  });

  const loadAgenda = useCallback(async () => {
    const [sessionsRes, swapsRes, reviewedRes] = await Promise.all([
      axiosClient.get('/sessions'),
      axiosClient.get('/swaps'),
      axiosClient.get('/reviews/my-reviewed-sessions'),
    ]);
    setSessions(sessionsRes.data);
    setReviewedSessionIds(reviewedRes.data);
    const accepted = swapsRes.data.filter((s) => s.status === 'ACCEPTED');
    setAcceptedSwaps(accepted);
    if (accepted.length > 0 && !form.swapRequestId) {
      setForm((prev) => ({ ...prev, swapRequestId: accepted[0].id }));
    }
  }, [form.swapRequestId]);

  useEffect(() => {
    loadAgenda();
  }, [loadAgenda]);

  const handleCreate = async (e) => {
    e.preventDefault();
    await axiosClient.post('/sessions', {
      ...form,
      swapRequestId: Number(form.swapRequestId),
      durationMinutes: Number(form.durationMinutes),
    });
    setShowModal(false);
    setForm({ swapRequestId: acceptedSwaps[0]?.id || '', scheduledAt: '', durationMinutes: 60, modality: 'VIRTUAL', meetingLink: '', notes: '' });
    loadAgenda();
  };

  const updateStatus = async (id, status) => {
    await axiosClient.patch(`/sessions/${id}/status`, { status });
    loadAgenda();
  };

  const handleSubmitReview = async (e) => {
    e.preventDefault();
    await axiosClient.post('/reviews', {
      sessionId: reviewTarget.id,
      rating: Number(reviewForm.rating),
      comment: reviewForm.comment,
    });
    setReviewTarget(null);
    setReviewForm({ rating: 5, comment: '' });
    setFeedback('¡Gracias por tu calificación!');
    loadAgenda();
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Agenda de Sesiones</h1>
          <p className="page-subtitle">Organiza tus sesiones 1 a 1 de intercambio.</p>
        </div>
        <button
          type="button"
          className="btn btn-primary"
          disabled={acceptedSwaps.length === 0}
          onClick={() => setShowModal(true)}
          title={acceptedSwaps.length === 0 ? 'Necesitas un intercambio aceptado primero' : ''}
        >
          <CalendarPlus size={16} />
          Agendar sesión
        </button>
      </div>

      {feedback && <div className="alert alert-success">{feedback}</div>}

      {sessions.length === 0 ? (
        <div className="card">No tienes sesiones agendadas por el momento.</div>
      ) : (
        <div className="grid grid-2">
          {sessions.map((s) => (
            <div key={s.id} className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <div style={{ display: 'flex', gap: '0.4rem' }}>
                  <span className={`badge ${SESSION_BADGE[s.status]}`}>{s.status}</span>
                  <span className="badge badge-neutral">
                    {s.modality === 'IN_PERSON' ? 'Presencial' : 'Virtual'}
                  </span>
                </div>
                <span style={{ fontSize: '0.82rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: 4 }}>
                  <Clock size={14} /> {s.durationMinutes} min
                </span>
              </div>
              <h3 style={{ fontSize: '1.05rem', fontWeight: 600 }}>{s.skillTitle}</h3>
              <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)', margin: '0.35rem 0' }}>
                Participantes: <strong>{s.requesterName}</strong> &amp; <strong>{s.providerName}</strong>
              </p>
              <p style={{ fontSize: '0.88rem', marginBottom: '0.5rem' }}>
                Fecha: <strong>{new Date(s.scheduledAt).toLocaleString()}</strong>
              </p>
              {s.notes && <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '0.75rem' }}>{s.notes}</p>}

              <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                {s.meetingLink && (
                  <a href={s.meetingLink} target="_blank" rel="noreferrer" className="btn btn-outline btn-sm">
                    <Video size={14} /> Unirse
                  </a>
                )}
                {s.status === 'SCHEDULED' && (
                  <button type="button" className="btn btn-success btn-sm" onClick={() => updateStatus(s.id, 'COMPLETED')}>
                    <CheckCircle size={14} /> Completar
                  </button>
                )}
                {s.status === 'COMPLETED' && (
                  reviewedSessionIds.includes(s.id) ? (
                    <span className="badge badge-primary">
                      <Star size={12} style={{ marginRight: 4 }} /> Ya calificada
                    </span>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-primary btn-sm"
                      onClick={() => setReviewTarget(s)}
                    >
                      <Star size={14} /> Calificar experiencia
                    </button>
                  )
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal isOpen={showModal} title="Agendar nueva sesión" onClose={() => setShowModal(false)}>
        <form onSubmit={handleCreate}>
          <div className="form-group">
            <label className="form-label">Intercambio aceptado</label>
            <select
              className="form-control"
              value={form.swapRequestId}
              onChange={(e) => setForm({ ...form, swapRequestId: e.target.value })}
              required
            >
              {acceptedSwaps.map((sw) => (
                <option key={sw.id} value={sw.id}>
                  {sw.requestedSkillTitle} ({sw.requesterName} ↔ {sw.providerName})
                </option>
              ))}
            </select>
          </div>
          <div className="grid grid-2">
            <div className="form-group">
              <label className="form-label">Fecha y hora</label>
              <input
                type="datetime-local"
                className="form-control"
                value={form.scheduledAt}
                onChange={(e) => setForm({ ...form, scheduledAt: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label className="form-label">Duración (min)</label>
              <input
                type="number"
                min={15}
                step={15}
                className="form-control"
                value={form.durationMinutes}
                onChange={(e) => setForm({ ...form, durationMinutes: e.target.value })}
                required
              />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Modalidad</label>
            <select
              className="form-control"
              value={form.modality}
              onChange={(e) => setForm({ ...form, modality: e.target.value })}
            >
              <option value="VIRTUAL">Virtual</option>
              <option value="IN_PERSON">Presencial</option>
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">Enlace de videollamada o lugar</label>
            <input
              type="url"
              className="form-control"
              value={form.meetingLink}
              onChange={(e) => setForm({ ...form, meetingLink: e.target.value })}
              placeholder="https://meet.jit.si/..."
            />
          </div>
          <div className="form-group">
            <label className="form-label">Notas</label>
            <textarea
              className="form-control"
              rows={2}
              value={form.notes}
              onChange={(e) => setForm({ ...form, notes: e.target.value })}
            />
          </div>
          <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
            Confirmar sesión
          </button>
        </form>
      </Modal>

      <Modal isOpen={Boolean(reviewTarget)} title="Calificar experiencia" onClose={() => setReviewTarget(null)}>
        <form onSubmit={handleSubmitReview}>
          <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)', marginBottom: '1rem' }}>
            Sesión: <strong>{reviewTarget?.skillTitle}</strong>
          </p>
          <div className="form-group">
            <label className="form-label">Puntuación (1 a 5 estrellas)</label>
            <div style={{ display: 'flex', gap: '0.4rem' }}>
              {[1, 2, 3, 4, 5].map((num) => (
                <button
                  key={num}
                  type="button"
                  className={`btn btn-sm ${reviewForm.rating >= num ? 'btn-primary' : 'btn-outline'}`}
                  onClick={() => setReviewForm({ ...reviewForm, rating: num })}
                >
                  <Star size={14} /> {num}
                </button>
              ))}
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Comentario</label>
            <textarea
              className="form-control"
              rows={3}
              required
              placeholder="Comparte cómo fue tu experiencia en el intercambio..."
              value={reviewForm.comment}
              onChange={(e) => setReviewForm({ ...reviewForm, comment: e.target.value })}
            />
          </div>
          <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
            Enviar calificación
          </button>
        </form>
      </Modal>
    </div>
  );
}
