import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { bookingApi, couponApi, showApi } from '../api/api';
import { errMsg } from '../api/client';
import { useApp } from '../context/AppContext';
import Spinner from '../components/Spinner';

export default function SeatSelection() {
  const { showId } = useParams();
  const navigate = useNavigate();
  const { toast } = useApp();
  const [show, setShow] = useState(null);
  const [seats, setSeats] = useState(null);
  const [selected, setSelected] = useState([]);
  const [code, setCode] = useState('');
  const [coupon, setCoupon] = useState(null);   // {valid, code, discount, message}
  const [busy, setBusy] = useState(false);

  const load = () => showApi.seats(showId).then(setSeats).catch((e) => toast(errMsg(e), 'danger'));
  useEffect(() => {
    showApi.get(showId).then(setShow).catch(() => setShow(false));
    load();
  }, [showId]);

  const rows = useMemo(() => {
    const m = {};
    (seats || []).forEach((s) => { (m[s.rowLabel] ||= []).push(s); });
    return Object.entries(m);
  }, [seats]);

  const chosen = (seats || []).filter((s) => selected.includes(s.id));
  const total = chosen.reduce((sum, s) => sum + s.price, 0);
  const discount = coupon?.valid ? coupon.discount : 0;

  // a coupon depends on the total, so re-check it whenever the seats change
  useEffect(() => { if (coupon?.valid) applyCoupon(code, true); }, [total]);

  const toggle = (s) => {
    if (s.booked) return;
    if (!selected.includes(s.id) && selected.length >= 8) { toast('You can select up to 8 seats', 'danger'); return; }
    setSelected((sel) => (sel.includes(s.id) ? sel.filter((i) => i !== s.id) : [...sel, s.id]));
  };

  const applyCoupon = async (c, silent = false) => {
    if (!c.trim() || total === 0) { setCoupon(null); return; }
    try {
      const r = await couponApi.validate(c.trim(), total);
      setCoupon(r);
      if (!silent) toast(r.message, r.valid ? 'success' : 'danger');
    } catch (e) { toast(errMsg(e), 'danger'); }
  };

  const proceed = async () => {
    setBusy(true);
    try {
      const b = await bookingApi.create({ showId: Number(showId), seatIds: selected, couponCode: coupon?.valid ? coupon.code : null });
      navigate(`/payment/${b.id}`);
    } catch (e) {
      toast(errMsg(e), 'danger');
      setSelected([]);
      load();                       // refresh seat map (someone may have booked meanwhile)
    }
    setBusy(false);
  };

  if (show === false) return <div className="container"><div className="cb-card">Show not found.</div></div>;
  if (!show || !seats) return <Spinner />;

  return (
    <div className="container fade-in">
      <div className="mb-3">
        <h4 className="mb-0">{show.movieTitle}</h4>
        <div className="muted">{show.theatreName}, {show.city} • {show.screenName} • {new Date(show.showTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</div>
      </div>
      <div className="row g-4">
        <div className="col-lg-8">
          <div className="cb-card">
            <div className="screen-curve">SCREEN THIS WAY</div>
            <div className="seat-wrap">
              <div className="seat-grid">
                {rows.map(([label, list]) => (
                  <div className="seat-row" key={label}>
                    <span className="row-label">{label}</span>
                    {list.map((s) => (
                      <button key={s.id} disabled={s.booked} title={`${label}${s.seatNumber} • ${s.type} • ₹${s.price}`}
                        className={`seat ${s.type} ${selected.includes(s.id) ? 'selected' : ''}`} onClick={() => toggle(s)}>
                        {s.seatNumber}
                      </button>
                    ))}
                  </div>
                ))}
              </div>
            </div>
            <div className="legend">
              <span><i style={{ borderColor: '#36c28a' }} />Regular</span>
              <span><i style={{ borderColor: 'var(--blue)' }} />Premium (1.5x)</span>
              <span><i style={{ borderColor: 'var(--gold)' }} />VIP (2x)</span>
              <span><i style={{ background: 'var(--purple)', borderColor: 'var(--purple)' }} />Selected</span>
              <span><i style={{ background: '#2a2f4d', borderColor: '#2a2f4d' }} />Booked</span>
            </div>
          </div>
        </div>

        <div className="col-lg-4">
          <div className="cb-card sticky-summary">
            <h5>Booking summary</h5>
            {chosen.length === 0 ? <p className="muted">Pick your seats from the layout.</p> : (
              <>
                <div className="mb-2">{chosen.map((s) => <span className="chip" key={s.id}>{s.rowLabel}{s.seatNumber}</span>)}</div>
                <div className="price-line"><span>{chosen.length} ticket(s)</span><span>₹{total.toFixed(2)}</span></div>
                <div className="input-group my-3">
                  <input className="form-control" placeholder="Coupon code" value={code} onChange={(e) => { setCode(e.target.value.toUpperCase()); setCoupon(null); }} />
                  <button className="btn-ghost" type="button" onClick={() => applyCoupon(code)}>Apply</button>
                </div>
                {coupon && <div className={`small mb-2 ${coupon.valid ? 'gold' : 'text-danger'}`}>{coupon.message}</div>}
                {discount > 0 && <div className="price-line"><span>Discount ({coupon.code})</span><span>− ₹{discount.toFixed(2)}</span></div>}
                <div className="price-line total"><span>To pay</span><span>₹{(total - discount).toFixed(2)}</span></div>
              </>
            )}
            <button className="btn-gold w-100 mt-3" disabled={chosen.length === 0 || busy} onClick={proceed}>
              {busy ? 'Holding seats…' : 'Proceed to payment'}
            </button>
            <div className="small muted mt-2">Seats are held for 10 minutes while you pay.</div>
          </div>
        </div>
      </div>
    </div>
  );
}
