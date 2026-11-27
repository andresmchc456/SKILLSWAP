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
  const [filters, setFilters] = useState({ search: '', categoryId: '', type: '' });

  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newSkill, setNewSkill] = useState({
    categoryId: '',
    title: '',
    description: '',
    type: 'OFFER',
    level: 'INTERMEDIATE',
  });

  const [swapTarget, setSwapTarget] = useState(null);
  const [swapForm, setSwapForm] = useState({ offeredSkillId: '', message: '' });
  const [feedback, setFeedback] = useState('');

  const loadData = useCallback(async () => {
    const params = {};
    if (filters.search) params.search = filters.search;
    if (filters.categoryId) params.categoryId = filters.categoryId;
    if (filters.type) params.type = filters.type;

    const [skillsRes, mineRes, catsRes] = await Promise.all([
      axiosClient.get('/skills', { params }),
      axiosClient.get('/skills/mine'),
      axiosClient.get('/categories'),
    ]);
    setSkills(skillsRes.data);
    setMySkills(mineRes.data);
    setCategories(catsRes.data);
    if (catsRes.data.length > 0 && !newSkill.categoryId) {
      setNewSkill((prev) => ({ ...prev, categoryId: catsRes.data[0].id }));
    }
  }, [filters, newSkill.categoryId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleCreateSkill = async (e) => {
    e.preventDefault();
    await axiosClient.post('/skills', {
      ...newSkill,
      categoryId: Number(newSkill.categoryId),
    });
    setShowCreateModal(false);
    setNewSkill({ categoryId: categories[0]?.id || '', title: '', description: '', type: 'OFFER', level: 'INTERMEDIATE' });
    setFeedback('Habilidad publicada correctamente.');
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

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Habilidades</h1>
          <p className="page-subtitle">Descubre qué ofrece la comunidad o publica tus propias habilidades.</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setShowCreateModal(true)}>
          <Plus size={16} />
          Publicar habilidad
        </button>
      </div>

      {feedback && <div className="alert alert-success">{feedback}</div>}

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div className="grid grid-3">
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
        </div>
      </div>

      <div className="grid grid-3">
        {skills.map((skill) => (
          <SkillCard
            key={skill.id}
            skill={skill}
            isOwner={skill.userId === user?.id}
            onRequestSwap={(s) => setSwapTarget(s)}
            onDelete={handleDeleteSkill}
          />
        ))}
      </div>

      <Modal isOpen={showCreateModal} title="Publicar habilidad" onClose={() => setShowCreateModal(false)}>
        <form onSubmit={handleCreateSkill}>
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
            <label className="form-label">Descripción</label>
            <textarea
              className="form-control"
              rows={3}
              required
              value={newSkill.description}
              onChange={(e) => setNewSkill({ ...newSkill, description: e.target.value })}
            />
          </div>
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
    </div>
  );
}
