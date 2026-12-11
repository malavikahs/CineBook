import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { bookingApi } from '../api/api';
import { errMsg } from '../api/client';
import { useApp } from '../context/AppContext';
import Spinner from '../components/Spinner';

const HOLD_MS = 10 * 60 * 1000;   // must match booking.hold-minutes in application.properties

export default function Payment() {
  const { bookingId } = useParams();
  const navigate = useNavigate();
  const { toast } = useApp();
  const [booking, setBooking] = useState(null);
  const [method, setMethod] = useState('UPI');
  const [f, setF] = useState({ upiId: '', cardNumber: '', cardName: '', expiry: '', cvv: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [left, setLeft] = useState(HOLD_MS);

  useEffect(() => {
    bookingApi.get(bookingId).then((b) => {
      if (b.status === 'CONFIRMED') navigate(`/confirmation/${b.id}`, { replace: true });
      else setBooking(b);
    }).catch((e) => { toast(errMsg(e), 'danger'); navigate('/my-bookings'); });
  }, [bookingId]);

  useEffect(() => {
    if (!booking) return;
    const end = new Date(booking.createdAt).getTime() + HOLD_MS;
    const t = setInterval(() => setLeft(Math.max(0, end - Date.now())), 1000);
    return () => clearInterval(t);
  }, [booking]);

  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const pay = async (e) => {
    e.preventDefault();
    setError(''); setBusy(true);
    try {
      await bookingApi.pay({ bookingId: Number(bookingId), method, ...f });
      navigate(`/confirmation/${bookingId}`, { replace: true });
    } catch (err) { setError(errMsg(err)); }
    setBusy(false);
  };

  const cancel = async () => {
    try { await bookingApi.cancel(bookingId); toast('Booking cancelled'); navigate('/'); }
    catch (e) { toast(errMsg(e), 'danger'); }
  };

  if (!booking) return <Spinner />;
  const expired = left === 0 || booking.status !== 'PENDING';
  const mm = String(Math.floor(left / 60000)).padStart(2, '0');
  const ss = String(Math.floor((left % 60000) / 1000)).padStart(2, '0');

  return (
    <div className="container fade-in">
      <div className="row g-4">
        <div className="col-lg-7">
          <form className="cb-card" onSubmit={pay}>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="mb-0">Payment</h4>
              <span className={`status ${expired ? 'EXPIRED' : 'PENDING'}`}>{expired ? 'Hold expired' : `Seats held ${mm}:${ss}`}</span>
            </div>
            <div className="tabs-cb">
              {[['UPI', 'UPI'], ['CARD', 'Credit / Debit card'], ['MOCK', 'Mock payment (demo)']].map(([v, l]) => (
                <button type="button" key={v} className={method === v ? 'on' : ''} onClick={() => { setMethod(v); setError(''); }}>{l}</button>
              ))}
            </div>
            {error && <div className="alert-cb mb-3">{error}</div>}

            {method === 'UPI' && (
              <>
                <label className="form-label">UPI ID</label>
                <input className="form-control mb-3" placeholder="yourname@okbank" value={f.upiId} onChange={set('upiId')} />
              </>
            )}
            {method === 'CARD' && (
              <>
                <label className="form-label">Card number</label>
                <input className="form-control mb-3" placeholder="1234 5678 9012 3456" maxLength={19} value={f.cardNumber} onChange={set('cardNumber')} />
                <label className="form-label">Name on card</label>
                <input className="form-control mb-3" value={f.cardName} onChange={set('cardName')} />
                <div className="row">
                  <div className="col"><label className="form-label">Expiry</label><input className="form-control mb-3" placeholder="MM/YY" maxLength={5} value={f.expiry} onChange={set('expiry')} /></div>
                  <div className="col"><label className="form-label">CVV</label><input type="password" className="form-control mb-3" maxLength={4} value={f.cvv} onChange={set('cvv')} /></div>
                </div>
              </>
            )}
            {method === 'MOCK' && <p className="muted">No real money is used. Click pay and the payment is simulated as successful – perfect for demos.</p>}

            <button className="btn-gold w-100" disabled={busy || expired}>{busy ? 'Processing…' : `Pay ₹${booking.finalAmount.toFixed(2)}`}</button>
            <p className="small muted mt-2 mb-0">This is a simulated gateway. Do not enter real card details.</p>
          </form>
        </div>
        <div className="col-lg-5">
          <div className="cb-card">
            <h5>{booking.movieTitle}</h5>
            <div className="muted small mb-3">{booking.theatreName}, {booking.city}<br />{booking.screenName} • {new Date(booking.showTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</div>
            <div className="mb-2">{booking.seats.map((s) => <span className="chip" key={s}>{s}</span>)}</div>
            <div className="price-line"><span>Tickets</span><span>₹{booking.totalAmount.toFixed(2)}</span></div>
            {booking.discount > 0 && <div className="price-line"><span>Discount ({booking.couponCode})</span><span>− ₹{booking.discount.toFixed(2)}</span></div>}
            <div className="price-line total"><span>Total</span><span>₹{booking.finalAmount.toFixed(2)}</span></div>
            <button className="btn-ghost w-100 mt-3" onClick={cancel}>Cancel &amp; release seats</button>
          </div>
        </div>
      </div>
    </div>
  );
}
