import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { theatreApi, wishlistApi } from '../api/api';
import { useAuth } from './AuthContext';

/** Shared app state: selected city, wishlist ids and toast messages. */
const AppContext = createContext(null);
export const useApp = () => useContext(AppContext);

export function AppProvider({ children }) {
  const { user } = useAuth();
  const [cities, setCities] = useState([]);
  const [city, setCityState] = useState(localStorage.getItem('cinebook_city') || 'Bengaluru');
  const [wishIds, setWishIds] = useState([]);
  const [toasts, setToasts] = useState([]);

  const toast = useCallback((message, type = 'success') => {
    const id = Date.now() + Math.random();
    setToasts((t) => [...t, { id, message, type }]);
    setTimeout(() => setToasts((t) => t.filter((x) => x.id !== id)), 3500);
  }, []);

  const setCity = (c) => { localStorage.setItem('cinebook_city', c); setCityState(c); };

  useEffect(() => { theatreApi.cities().then(setCities).catch(() => {}); }, []);

  useEffect(() => {
    if (user) wishlistApi.list().then((l) => setWishIds(l.map((m) => m.id))).catch(() => {});
    else setWishIds([]);
  }, [user]);

  const toggleWish = async (movieId) => {
    if (!user) { toast('Please login to use your wishlist', 'danger'); return; }
    if (wishIds.includes(movieId)) {
      await wishlistApi.remove(movieId);
      setWishIds((ids) => ids.filter((i) => i !== movieId));
      toast('Removed from wishlist');
    } else {
      await wishlistApi.add(movieId);
      setWishIds((ids) => [...ids, movieId]);
      toast('Added to wishlist');
    }
  };

  return (
    <AppContext.Provider value={{ cities, city, setCity, wishIds, toggleWish, toast }}>
      {children}
      <div className="toast-stack">
        {toasts.map((t) => (
          <div key={t.id} className={`cb-toast ${t.type}`}>{t.message}</div>
        ))}
      </div>
    </AppContext.Provider>
  );
}
