import { useEffect, useState } from 'react';
import { adminApi } from '../../api/api';
import Spinner from '../../components/Spinner';

export default function AdminUsers() {
  const [list, setList] = useState(null);
  useEffect(() => { adminApi.users().then(setList).catch(() => setList([])); }, []);
  if (!list) return <Spinner />;
  return (
    <div className="fade-in">
      <h3 className="mb-3">Registered users ({list.length})</h3>
      <div className="cb-card table-wrap">
        <table className="table-cb">
          <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Favourite genres</th></tr></thead>
          <tbody>{list.map((u) => (
            <tr key={u.id}><td>{u.id}</td><td>{u.name}</td><td>{u.email}</td><td>{u.phone}</td><td>{u.role.replace('ROLE_', '')}</td><td>{u.preferredGenres}</td></tr>
          ))}</tbody>
        </table>
      </div>
    </div>
  );
}
