import { useEffect, useState, useCallback } from 'react';
import { Shield, Users, Flag, FolderTree, Trash2, CheckCircle, Plus } from 'lucide-react';
import axiosClient from '../api/axiosClient';

export default function AdminPage() {
  const [activeTab, setActiveTab] = useState('reports');
  const [reportedSkills, setReportedSkills] = useState([]);
  const [users, setUsers] = useState([]);
  const [categories, setCategories] = useState([]);
  const [newCategory, setNewCategory] = useState({ name: '', description: '' });
  const [feedback, setFeedback] = useState('');

  const loadAdminData = useCallback(async () => {
    const [reportedRes, usersRes, catsRes] = await Promise.all([
      axiosClient.get('/skills/reported'),
      axiosClient.get('/users'),
      axiosClient.get('/categories'),
    ]);
    setReportedSkills(reportedRes.data);
    setUsers(usersRes.data);
    setCategories(catsRes.data);
  }, []);

  useEffect(() => {
    loadAdminData();
  }, [loadAdminData]);

  const handleDeleteSkill = async (id) => {
    await axiosClient.delete(`/skills/${id}`);
    setFeedback('Publicación eliminada por moderación.');
    loadAdminData();
  };

  const handleDismissReport = async (id) => {
    await axiosClient.patch(`/skills/${id}/dismiss-report`);
    setFeedback('Reporte descartado.');
    loadAdminData();
  };

  const handleAddCategory = async (e) => {
    e.preventDefault();
    await axiosClient.post('/categories', newCategory);
    setNewCategory({ name: '', description: '' });
    setFeedback('Categoría creada.');
    loadAdminData();
  };

  const handleDeleteCategory = async (id) => {
    await axiosClient.delete(`/categories/${id}`);
    setFeedback('Categoría eliminada.');
    loadAdminData();
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <Shield size={24} color="var(--primary)" />
            Panel de Administración
          </h1>
          <p className="page-subtitle">Modera publicaciones reportadas, consulta usuarios y gestiona categorías.</p>
        </div>
      </div>

      {feedback && <div className="alert alert-success">{feedback}</div>}

      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', flexWrap: 'wrap' }}>
        <button
          type="button"
          className={`btn ${activeTab === 'reports' ? 'btn-primary' : 'btn-outline'}`}
          onClick={() => setActiveTab('reports')}
        >
          <Flag size={16} /> Reportes ({reportedSkills.length})
        </button>
        <button
          type="button"
          className={`btn ${activeTab === 'users' ? 'btn-primary' : 'btn-outline'}`}
          onClick={() => setActiveTab('users')}
        >
          <Users size={16} /> Usuarios ({users.length})
        </button>
        <button
          type="button"
          className={`btn ${activeTab === 'categories' ? 'btn-primary' : 'btn-outline'}`}
          onClick={() => setActiveTab('categories')}
        >
          <FolderTree size={16} /> Categorías ({categories.length})
        </button>
      </div>

      {activeTab === 'reports' && (
        <div className="grid">
          {reportedSkills.length === 0 ? (
            <div className="card">No hay publicaciones reportadas pendientes de revisión.</div>
          ) : (
            reportedSkills.map((skill) => (
              <div key={skill.id} className="card" style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '1rem', alignItems: 'center' }}>
                <div style={{ flex: 1, minWidth: 260 }}>
                  <div style={{ display: 'flex', gap: '0.4rem', marginBottom: '0.4rem' }}>
                    <span className="badge badge-danger">Reportada</span>
                    <span className="badge badge-neutral">{skill.categoryName}</span>
                  </div>
                  <h3 style={{ fontSize: '1.05rem', fontWeight: 600 }}>{skill.title}</h3>
                  <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                    Autor: <strong>{skill.userName}</strong> — {skill.description}
                  </p>
                  <p style={{ fontSize: '0.85rem', color: 'var(--danger)', marginTop: '0.35rem' }}>
                    Motivo: {skill.reportReason}
                  </p>
                </div>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => handleDismissReport(skill.id)}>
                    <CheckCircle size={14} /> Descartar
                  </button>
                  <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDeleteSkill(skill.id)}>
                    <Trash2 size={14} /> Eliminar publicación
                  </button>
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {activeTab === 'users' && (
        <div className="grid grid-2">
          {users.map((u) => (
            <div key={u.id} className="card" style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <img
                src={u.avatarUrl || `https://api.dicebear.com/7.x/avataaars/svg?seed=${u.name}`}
                alt={u.name}
                className="avatar"
                style={{ width: 48, height: 48 }}
              />
              <div style={{ flex: 1 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <strong>{u.name}</strong>
                  <span className={`badge ${u.role === 'ROLE_ADMIN' ? 'badge-primary' : 'badge-neutral'}`}>
                    {u.role}
                  </span>
                </div>
                <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>{u.email}</div>
                {u.location && <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{u.location}</div>}
              </div>
            </div>
          ))}
        </div>
      )}

      {activeTab === 'categories' && (
        <div className="card">
          <form onSubmit={handleAddCategory} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem', flexWrap: 'wrap' }}>
            <input
              type="text"
              className="form-control"
              style={{ flex: 1, minWidth: 180 }}
              placeholder="Nombre de categoría"
              value={newCategory.name}
              onChange={(e) => setNewCategory({ ...newCategory, name: e.target.value })}
              required
            />
            <input
              type="text"
              className="form-control"
              style={{ flex: 2, minWidth: 220 }}
              placeholder="Descripción breve (opcional)"
              value={newCategory.description}
              onChange={(e) => setNewCategory({ ...newCategory, description: e.target.value })}
            />
            <button type="submit" className="btn btn-primary">
              <Plus size={16} /> Crear
            </button>
          </form>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            {categories.map((cat) => (
              <div
                key={cat.id}
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  padding: '0.65rem 0.85rem',
                  background: 'var(--surface-alt)',
                  borderRadius: 8,
                }}
              >
                <div>
                  <strong>{cat.name}</strong>
                  {cat.description && (
                    <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{cat.description}</div>
                  )}
                </div>
                <button
                  type="button"
                  className="btn btn-outline btn-sm"
                  style={{ color: 'var(--danger)' }}
                  onClick={() => handleDeleteCategory(cat.id)}
                >
                  <Trash2 size={14} />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
