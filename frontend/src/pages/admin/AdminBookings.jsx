import { useEffect, useState } from 'react';
import { adminApi } from '../../api/api';
import Spinner from '../../components/Spinner';

export default function AdminBookings() {
  const [list, setList] = useState(null);
  useEffect(() => { adminApi.bookings().then(setList).catch(() => setList([])); }, []);
  if (!list) return <Spinner />;
  return (
    <div className="fade-in">
      <h3 className="mb-3">All bookings ({list.length})</h3>
      <div className="cb-card table-wrap">
        <table className="table-cb">
          <thead><tr><th>Ref</th><th>User</th><th>Movie</th><th>Show</th><th>Seats</th><th>Amount</th><th>Payment</th><th>Status</th></tr></thead>
          <tbody>{list.map((b) => (
            <tr key={b.id}><td>{b.bookingRef}</td><td>{b.userName}<div className="muted small">{b.userEmail}</div></td><td>{b.movieTitle}</td>
              <td>{new Date(b.showTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}<div className="muted small">{b.theatreName}</div></td>
              <td>{b.seats.join(', ')}</td><td>₹{b.finalAmount.toFixed(2)}</td><td>{b.paymentMethod || '-'}</td><td><span className={`status ${b.status}`}>{b.status}</span></td></tr>
          ))}</tbody>
        </table>
      </div>
    </div>
  );
}
