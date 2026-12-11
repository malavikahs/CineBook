import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { errMsg } from '../api/client';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setBusy(true);
    try {
      await login(form.email, form.password);
      navigate(location.state?.from || '/', { replace: true });
    } catch (err) { setError(errMsg(err)); }
    setBusy(false);
  };

  return (
    <div className="container">
      <div className="auth-wrap cb-card fade-in mt-4">
        <h3 className="mb-1">Welcome back 🎬</h3>
        <p className="muted">Login to book tickets and get recommendations.</p>
        {error && <div className="alert-cb mb-3">{error}</div>}
        <form onSubmit={submit}>
          <label className="form-label">Email</label>
          <input type="email" className="form-control mb-3" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <label className="form-label">Password</label>
          <input type="password" className="form-control mb-4" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
          <button className="btn-cb w-100" disabled={busy}>{busy ? 'Logging in…' : 'Login'}</button>
        </form>
        <p className="mt-3 mb-0 muted">New here? <Link to="/register" className="gold">Create an account</Link></p>
        <p className="small muted mt-2 mb-0">Demo admin: admin@cinebook.com / Admin@123</p>
      </div>
    </div>
  );
}
