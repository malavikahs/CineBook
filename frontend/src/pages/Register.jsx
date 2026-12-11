import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { errMsg } from '../api/client';

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setBusy(true);
    try {
      await register(form);
      navigate('/profile', { replace: true });   // let the user pick favourite genres
    } catch (err) { setError(errMsg(err)); }
    setBusy(false);
  };

  return (
    <div className="container">
      <div className="auth-wrap cb-card fade-in mt-4">
        <h3 className="mb-1">Create your account</h3>
        <p className="muted">Join CineBook and get <b className="gold">WELCOME50</b> on your first booking.</p>
        {error && <div className="alert-cb mb-3">{error}</div>}
        <form onSubmit={submit}>
          <label className="form-label">Full name</label>
          <input className="form-control mb-3" required value={form.name} onChange={set('name')} />
          <label className="form-label">Email</label>
          <input type="email" className="form-control mb-3" required value={form.email} onChange={set('email')} />
          <label className="form-label">Phone (optional)</label>
          <input className="form-control mb-3" value={form.phone} onChange={set('phone')} />
          <label className="form-label">Password (min 6 characters)</label>
          <input type="password" minLength={6} className="form-control mb-4" required value={form.password} onChange={set('password')} />
          <button className="btn-cb w-100" disabled={busy}>{busy ? 'Creating…' : 'Sign up'}</button>
        </form>
        <p className="mt-3 mb-0 muted">Already registered? <Link to="/login" className="gold">Login</Link></p>
      </div>
    </div>
  );
}
