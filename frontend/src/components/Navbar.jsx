import { useEffect, useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useApp } from '../context/AppContext';
import { userApi } from '../api/api';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { cities, city, setCity } = useApp();
  const navigate = useNavigate();
  const [q, setQ] = useState('');
  const [unread, setUnread] = useState(0);

  useEffect(() => {
    if (user) userApi.notifications().then((l) => setUnread(l.filter((n) => !n.seen).length)).catch(() => {});
    else setUnread(0);
  }, [user]);

  const onSearch = (e) => {
    e.preventDefault();
    if (q.trim()) navigate(`/movies?q=${encodeURIComponent(q.trim())}`);
  };

  return (
    <nav className="cb-nav">
      <div className="inner">
        <Link to="/" className="logo">Cine<span>Book</span></Link>
        <form className="nav-search" onSubmit={onSearch}>
          <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Search movies, e.g. funny hindi movie…" />
          <button type="submit">Search</button>
        </form>
        <div className="nav-links">
          <NavLink to="/movies">Movies</NavLink>
          <NavLink to="/offers">Offers</NavLink>
          {user && <NavLink to="/wishlist">Wishlist</NavLink>}
          {user && <NavLink to="/my-bookings">My Bookings</NavLink>}
          {isAdmin && <NavLink to="/admin">Admin</NavLink>}
        </div>
        <select className="city-select" value={city} onChange={(e) => setCity(e.target.value)}>
          {cities.length === 0 && <option>{city}</option>}
          {cities.map((c) => <option key={c}>{c}</option>)}
        </select>
        {user ? (
          <div className="d-flex align-items-center gap-3">
            <Link to="/profile" className="bell" title="Notifications">🔔{unread > 0 && <span className="dot">{unread}</span>}</Link>
            <Link to="/profile" className="fw-medium">{user.name.split(' ')[0]}</Link>
            <button className="btn-ghost btn-sm-cb" onClick={() => { logout(); navigate('/'); }}>Logout</button>
          </div>
        ) : (
          <div className="d-flex gap-2">
            <Link to="/login" className="btn-ghost btn-sm-cb">Login</Link>
            <Link to="/register" className="btn-cb btn-sm-cb">Sign up</Link>
          </div>
        )}
      </div>
    </nav>
  );
}
