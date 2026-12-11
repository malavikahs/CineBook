import { useEffect, useState } from 'react';
import { adminApi } from '../../api/api';
import Spinner from '../../components/Spinner';

const money = (n) => '₹' + Number(n || 0).toLocaleString('en-IN', { maximumFractionDigits: 0 });

export default function AdminDashboard() {
  const [s, setS] = useState(null);
  useEffect(() => { adminApi.stats().then(setS).catch(() => setS(false)); }, []);
  if (s === null) return <Spinner />;
  if (s === false) return <div className="cb-card">Could not load statistics.</div>;

  const cards = [
    ['Total revenue', money(s.totalRevenue), 'var(--gold)'], ['Tickets sold', s.ticketsSold, '#36c28a'],
    ['Confirmed bookings', s.confirmedBookings, 'var(--blue)'], ['Cancelled', s.cancelledBookings, '#ff6b81'],
    ['Users', s.totalUsers, 'var(--purple)'], ['Movies', s.totalMovies, 'var(--text)'],
  ];
  const maxRev = Math.max(1, ...s.revenueByMovie.map((r) => r.revenue));
  const maxDay = Math.max(1, ...s.last7Days.map((d) => d.revenue));

  return (
    <div className="fade-in">
      <h3 className="mb-3">Dashboard</h3>
      <div className="row g-3 mb-4">
        {cards.map(([l, v, c]) => (
          <div className="col-6 col-md-4 col-xl-2" key={l}><div className="stat-card"><div className="muted small">{l}</div><div className="num" style={{ color: c }}>{v}</div></div></div>
        ))}
      </div>
      <div className="row g-4">
        <div className="col-xl-6">
          <div className="cb-card">
            <h5>Revenue by movie</h5>
            {s.revenueByMovie.length === 0 && <div className="muted">No confirmed bookings yet. Book a ticket as a user to see data here.</div>}
            {s.revenueByMovie.map((r) => (
              <div className="bar-row" key={r.movie}>
                <span className="lbl" title={r.movie}>{r.movie}</span>
                <div className="bar" style={{ width: `${(r.revenue / maxRev) * 55}%` }} />
                <span>{money(r.revenue)} <span className="muted">({r.tickets})</span></span>
              </div>
            ))}
          </div>
        </div>
        <div className="col-xl-6">
          <div className="cb-card">
            <h5>Last 7 days</h5>
            {s.last7Days.map((d) => (
              <div className="bar-row" key={d.date}>
                <span className="lbl">{d.date}</span>
                <div className="bar" style={{ width: `${(d.revenue / maxDay) * 55}%`, minWidth: 4, background: 'var(--grad-gold)' }} />
                <span>{money(d.revenue)} <span className="muted">({d.bookings})</span></span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
