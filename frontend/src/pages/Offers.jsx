import { useEffect, useState } from 'react';
import { couponApi } from '../api/api';
import { useApp } from '../context/AppContext';
import Spinner from '../components/Spinner';

export default function Offers() {
  const { toast } = useApp();
  const [coupons, setCoupons] = useState(null);
  useEffect(() => { couponApi.list().then(setCoupons).catch(() => setCoupons([])); }, []);

  const copy = (code) => { navigator.clipboard?.writeText(code); toast(`Code ${code} copied`); };

  if (!coupons) return <Spinner />;
  return (
    <div className="container fade-in">
      <h3 className="mb-3">Offers &amp; coupons</h3>
      <div className="row g-4">
        {coupons.map((c) => (
          <div className="col-md-6 col-lg-4" key={c.id}>
            <div className="coupon-card">
              <div className="code">{c.code}</div>
              <div className="my-2">{c.description}</div>
              <div className="muted small mb-3">
                {c.minAmount > 0 ? `Min order ₹${c.minAmount}` : 'No minimum order'} • Valid till {c.validTill}
              </div>
              <button className="btn-gold btn-sm-cb" onClick={() => copy(c.code)}>Copy code</button>
            </div>
          </div>
        ))}
        {coupons.length === 0 && <div className="cb-card muted">No offers right now. Check back soon!</div>}
      </div>
    </div>
  );
}
