import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { QRCodeSVG } from 'qrcode.react';
import { bookingApi } from '../api/api';
import Spinner from '../components/Spinner';

export default function Confirmation() {
  const { bookingId } = useParams();
  const [b, setB] = useState(null);

  useEffect(() => { bookingApi.get(bookingId).then(setB).catch(() => setB(false)); }, [bookingId]);

  if (b === null) return <Spinner />;
  if (b === false) return <div className="container"><div className="cb-card">Booking not found.</div></div>;

  // The QR holds booking details - a theatre scanner would read this
  const qr = JSON.stringify({ ref: b.bookingRef, movie: b.movieTitle, show: b.showTime, seats: b.seats });

  return (
    <div className="container fade-in" style={{ maxWidth: 820 }}>
      <div className="text-center mb-4">
        <div style={{ fontSize: '3rem' }}>🎉</div>
        <h3>Booking confirmed!</h3>
        <p className="muted">Show this QR code at the theatre entrance. We also sent a notification to your profile.</p>
      </div>
      <div className="ticket">
        <div className="row g-0">
          <div className="col-md-8 p-4">
            <div className="muted small">MOVIE</div>
            <h3>{b.movieTitle}</h3>
            <div className="row mt-3 g-3">
              <div className="col-6"><div className="muted small">THEATRE</div>{b.theatreName}<br /><span className="muted small">{b.city}</span></div>
              <div className="col-6"><div className="muted small">SCREEN</div>{b.screenName}</div>
              <div className="col-6"><div className="muted small">DATE &amp; TIME</div>{new Date(b.showTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</div>
              <div className="col-6"><div className="muted small">SEATS</div><b className="gold">{b.seats.join(', ')}</b></div>
              <div className="col-6"><div className="muted small">AMOUNT PAID</div>₹{b.finalAmount.toFixed(2)} <span className="muted small">({b.paymentMethod})</span></div>
              <div className="col-6"><div className="muted small">TRANSACTION</div><span className="small">{b.transactionId}</span></div>
            </div>
          </div>
          <div className="col-md-4 stub">
            <div className="qr-box"><QRCodeSVG value={qr} size={150} /></div>
            <div className="mt-3 fw-bold" style={{ letterSpacing: 2 }}>{b.bookingRef}</div>
            <div className={`status ${b.status} mt-1`}>{b.status}</div>
          </div>
        </div>
      </div>
      <div className="text-center mt-4 d-flex gap-3 justify-content-center">
        <button className="btn-ghost" onClick={() => window.print()}>Print ticket</button>
        <Link to="/my-bookings" className="btn-cb">My bookings</Link>
        <Link to="/" className="btn-ghost">Back to home</Link>
      </div>
    </div>
  );
}
