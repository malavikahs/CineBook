import { createContext, useContext, useState } from 'react';
import { authApi } from '../api/api';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('cinebook_user')); } catch { return null; }
  });

  const save = (data) => {
    localStorage.setItem('cinebook_token', data.token);
    localStorage.setItem('cinebook_user', JSON.stringify(data.user));
    setUser(data.user);
  };

  const login = async (email, password) => save(await authApi.login({ email, password }));
  const register = async (form) => save(await authApi.register(form));
  const logout = () => {
    localStorage.removeItem('cinebook_token');
    localStorage.removeItem('cinebook_user');
    setUser(null);
  };
  const updateUser = (u) => {
    localStorage.setItem('cinebook_user', JSON.stringify(u));
    setUser(u);
  };

  return (
    <AuthContext.Provider value={{ user, isAdmin: user?.role === 'ROLE_ADMIN', login, register, logout, updateUser }}>
      {children}
    </AuthContext.Provider>
  );
}
