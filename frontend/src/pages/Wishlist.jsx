import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { wishlistApi } from '../api/api';
import { useApp } from '../context/AppContext';
import MovieCard from '../components/MovieCard';
import Spinner from '../components/Spinner';

export default function Wishlist() {
  const { wishIds } = useApp();
  const [movies, setMovies] = useState(null);

  // reload when a heart is toggled so removed movies disappear
  useEffect(() => { wishlistApi.list().then(setMovies).catch(() => setMovies([])); }, [wishIds]);

  if (!movies) return <Spinner />;
  return (
    <div className="container fade-in">
      <h3 className="mb-3">My wishlist</h3>
      {movies.length === 0 ? (
        <div className="cb-card muted">Your wishlist is empty. Tap the ♡ on any movie. <Link to="/movies" className="gold">Browse movies</Link></div>
      ) : (
        <div className="row g-4">
          {movies.map((m) => <div className="col-6 col-md-4 col-lg-3 col-xl-2" key={m.id}><MovieCard movie={m} /></div>)}
        </div>
      )}
    </div>
  );
}
