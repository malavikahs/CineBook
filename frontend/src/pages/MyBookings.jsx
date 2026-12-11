import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { bookingApi } from '../api/api';
import { errMsg } from '../api/client';
import { useApp } from '../context/AppContext';
import Spinner from '../components/Spinner';

export default function MyBookings() {
  const { toast } = useApp();
  const [list, setList] = useState(null);
  const [tab, setTab] = useState('ALL');

  const load = () => bookingApi.mine().then(setList).catch(() => setList([]));
  useEffect(() => { load(); }, []);

  const cancel = async (b) => {
    if (!window.confirm(`Cancel booking ${b.bookingRef}?`)) return;
    try { await bookingApi.cancel(b.id); toast('Booking cancelled'); load(); }
    catch (e) { toast(errMsg(e), 'danger'); }
  };

  if (!list) return <Spinner />;
  const shown = list.filter((b) => tab === 'ALL' || b.status === tab);

  return (
    <div className="container fade-in">
      <h3 className="mb-3">My bookings</h3>
      <div className="tabs-cb">
        {['ALL', 'CONFIRMED', 'PENDING', 'CANCELLED', 'EXPIRED'].map((t) => (
          <button key={t} className={tab === t ? 'on' : ''} onClick={() => setTab(t)}>{t[0] + t.slice(1).toLowerCase()}</button>
        ))}
      </div>
      {shown.length === 0 && <div className="cb-card muted">No bookings here yet. <Link to="/movies" className="gold">Browse movies</Link></div>}
      {shown.map((b) => (
        <div className="cb-card mb-3" key={b.id}>
          <div className="d-flex flex-wrap justify-content-between gap-2">
            <div>
              <h5 className="mb-1">{b.movieTitle}</h5>
              <div className="muted small">{b.theatreName}, {b.city} • {b.screenName}</div>
              <div className="muted small">{new Date(b.showTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</div>
              <div className="mt-2">{b.seats.map((s) => <span className="chip" key={s}>{s}</span>)}</div>
            </div>
            <div className="text-end">
              <span className={`status ${b.status}`}>{b.status}</span>
              <div className="fw-semibold mt-2">₹{b.finalAmount.toFixed(2)}</div>
              <div className="muted small">Ref: {b.bookingRef}</div>
            </div>
          </div>
          <div className="mt-3 d-flex gap-2">
            {b.status === 'CONFIRMED' && <Link to={`/confirmation/${b.id}`} className="btn-cb btn-sm-cb">View ticket</Link>}
            {b.status === 'PENDING' && <Link to={`/payment/${b.id}`} className="btn-gold btn-sm-cb">Complete payment</Link>}
            {['CONFIRMED', 'PENDING'].includes(b.status) && new Date(b.showTime) > new Date() && (
              <button className="btn-ghost btn-sm-cb" onClick={() => cancel(b)}>Cancel</button>
            )}
          </div>
        </div>
      ))}
    </div>
  );
}
