import { useEffect, useState } from 'react';
import { Save, Plus, Trash2, Star } from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

export default function PerfilPage() {
  const { user, isAdmin, updateUser } = useAuth();
  const [form, setForm] = useState({
    name: user?.name || '',
    location: user?.location || '',
    bio: user?.bio || '',
    interests: user?.interests || '',
    availability: user?.availability || '',
    preferredModality: user?.preferredModality || 'VIRTUAL',
    avatarUrl: user?.avatarUrl || '',
  });
  const [message, setMessage] = useState('');

  const [categories, setCategories] = useState([]);
  const [newCategory, setNewCategory] = useState({ name: '', description: '' });
  const [reviewsSummary, setReviewsSummary] = useState({ averageRating: 0, totalReviews: 0, reviews: [] });

  useEffect(() => {
    if (user?.id) {
      axiosClient.get(`/reviews/user/${user.id}`).then((res) => setReviewsSummary(res.data));
    }
    if (isAdmin) {
      axiosClient.get('/categories').then((res) => setCategories(res.data));
    }
  }, [isAdmin, user?.id]);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    const { data } = await axiosClient.put('/users/me', form);
    updateUser(data);
    setMessage('Perfil actualizado correctamente.');
  };

  const handleAddCategory = async (e) => {
    e.preventDefault();
    const { data } = await axiosClient.post('/categories', newCategory);
    setCategories([...categories, data]);
    setNewCategory({ name: '', description: '' });
  };

  const handleDeleteCategory = async (id) => {
    await axiosClient.delete(`/categories/${id}`);
    setCategories(categories.filter((c) => c.id !== id));
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Mi Perfil</h1>
          <p className="page-subtitle">Actualiza tu información pública para otros miembros.</p>
        </div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}

      <div className="grid grid-2">
        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1.25rem' }}>
            <img
              src={form.avatarUrl || `https://api.dicebear.com/7.x/avataaars/svg?seed=${user?.name}`}
              alt={user?.name}
              className="avatar"
              style={{ width: 64, height: 64 }}
            />
            <div>
              <div style={{ fontWeight: 700, fontSize: '1.1rem' }}>{user?.name}</div>
              <div style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>{user?.email}</div>
              <span className="badge badge-primary" style={{ marginTop: 4 }}>{user?.role}</span>
            </div>
          </div>

          <form onSubmit={handleSaveProfile}>
            <div className="form-group">
              <label className="form-label">Nombre</label>
              <input
                type="text"
                className="form-control"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label className="form-label">Ubicación</label>
              <input
                type="text"
                className="form-control"
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">URL del Avatar</label>
              <input
                type="url"
                className="form-control"
                value={form.avatarUrl}
                onChange={(e) => setForm({ ...form, avatarUrl: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Biografía</label>
              <textarea
                className="form-control"
                rows={3}
                value={form.bio}
                onChange={(e) => setForm({ ...form, bio: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Intereses</label>
              <input
                type="text"
                className="form-control"
                placeholder="Ej. Desarrollo web, inglés, diseño UI"
                value={form.interests}
                onChange={(e) => setForm({ ...form, interests: e.target.value })}
              />
            </div>
            <div className="grid grid-2">
              <div className="form-group">
                <label className="form-label">Disponibilidad</label>
                <select
                  className="form-control"
                  value={form.availability}
                  onChange={(e) => setForm({ ...form, availability: e.target.value })}
                >
                  <option value="">Selecciona tu disponibilidad...</option>
                  <option value="Mañanas (Lun - Vie)">Mañanas (Lun - Vie)</option>
                  <option value="Tardes (Lun - Vie)">Tardes (Lun - Vie)</option>
                  <option value="Noches (Lun - Vie)">Noches (Lun - Vie)</option>
                  <option value="Fines de semana">Fines de semana</option>
                  <option value="Horario flexible">Horario flexible</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Modalidad preferida</label>
                <select
                  className="form-control"
                  value={form.preferredModality}
                  onChange={(e) => setForm({ ...form, preferredModality: e.target.value })}
                >
                  <option value="VIRTUAL">Virtual</option>
                  <option value="IN_PERSON">Presencial</option>
                  <option value="HYBRID">Híbrida</option>
                </select>
              </div>
            </div>
            <button type="submit" className="btn btn-primary">
              <Save size={16} /> Guardar cambios
            </button>
          </form>
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h2 style={{ fontSize: '1.15rem', fontWeight: 700 }}>Mis Reseñas Recibidas</h2>
            <span className="badge badge-primary" style={{ fontSize: '0.85rem' }}>
              <Star size={14} style={{ marginRight: 4 }} />
              {reviewsSummary.averageRating.toFixed(1)} / 5 ({reviewsSummary.totalReviews})
            </span>
          </div>
          {reviewsSummary.reviews.length === 0 ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
              Aún no has recibido calificaciones de sesiones completadas.
            </p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
              {reviewsSummary.reviews.map((rev) => (
                <div
                  key={rev.id}
                  style={{ padding: '0.85rem', background: 'var(--surface-alt)', borderRadius: 8 }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.3rem' }}>
                    <strong>{rev.authorName}</strong>
                    <span className="badge badge-warning">★ {rev.rating} / 5</span>
                  </div>
                  <div style={{ fontSize: '0.78rem', color: 'var(--primary)', marginBottom: '0.3rem' }}>
                    {rev.skillTitle}
                  </div>
                  {rev.comment && <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>{rev.comment}</p>}
                </div>
              ))}
            </div>
          )}
        </div>

        {isAdmin && (
          <div className="card">
            <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem' }}>
              Administración de Categorías
            </h2>
            <form onSubmit={handleAddCategory} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
              <input
                type="text"
                className="form-control"
                placeholder="Nueva categoría"
                value={newCategory.name}
                onChange={(e) => setNewCategory({ ...newCategory, name: e.target.value })}
                required
              />
              <button type="submit" className="btn btn-primary">
                <Plus size={16} />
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
                    padding: '0.5rem 0.75rem',
                    background: 'var(--surface-alt)',
                    borderRadius: 8,
                  }}
                >
                  <span style={{ fontWeight: 500 }}>{cat.name}</span>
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
    </div>
  );
}
