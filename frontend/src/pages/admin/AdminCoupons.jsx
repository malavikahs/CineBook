import { useEffect, useState } from 'react';
import { adminApi } from '../../api/api';
import { errMsg } from '../../api/client';
import { useApp } from '../../context/AppContext';
import Modal from '../../components/Modal';
import Spinner from '../../components/Spinner';

const EMPTY = { code: '', description: '', discountPercent: 10, maxDiscount: 100, minAmount: 0, validTill: '', active: true };

export default function AdminCoupons() {
  const { toast } = useApp();
  const [list, setList] = useState(null);
  const [form, setForm] = useState(null);
  const load = () => adminApi.coupons().then(setList);
  useEffect(() => { load(); }, []);

  const save = async (e) => {
    e.preventDefault();
    const body = { ...form, discountPercent: Number(form.discountPercent), maxDiscount: Number(form.maxDiscount), minAmount: Number(form.minAmount) };
    try {
      if (form.id) await adminApi.updateCoupon(form.id, body); else await adminApi.addCoupon(body);
      toast('Coupon saved'); setForm(null); load();
    } catch (err) { toast(errMsg(err), 'danger'); }
  };
  const remove = async (c) => {
    if (!window.confirm(`Delete ${c.code}?`)) return;
    try { await adminApi.deleteCoupon(c.id); toast('Coupon deleted'); load(); } catch (err) { toast(errMsg(err), 'danger'); }
  };

  if (!list) return <Spinner />;
  return (
    <div className="fade-in">
      <div className="d-flex justify-content-between mb-3"><h3>Coupons</h3><button className="btn-gold" onClick={() => setForm({ ...EMPTY })}>+ Add coupon</button></div>
      <div className="cb-card table-wrap">
        <table className="table-cb">
          <thead><tr><th>Code</th><th>Description</th><th>Discount</th><th>Max</th><th>Min order</th><th>Valid till</th><th>Active</th><th></th></tr></thead>
          <tbody>{list.map((c) => (
            <tr key={c.id}><td className="gold fw-bold">{c.code}</td><td>{c.description}</td><td>{c.discountPercent}%</td><td>₹{c.maxDiscount}</td><td>₹{c.minAmount}</td><td>{c.validTill}</td><td>{c.active ? 'Yes' : 'No'}</td>
              <td className="text-end text-nowrap">
                <button className="btn-ghost btn-sm-cb me-2" onClick={() => setForm({ ...c })}>Edit</button>
                <button className="btn-ghost btn-sm-cb" onClick={() => remove(c)}>Delete</button>
              </td></tr>
          ))}</tbody>
        </table>
      </div>
      {form && (
        <Modal title={form.id ? 'Edit coupon' : 'Add coupon'} onClose={() => setForm(null)}>
          <form onSubmit={save}>
            <div className="row g-3">
              <div className="col-md-6"><label className="form-label">Code</label><input className="form-control" required value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })} /></div>
              <div className="col-md-6"><label className="form-label">Discount %</label><input type="number" min="1" max="100" className="form-control" value={form.discountPercent} onChange={(e) => setForm({ ...form, discountPercent: e.target.value })} /></div>
              <div className="col-md-6"><label className="form-label">Max discount (₹, 0 = no cap)</label><input type="number" min="0" className="form-control" value={form.maxDiscount} onChange={(e) => setForm({ ...form, maxDiscount: e.target.value })} /></div>
              <div className="col-md-6"><label className="form-label">Min order (₹)</label><input type="number" min="0" className="form-control" value={form.minAmount} onChange={(e) => setForm({ ...form, minAmount: e.target.value })} /></div>
              <div className="col-md-6"><label className="form-label">Valid till</label><input type="date" required className="form-control" value={form.validTill} onChange={(e) => setForm({ ...form, validTill: e.target.value })} /></div>
              <div className="col-md-6 d-flex align-items-end"><div className="form-check form-switch"><input className="form-check-input" type="checkbox" id="act" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} /><label htmlFor="act" className="form-check-label">Active</label></div></div>
              <div className="col-12"><label className="form-label">Description</label><input className="form-control" value={form.description || ''} onChange={(e) => setForm({ ...form, description: e.target.value })} /></div>
            </div>
            <button className="btn-gold mt-3">Save coupon</button>
          </form>
        </Modal>
      )}
    </div>
  );
}
