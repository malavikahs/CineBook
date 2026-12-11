import { useEffect, useState } from 'react';
import { adminApi } from '../../api/api';
import { movieApi } from '../../api/api';
import { errMsg } from '../../api/client';
import { useApp } from '../../context/AppContext';
import Modal from '../../components/Modal';
import Spinner from '../../components/Spinner';

const EMPTY = { title: '', description: '', genre: '', language: 'English', durationMins: 120, rating: 0, posterUrl: '', bannerUrl: '', trailerUrl: '', releaseDate: '', castMembers: '', director: '', status: 'NOW_SHOWING' };

export default function AdminMovies() {
  const { toast } = useApp();
  const [list, setList] = useState(null);
  const [edit, setEdit] = useState(null);   // null = closed, object = form
  const load = () => movieApi.list().then(setList);
  useEffect(() => { load(); }, []);

  const set = (k) => (e) => setEdit({ ...edit, [k]: e.target.value });

  const save = async (e) => {
    e.preventDefault();
    const body = { ...edit, durationMins: Number(edit.durationMins), rating: Number(edit.rating), releaseDate: edit.releaseDate || null };
    try {
      if (edit.id) await adminApi.updateMovie(edit.id, body); else await adminApi.addMovie(body);
      toast('Movie saved'); setEdit(null); load();
    } catch (err) { toast(errMsg(err), 'danger'); }
  };

  const remove = async (m) => {
    if (!window.confirm(`Delete "${m.title}"?`)) return;
    try { await adminApi.deleteMovie(m.id); toast('Movie deleted'); load(); } catch (err) { toast(errMsg(err), 'danger'); }
  };

  if (!list) return <Spinner />;
  return (
    <div className="fade-in">
      <div className="d-flex justify-content-between mb-3"><h3>Movies</h3><button className="btn-gold" onClick={() => setEdit({ ...EMPTY })}>+ Add movie</button></div>
      <div className="cb-card table-wrap">
        <table className="table-cb">
          <thead><tr><th>Title</th><th>Genre</th><th>Language</th><th>Rating</th><th>Status</th><th></th></tr></thead>
          <tbody>
            {list.map((m) => (
              <tr key={m.id}>
                <td>{m.title}</td><td>{m.genre}</td><td>{m.language}</td><td>{m.rating.toFixed(1)}</td><td>{m.status}</td>
                <td className="text-end text-nowrap">
                  <button className="btn-ghost btn-sm-cb me-2" onClick={() => setEdit({ ...EMPTY, ...m, releaseDate: m.releaseDate || '' })}>Edit</button>
                  <button className="btn-ghost btn-sm-cb" onClick={() => remove(m)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {edit && (
        <Modal title={edit.id ? 'Edit movie' : 'Add movie'} onClose={() => setEdit(null)}>
          <form onSubmit={save}>
            <div className="row g-3">
              <div className="col-12"><label className="form-label">Title *</label><input className="form-control" required value={edit.title} onChange={set('title')} /></div>
              <div className="col-md-6"><label className="form-label">Genres * (comma separated)</label><input className="form-control" required placeholder="Action,Thriller" value={edit.genre} onChange={set('genre')} /></div>
              <div className="col-md-6"><label className="form-label">Language *</label><input className="form-control" required value={edit.language} onChange={set('language')} /></div>
              <div className="col-md-4"><label className="form-label">Duration (mins)</label><input type="number" min="1" className="form-control" required value={edit.durationMins} onChange={set('durationMins')} /></div>
              <div className="col-md-4"><label className="form-label">Rating (0-10)</label><input type="number" step="0.1" min="0" max="10" className="form-control" value={edit.rating} onChange={set('rating')} /></div>
              <div className="col-md-4"><label className="form-label">Status</label><select className="form-select" value={edit.status} onChange={set('status')}><option>NOW_SHOWING</option><option>UPCOMING</option></select></div>
              <div className="col-md-6"><label className="form-label">Release date</label><input type="date" className="form-control" value={edit.releaseDate} onChange={set('releaseDate')} /></div>
              <div className="col-md-6"><label className="form-label">Director</label><input className="form-control" value={edit.director || ''} onChange={set('director')} /></div>
              <div className="col-12"><label className="form-label">Cast</label><input className="form-control" value={edit.castMembers || ''} onChange={set('castMembers')} /></div>
              <div className="col-12"><label className="form-label">Poster image URL</label><input className="form-control" placeholder="https://…" value={edit.posterUrl || ''} onChange={set('posterUrl')} /></div>
              <div className="col-12"><label className="form-label">Banner image URL</label><input className="form-control" value={edit.bannerUrl || ''} onChange={set('bannerUrl')} /></div>
              <div className="col-12"><label className="form-label">Trailer URL</label><input className="form-control" value={edit.trailerUrl || ''} onChange={set('trailerUrl')} /></div>
              <div className="col-12"><label className="form-label">Description</label><textarea rows="3" className="form-control" value={edit.description || ''} onChange={set('description')} /></div>
            </div>
            <button className="btn-gold mt-3">Save movie</button>
          </form>
        </Modal>
      )}
    </div>
  );
}
