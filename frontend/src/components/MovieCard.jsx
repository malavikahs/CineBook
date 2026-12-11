import { Link } from 'react-router-dom';
import PosterArt from './PosterArt';
import { useApp } from '../context/AppContext';

export default function MovieCard({ movie }) {
  const { wishIds, toggleWish } = useApp();
  const liked = wishIds.includes(movie.id);
  return (
    <div className="movie-card fade-in">
      <Link to={`/movies/${movie.id}`}>
        <PosterArt movie={movie}>
          {movie.rating > 0 && <span className="rating-pill">★ {movie.rating.toFixed(1)}</span>}
          {movie.status === 'UPCOMING' && <span className="tag">Coming soon</span>}
        </PosterArt>
      </Link>
      <button
        className={`heart ${liked ? 'on' : ''}`}
        style={{ position: 'absolute', top: 8, right: 10, background: 'rgba(0,0,0,.55)', border: 0, color: liked ? '#ff4d6d' : '#fff', width: 32, height: 32, borderRadius: '50%', zIndex: 3 }}
        title="Wishlist"
        onClick={() => toggleWish(movie.id).catch(() => {})}
      >
        {liked ? '♥' : '♡'}
      </button>
      <div className="info">
        <h6>{movie.title}</h6>
        <small>{movie.genre.split(',').join(' • ')}</small>
        <br />
        <small>{movie.language}</small>
      </div>
    </div>
  );
}
