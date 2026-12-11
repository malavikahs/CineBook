import { useEffect, useState } from 'react';
import { adminApi, movieApi } from '../../api/api';
import { errMsg } from '../../api/client';
import { useApp } from '../../context/AppContext';
import Modal from '../../components/Modal';
import Spinner from '../../components/Spinner';

export default function AdminShows() {
  const { toast } = useApp();
  const [shows, setShows] = useState(null);
  const [movies, setMovies] = useState([]);
  const [screens, setScreens] = useState([]);
  const [form, setForm] = useState(null);

  const load = () => adminApi.shows().then(setShows);
  useEffect(() => { load(); movieApi.list().then(setMovies); adminApi.screens().then(setScreens); }, []);

  const save = async (e) => {
    e.preventDefault();
    try {
      await adminApi.addShow({ movieId: Number(form.movieId), screenId: Number(form.screenId), showTime: form.showTime + ':00', price: Number(form.price) });
      toast('Show created'); setForm(null); load();
    } catch (err) { toast(errMsg(err), 'danger'); }
  };
  const remove = async (s) => {
    if (!window.confirm('Delete this show?')) return;
    try { await adminApi.deleteShow(s.id); toast('Show deleted'); load(); } catch (err) { toast(errMsg(err), 'danger'); }
  };

  if (!shows) return <Spinner />;
  return (
    <div className="fade-in">
      <div className="d-flex justify-content-between mb-3"><h3>Shows</h3><button className="btn-gold" onClick={() => setForm({ movieId: movies[0]?.id || '', screenId: screens[0]?.id || '', showTime: '', price: 200 })}>+ Create show</button></div>
      <div className="cb-card table-wrap">
        <table className="table-cb">
          <thead><tr><th>Movie</th><th>Theatre</th><th>Screen</th><th>Date &amp; time</th><th>Price</th><th>Seats left</th><th></th></tr></thead>
          <tbody>{shows.map((s) => (
            <tr key={s.id}><td>{s.movieTitle}</td><td>{s.theatreName}, {s.city}</td><td>{s.screenName}</td>
              <td>{new Date(s.showTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</td>
              <td>₹{s.price}</td><td>{s.availableSeats}/{s.totalSeats}</td>
              <td className="text-end"><button className="btn-ghost btn-sm-cb" onClick={() => remove(s)}>Delete</button></td></tr>
          ))}</tbody>
        </table>
      </div>
      {form && (
        <Modal title="Create show" onClose={() => setForm(null)}>
          <form onSubmit={save}>
            <label className="form-label">Movie</label>
            <select className="form-select mb-3" value={form.movieId} onChange={(e) => setForm({ ...form, movieId: e.target.value })}>{movies.map((m) => <option key={m.id} value={m.id}>{m.title}</option>)}</select>
            <label className="form-label">Screen</label>
            <select className="form-select mb-3" value={form.screenId} onChange={(e) => setForm({ ...form, screenId: e.target.value })}>{screens.map((s) => <option key={s.id} value={s.id}>{s.theatreName} ({s.city}) – {s.name}</option>)}</select>
            <label className="form-label">Date &amp; time</label>
            <input type="datetime-local" className="form-control mb-3" required value={form.showTime} onChange={(e) => setForm({ ...form, showTime: e.target.value })} />
            <label className="form-label">Base ticket price (₹) – Premium ×1.5, VIP ×2</label>
            <input type="number" min="1" className="form-control mb-3" required value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} />
            <button className="btn-gold">Create show</button>
          </form>
        </Modal>
      )}
    </div>
  );
}
