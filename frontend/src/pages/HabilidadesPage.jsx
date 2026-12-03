import { useEffect, useState, useCallback } from 'react';
import { Plus, Search } from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import SkillCard from '../components/SkillCard';
import Modal from '../components/Modal';

export default function HabilidadesPage() {
  const { user } = useAuth();
  const [skills, setSkills] = useState([]);
  const [mySkills, setMySkills] = useState([]);
  const [categories, setCategories] = useState([]);
  const [filters, setFilters] = useState({ search: '', categoryId: '', type: '', level: '' });

  const [showCreateModal, setShowCreateModal] = useState(false);
  const [editingSkillId, setEditingSkillId] = useState(null);
  const [newSkill, setNewSkill] = useState({
    categoryId: '',
    title: '',
    description: '',
    type: 'OFFER',
    level: 'INTERMEDIATE',
    availability: '',
  });

  const [swapTarget, setSwapTarget] = useState(null);
  const [swapForm, setSwapForm] = useState({ offeredSkillId: '', message: '' });
  const [reportTarget, setReportTarget] = useState(null);
  const [reportReason, setReportReason] = useState('');
  const [feedback, setFeedback] = useState('');

  useEffect(() => {
    axiosClient.get('/categories').then((res) => {
      setCategories(res.data);
      if (res.data.length > 0) {
        setNewSkill((prev) => (prev.categoryId ? prev : { ...prev, categoryId: res.data[0].id }));
      }
    });
  }, []);

  const loadData = useCallback(async () => {
    const params = {};
    if (filters.search) params.search = filters.search;
    if (filters.categoryId) params.categoryId = filters.categoryId;
    if (filters.type) params.type = filters.type;
    if (filters.level) params.level = filters.level;

    const [skillsRes, mineRes] = await Promise.all([
      axiosClient.get('/skills', { params }),
      axiosClient.get('/skills/mine'),
    ]);
    setSkills(skillsRes.data);
    setMySkills(mineRes.data);
  }, [filters]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const openCreateModal = () => {
    setEditingSkillId(null);
    setNewSkill({
      categoryId: categories[0]?.id || '',
      title: '',
      description: '',
      type: 'OFFER',
      level: 'INTERMEDIATE',
      availability: '',
    });
    setShowCreateModal(true);
  };

  const openEditModal = (skill) => {
    setEditingSkillId(skill.id);
    setNewSkill({
      categoryId: skill.categoryId,
      title: skill.title,
      description: skill.description,
      type: skill.type,
      level: skill.level,
      availability: skill.availability || '',
    });
    setShowCreateModal(true);
  };

  const handleSaveSkill = async (e) => {
    e.preventDefault();
    const payload = {
      ...newSkill,
      categoryId: Number(newSkill.categoryId),
    };
    if (editingSkillId) {
      await axiosClient.put(`/skills/${editingSkillId}`, payload);
      setFeedback('Habilidad actualizada correctamente.');
    } else {
      await axiosClient.post('/skills', payload);
      setFeedback('Habilidad publicada correctamente.');
    }
    setShowCreateModal(false);
    setEditingSkillId(null);
    setNewSkill({ categoryId: categories[0]?.id || '', title: '', description: '', type: 'OFFER', level: 'INTERMEDIATE', availability: '' });
    loadData();
  };

  const handleDeleteSkill = async (id) => {
    await axiosClient.delete(`/skills/${id}`);
    setFeedback('Habilidad eliminada.');
    loadData();
  };

  const handleSendSwap = async (e) => {
    e.preventDefault();
    await axiosClient.post('/swaps', {
      requestedSkillId: swapTarget.id,
      offeredSkillId: swapForm.offeredSkillId ? Number(swapForm.offeredSkillId) : null,
      message: swapForm.message,
    });
    setSwapTarget(null);
    setSwapForm({ offeredSkillId: '', message: '' });
    setFeedback('Solicitud de intercambio enviada.');
  };

  const handleReportSkill = async (e) => {
    e.preventDefault();
    await axiosClient.post(`/skills/${reportTarget.id}/report`, { reason: reportReason });
    setReportTarget(null);
    setReportReason('');
    setFeedback('Publicación reportada para revisión del administrador.');
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Habilidades</h1>
          <p className="page-subtitle">Descubre qué ofrece la comunidad o publica tus propias habilidades.</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={openCreateModal}>
          <Plus size={16} />
          Publicar habilidad
        </button>
      </div>

      {feedback && <div className="alert alert-success">{feedback}</div>}

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div className="grid grid-4">
          <div style={{ position: 'relative' }}>
            <Search size={16} style={{ position: 'absolute', left: 10, top: 12, color: 'var(--text-muted)' }} />
            <input
              type="text"
              className="form-control"
              style={{ paddingLeft: '2.1rem' }}
              placeholder="Buscar por título o descripción..."
              value={filters.search}
              onChange={(e) => setFilters({ ...filters, search: e.target.value })}
            />
          </div>
          <select
            className="form-control"
            value={filters.categoryId}
            onChange={(e) => setFilters({ ...filters, categoryId: e.target.value })}
          >
            <option value="">Todas las categorías</option>
            {categories.map((cat) => (
              <option key={cat.id} value={cat.id}>
                {cat.name}
              </option>
            ))}
          </select>
          <select
            className="form-control"
            value={filters.type}
            onChange={(e) => setFilters({ ...filters, type: e.target.value })}
          >
            <option value="">Todos los tipos</option>
            <option value="OFFER">Ofrecidas (OFFER)</option>
            <option value="SEEK">Buscadas (SEEK)</option>
          </select>
          <select
            className="form-control"
            value={filters.level}
            onChange={(e) => setFilters({ ...filters, level: e.target.value })}
          >
            <option value="">Todos los niveles</option>
            <option value="BEGINNER">Principiante</option>
            <option value="INTERMEDIATE">Intermedio</option>
            <option value="ADVANCED">Avanzado</option>
          </select>
        </div>
      </div>

      <div className="grid grid-3">
        {skills.map((skill) => (
          <SkillCard
            key={skill.id}
            skill={skill}
            isOwner={skill.userId === user?.id}
            onRequestSwap={(s) => setSwapTarget(s)}
            onEdit={openEditModal}
            onDelete={handleDeleteSkill}
            onReport={(s) => setReportTarget(s)}
          />
        ))}
      </div>

      <Modal
        isOpen={showCreateModal}
        title={editingSkillId ? 'Editar habilidad' : 'Publicar habilidad'}
        onClose={() => {
          setShowCreateModal(false);
          setEditingSkillId(null);
        }}
      >
        <form onSubmit={handleSaveSkill}>
          <div className="form-group">
            <label className="form-label">Título</label>
            <input
              type="text"
              className="form-control"
              required
              value={newSkill.title}
              onChange={(e) => setNewSkill({ ...newSkill, title: e.target.value })}
              placeholder="Ej. Mentoría en React y TypeScript"
            />
          </div>
          <div className="form-group">
            <label className="form-label">Categoría</label>
            <select
              className="form-control"
              value={newSkill.categoryId}
              onChange={(e) => setNewSkill({ ...newSkill, categoryId: e.target.value })}
              required
            >
              <option value="" disabled>Selecciona una categoría...</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
          </div>
          <div className="grid grid-2">
            <div className="form-group">
              <label className="form-label">Tipo</label>
              <select
                className="form-control"
                value={newSkill.type}
                onChange={(e) => setNewSkill({ ...newSkill, type: e.target.value })}
              >
                <option value="OFFER">Ofrezco enseñar</option>
                <option value="SEEK">Busco aprender</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Nivel</label>
              <select
                className="form-control"
                value={newSkill.level}
                onChange={(e) => setNewSkill({ ...newSkill, level: e.target.value })}
              >
                <option value="BEGINNER">Principiante</option>
                <option value="INTERMEDIATE">Intermedio</option>
                <option value="ADVANCED">Avanzado</option>
              </select>
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Disponibilidad</label>
            <select
              className="form-control"
              value={newSkill.availability}
              onChange={(e) => setNewSkill({ ...newSkill, availability: e.target.value })}
              required
            >
              <option value="" disabled>Selecciona tu disponibilidad...</option>
              <option value="Mañanas (Lun - Vie)">Mañanas (Lun - Vie)</option>
              <option value="Tardes (Lun - Vie)">Tardes (Lun - Vie)</option>
              <option value="Noches (Lun - Vie)">Noches (Lun - Vie)</option>
              <option value="Fines de semana">Fines de semana</option>
              <option value="Horario flexible">Horario flexible</option>
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">Descripción</label>
            <textarea
              className="form-control"
              rows={3}
              required
              value={newSkill.description}
              onChange={(e) => setNewSkill({ ...newSkill, description: e.target.value })}
            />
          </div>

          {newSkill.title && (
            <div style={{ padding: '0.75rem', background: 'var(--surface-alt)', borderRadius: 8, marginBottom: '1rem' }}>
              <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', marginBottom: '0.25rem' }}>
                Vista previa
              </div>
              <div style={{ display: 'flex', gap: '0.4rem', marginBottom: '0.3rem' }}>
                <span className={`badge ${newSkill.type === 'OFFER' ? 'badge-success' : 'badge-warning'}`}>
                  {newSkill.type === 'OFFER' ? 'Ofrece' : 'Busca'}
                </span>
                <span className="badge badge-primary">{newSkill.level}</span>
              </div>
              <div style={{ fontWeight: 600 }}>{newSkill.title}</div>
              {newSkill.description && (
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{newSkill.description}</div>
              )}
            </div>
          )}

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
            Guardar publicación
          </button>
        </form>
      </Modal>

      <Modal isOpen={Boolean(swapTarget)} title="Solicitar intercambio" onClose={() => setSwapTarget(null)}>
        <form onSubmit={handleSendSwap}>
          <p style={{ fontSize: '0.9rem', marginBottom: '1rem', color: 'var(--text-muted)' }}>
            Habilidad solicitada: <strong>{swapTarget?.title}</strong> ({swapTarget?.userName})
          </p>
          <div className="form-group">
            <label className="form-label">Habilidad que ofreces a cambio (opcional)</label>
            <select
              className="form-control"
              value={swapForm.offeredSkillId}
              onChange={(e) => setSwapForm({ ...swapForm, offeredSkillId: e.target.value })}
            >
              <option value="">Sin especificar</option>
              {mySkills.filter((s) => s.type === 'OFFER').map((s) => (
                <option key={s.id} value={s.id}>{s.title}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">Mensaje</label>
            <textarea
              className="form-control"
              rows={3}
              required
              value={swapForm.message}
              onChange={(e) => setSwapForm({ ...swapForm, message: e.target.value })}
              placeholder="Preséntate y propón cómo realizar el intercambio..."
            />
          </div>
          <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
            Enviar solicitud
          </button>
        </form>
      </Modal>

      <Modal isOpen={Boolean(reportTarget)} title="Reportar publicación" onClose={() => setReportTarget(null)}>
        <form onSubmit={handleReportSkill}>
          <p style={{ fontSize: '0.9rem', marginBottom: '1rem', color: 'var(--text-muted)' }}>
            Reportando: <strong>{reportTarget?.title}</strong> ({reportTarget?.userName})
          </p>
          <div className="form-group">
            <label className="form-label">Motivo del reporte</label>
            <textarea
              className="form-control"
              rows={3}
              required
              minLength={5}
              value={reportReason}
              onChange={(e) => setReportReason(e.target.value)}
              placeholder="Describe brevemente por qué esta publicación debe ser revisada..."
            />
          </div>
          <button type="submit" className="btn btn-danger" style={{ width: '100%' }}>
            Enviar reporte
          </button>
        </form>
      </Modal>
    </div>
  );
}
