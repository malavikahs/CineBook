import { useEffect, useState } from 'react';
import { adminApi } from '../../api/api';
import { errMsg } from '../../api/client';
import { useApp } from '../../context/AppContext';
import Modal from '../../components/Modal';
import Spinner from '../../components/Spinner';

export default function AdminTheatres() {
  const { toast } = useApp();
  const [theatres, setTheatres] = useState(null);
  const [screens, setScreens] = useState([]);
  const [tForm, setTForm] = useState(null);
  const [sForm, setSForm] = useState(null);

  const load = () => { adminApi.theatres().then(setTheatres); adminApi.screens().then(setScreens); };
  useEffect(() => { load(); }, []);

  const run = async (fn, ok) => {
    try { await fn(); toast(ok); setTForm(null); setSForm(null); load(); } catch (e) { toast(errMsg(e), 'danger'); }
  };

  if (!theatres) return <Spinner />;
  return (
    <div className="fade-in">
      <div className="d-flex justify-content-between mb-3"><h3>Theatres</h3><button className="btn-gold" onClick={() => setTForm({ name: '', city: '', address: '' })}>+ Add theatre</button></div>
      <div className="cb-card table-wrap mb-4">
        <table className="table-cb">
          <thead><tr><th>Name</th><th>City</th><th>Address</th><th></th></tr></thead>
          <tbody>{theatres.map((t) => (
            <tr key={t.id}><td>{t.name}</td><td>{t.city}</td><td>{t.address}</td>
              <td className="text-end text-nowrap">
                <button className="btn-ghost btn-sm-cb me-2" onClick={() => setTForm(t)}>Edit</button>
                <button className="btn-ghost btn-sm-cb me-2" onClick={() => setSForm({ theatreId: t.id, name: 'Screen 1', rows: 6, cols: 10 })}>+ Screen</button>
                <button className="btn-ghost btn-sm-cb" onClick={() => window.confirm('Delete theatre?') && run(() => adminApi.deleteTheatre(t.id), 'Theatre deleted')}>Delete</button>
              </td></tr>
          ))}</tbody>
        </table>
      </div>

      <h4>Screens &amp; seats</h4>
      <div className="cb-card table-wrap">
        <table className="table-cb">
          <thead><tr><th>Theatre</th><th>Screen</th><th>Layout</th><th>Seats</th><th></th></tr></thead>
          <tbody>{screens.map((s) => (
            <tr key={s.id}><td>{s.theatreName}</td><td>{s.name}</td><td>{s.rows} rows × {s.cols}</td><td>{s.totalSeats}</td>
              <td className="text-end"><button className="btn-ghost btn-sm-cb" onClick={() => window.confirm('Delete screen and its seats?') && run(() => adminApi.deleteScreen(s.id), 'Screen deleted')}>Delete</button></td></tr>
          ))}</tbody>
        </table>
      </div>

      {tForm && (
        <Modal title={tForm.id ? 'Edit theatre' : 'Add theatre'} onClose={() => setTForm(null)}>
          <form onSubmit={(e) => { e.preventDefault(); run(() => (tForm.id ? adminApi.updateTheatre(tForm.id, tForm) : adminApi.addTheatre(tForm)), 'Theatre saved'); }}>
            <label className="form-label">Name</label><input className="form-control mb-3" required value={tForm.name} onChange={(e) => setTForm({ ...tForm, name: e.target.value })} />
            <label className="form-label">City</label><input className="form-control mb-3" required value={tForm.city} onChange={(e) => setTForm({ ...tForm, city: e.target.value })} />
            <label className="form-label">Address</label><input className="form-control mb-3" value={tForm.address || ''} onChange={(e) => setTForm({ ...tForm, address: e.target.value })} />
            <button className="btn-gold">Save</button>
          </form>
        </Modal>
      )}
      {sForm && (
        <Modal title="Add screen (seats are generated automatically)" onClose={() => setSForm(null)}>
          <form onSubmit={(e) => { e.preventDefault(); run(() => adminApi.addScreen({ ...sForm, rows: Number(sForm.rows), cols: Number(sForm.cols) }), 'Screen created with seats'); }}>
            <label className="form-label">Screen name</label><input className="form-control mb-3" required value={sForm.name} onChange={(e) => setSForm({ ...sForm, name: e.target.value })} />
            <div className="row">
              <div className="col"><label className="form-label">Rows (1-26)</label><input type="number" min="1" max="26" className="form-control mb-3" value={sForm.rows} onChange={(e) => setSForm({ ...sForm, rows: e.target.value })} /></div>
              <div className="col"><label className="form-label">Seats per row (1-30)</label><input type="number" min="1" max="30" className="form-control mb-3" value={sForm.cols} onChange={(e) => setSForm({ ...sForm, cols: e.target.value })} /></div>
            </div>
            <button className="btn-gold">Create screen</button>
          </form>
        </Modal>
      )}
    </div>
  );
}
