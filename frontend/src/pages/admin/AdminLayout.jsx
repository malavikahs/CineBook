import { NavLink, Outlet } from 'react-router-dom';

const LINKS = [
  ['/admin', 'Dashboard', true], ['/admin/movies', 'Movies'], ['/admin/theatres', 'Theatres & Screens'],
  ['/admin/shows', 'Shows'], ['/admin/coupons', 'Coupons'], ['/admin/users', 'Users'], ['/admin/bookings', 'Bookings'],
];

export default function AdminLayout() {
  return (
    <div className="container-fluid px-lg-5">
      <div className="row g-4">
        <div className="col-lg-2">
          <div className="admin-side">
            <div className="fw-bold gold mb-2 px-2">Admin panel</div>
            {LINKS.map(([to, label, end]) => <NavLink key={to} to={to} end={end}>{label}</NavLink>)}
          </div>
        </div>
        <div className="col-lg-10"><Outlet /></div>
      </div>
    </div>
  );
}
