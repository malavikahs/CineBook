import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { movieApi } from '../api/api';
import { useAuth } from '../context/AuthContext';
import MovieRow from '../components/MovieRow';
import Spinner from '../components/Spinner';
import { paletteFor } from '../components/PosterArt';

export default function Home() {
  const { user } = useAuth();
  const [now, setNow] = useState(null);
  const [upcoming, setUpcoming] = useState([]);
  const [trending, setTrending] = useState([]);
  const [recommended, setRecommended] = useState([]);
  const [slide, setSlide] = useState(0);

  useEffect(() => {
    movieApi.list('NOW_SHOWING').then(setNow).catch(() => setNow([]));
    movieApi.list('UPCOMING').then(setUpcoming).catch(() => {});
    movieApi.trending().then(setTrending).catch(() => {});
  }, []);

  useEffect(() => {
    if (user) movieApi.recommended().then(setRecommended).catch(() => {});
    else setRecommended([]);
  }, [user]);

  const banners = (now || []).slice(0, 4);
  useEffect(() => {
    if (banners.length < 2) return;
    const t = setInterval(() => setSlide((s) => (s + 1) % banners.length), 5000);
    return () => clearInterval(t);
  }, [banners.length]);

  if (now === null) return <Spinner />;
  const b = banners[slide];

  return (
    <div className="container">
      {b && (
        <div
          className="hero fade-in"
          key={b.id}
          style={{
            backgroundImage: b.bannerUrl
              ? `url(${b.bannerUrl})`
              : `linear-gradient(120deg, ${paletteFor(b.title)[0]}, ${paletteFor(b.title)[1]})`,
          }}
        >
          <div style={{ maxWidth: 560 }}>
            <span className="chip">★ {b.rating.toFixed(1)} • {b.language}</span>
            <h1>{b.title}</h1>
            <div className="mb-2">{b.genre.split(',').map((g) => <span className="chip" key={g}>{g}</span>)}</div>
            <p className="muted">{b.description}</p>
            <Link to={`/movies/${b.id}`} className="btn-gold">Book Tickets</Link>
            <div className="hero-dots">
              {banners.map((_, i) => <span key={i} className={i === slide ? 'on' : ''} onClick={() => setSlide(i)} />)}
            </div>
          </div>
        </div>
      )}

      {user && recommended.length > 0 && <MovieRow title="✨ Recommended for you" movies={recommended} />}
      <MovieRow title="🔥 Trending this week" movies={trending} />
      <MovieRow title="Now showing" movies={now} />
      <MovieRow title="Coming soon" movies={upcoming} />

      {!user && (
        <div className="cb-card text-center mt-5">
          <h4>Get movie picks made for you</h4>
          <p className="muted">Login and CineBook recommends movies based on your bookings, wishlist and reviews.</p>
          <Link to="/register" className="btn-cb">Create free account</Link>
        </div>
      )}
    </div>
  );
}
