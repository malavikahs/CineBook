import { useEffect, useState } from 'react';
import { userApi } from '../api/api';
import { errMsg } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useApp } from '../context/AppContext';

const GENRES = ['Action', 'Comedy', 'Drama', 'Romance', 'Thriller', 'Horror', 'Sci-Fi', 'Animation', 'Family', 'Crime', 'Mystery', 'Adventure'];

export default function Profile() {
  const { user, updateUser } = useAuth();
  const { toast } = useApp();
  const [form, setForm] = useState({ name: user.name, phone: user.phone || '', preferredGenres: user.preferredGenres || '' });
  const [pw, setPw] = useState({ currentPassword: '', newPassword: '' });
  const [notes, setNotes] = useState([]);

  useEffect(() => { userApi.notifications().then(setNotes).catch(() => {}); }, []);

  const genres = form.preferredGenres ? form.preferredGenres.split(',').filter(Boolean) : [];
  const toggleGenre = (g) => {
    const next = genres.includes(g) ? genres.filter((x) => x !== g) : [...genres, g];
    setForm({ ...form, preferredGenres: next.join(',') });
  };

  const save = async (e) => {
    e.preventDefault();
    try { updateUser(await userApi.update(form)); toast('Profile updated'); }
    catch (err) { toast(errMsg(err), 'danger'); }
  };

  const changePw = async (e) => {
    e.preventDefault();
    try { await userApi.password(pw); setPw({ currentPassword: '', newPassword: '' }); toast('Password changed'); }
    catch (err) { toast(errMsg(err), 'danger'); }
  };

  const readAll = async () => { await userApi.readAll(); setNotes(await userApi.notifications()); };

  return (
    <div className="container fade-in">
      <h3 className="mb-3">My profile</h3>
      <div className="row g-4">
        <div className="col-lg-6">
          <form className="cb-card" onSubmit={save}>
            <h5>Details</h5>
            <label className="form-label">Email</label>
            <input className="form-control mb-3" value={user.email} disabled />
            <label className="form-label">Name</label>
            <input className="form-control mb-3" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
            <label className="form-label">Phone</label>
            <input className="form-control mb-3" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            <label className="form-label">Favourite genres (used for AI recommendations)</label>
            <div className="mb-3">
              {GENRES.map((g) => (
                <span key={g} className="chip" style={{ cursor: 'pointer', background: genres.includes(g) ? 'var(--purple)' : undefined, color: genres.includes(g) ? '#fff' : undefined }} onClick={() => toggleGenre(g)}>{g}</span>
              ))}
            </div>
            <button className="btn-cb">Save changes</button>
          </form>

          <form className="cb-card mt-4" onSubmit={changePw}>
            <h5>Change password</h5>
            <input type="password" className="form-control mb-3" placeholder="Current password" required value={pw.currentPassword} onChange={(e) => setPw({ ...pw, currentPassword: e.target.value })} />
            <input type="password" minLength={6} className="form-control mb-3" placeholder="New password (min 6)" required value={pw.newPassword} onChange={(e) => setPw({ ...pw, newPassword: e.target.value })} />
            <button className="btn-ghost">Update password</button>
          </form>
        </div>

        <div className="col-lg-6">
          <div className="cb-card">
            <div className="d-flex justify-content-between align-items-center mb-2">
              <h5 className="mb-0">Notifications</h5>
              <button className="btn-ghost btn-sm-cb" onClick={readAll}>Mark all read</button>
            </div>
            {notes.length === 0 && <div className="muted">Nothing here yet.</div>}
            {notes.map((n) => (
              <div key={n.id} className="py-2" style={{ borderBottom: '1px solid var(--border)', opacity: n.seen ? 0.6 : 1 }}>
                {!n.seen && <span className="gold">● </span>}{n.message}
                <div className="muted small">{new Date(n.createdAt).toLocaleString('en-IN')}</div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
