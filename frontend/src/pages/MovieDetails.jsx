import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { movieApi, showApi } from '../api/api';
import { useApp } from '../context/AppContext';
import { useAuth } from '../context/AuthContext';
import { errMsg } from '../api/client';
import PosterArt, { paletteFor } from '../components/PosterArt';
import MovieRow from '../components/MovieRow';
import Spinner from '../components/Spinner';

const iso = (d) => d.toISOString().slice(0, 10);
const localIso = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

export default function MovieDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const { city, wishIds, toggleWish, toast } = useApp();
  const [movie, setMovie] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [similar, setSimilar] = useState([]);
  const [shows, setShows] = useState(null);
  const [date, setDate] = useState(localIso(new Date()));
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');

  const days = useMemo(() => Array.from({ length: 7 }, (_, i) => { const d = new Date(); d.setDate(d.getDate() + i); return d; }), []);

  useEffect(() => {
    setMovie(null);
    movieApi.get(id).then(setMovie).catch(() => setMovie(false));
    movieApi.reviews(id).then(setReviews).catch(() => {});
    movieApi.similar(id).then(setSimilar).catch(() => {});
  }, [id]);

  useEffect(() => {
    setShows(null);
    showApi.search({ movieId: id, city, date }).then(setShows).catch(() => setShows([]));
  }, [id, city, date]);

  // group shows by theatre
  const byTheatre = useMemo(() => {
    const map = {};
    (shows || []).forEach((s) => { (map[s.theatreName] ||= []).push(s); });
    return Object.entries(map);
  }, [shows]);

  const submitReview = async (e) => {
    e.preventDefault();
    try {
      await movieApi.addReview(id, { rating, comment });
      toast('Thanks for your review!');
      setComment('');
      movieApi.reviews(id).then(setReviews);
      movieApi.get(id).then(setMovie);
    } catch (err) { toast(errMsg(err), 'danger'); }
  };

  if (movie === null) return <Spinner />;
  if (movie === false) return <div className="container"><div className="cb-card">Movie not found.</div></div>;
  const [c1, c2] = paletteFor(movie.title);
  const liked = wishIds.includes(movie.id);

  return (
    <div className="container fade-in">
      <div className="hero" style={{ backgroundImage: movie.bannerUrl ? `url(${movie.bannerUrl})` : `linear-gradient(120deg, ${c1}, ${c2})`, minHeight: 320 }}>
        <div className="row w-100 align-items-center g-4">
          <div className="col-6 col-md-3 col-lg-2"><div style={{ borderRadius: 14, overflow: 'hidden' }}><PosterArt movie={movie} /></div></div>
          <div className="col-12 col-md-9 col-lg-10">
            <h1>{movie.title}</h1>
            <div className="mb-2">
              <span className="chip">★ {movie.rating.toFixed(1)}/10</span>
              <span className="chip">{movie.language}</span>
              <span className="chip">{Math.floor(movie.durationMins / 60)}h {movie.durationMins % 60}m</span>
              {movie.genre.split(',').map((g) => <span className="chip" key={g}>{g}</span>)}
            </div>
            <p className="muted" style={{ maxWidth: 700 }}>{movie.description}</p>
            <div className="small muted mb-3">
              {movie.director && <>Director: <b className="text-light">{movie.director}</b><br /></>}
              {movie.castMembers && <>Cast: <b className="text-light">{movie.castMembers}</b><br /></>}
              {movie.releaseDate && <>Release: <b className="text-light">{movie.releaseDate}</b></>}
            </div>
            <button className="btn-ghost me-2" onClick={() => toggleWish(movie.id).catch((e) => toast(errMsg(e), 'danger'))}>
              {liked ? '♥ In wishlist' : '♡ Add to wishlist'}
            </button>
            {movie.trailerUrl && <a className="btn-ghost" href={movie.trailerUrl} target="_blank" rel="noreferrer">▶ Trailer</a>}
          </div>
        </div>
      </div>

      <h4 className="section-title">Book tickets in {city}</h4>
      {movie.status === 'UPCOMING' ? (
        <div className="cb-card muted">This movie is releasing soon. Booking opens once shows are scheduled.</div>
      ) : (
        <div className="cb-card">
          <div className="date-strip mb-3">
            {days.map((d) => {
              const v = localIso(d);
              return (
                <div key={v} className={`date-pill ${v === date ? 'on' : ''}`} onClick={() => setDate(v)}>
                  <small>{d.toLocaleDateString('en-IN', { weekday: 'short' })}</small>
                  <b>{d.getDate()}</b>
                  <small>{d.toLocaleDateString('en-IN', { month: 'short' })}</small>
                </div>
              );
            })}
          </div>
          {shows === null ? <Spinner /> : byTheatre.length === 0 ? (
            <div className="muted">No shows in {city} on this date. Try another date or city.</div>
          ) : byTheatre.map(([theatre, list]) => (
            <div key={theatre} className="mb-3 pb-3" style={{ borderBottom: '1px solid var(--border)' }}>
              <div className="fw-semibold mb-1">{theatre} <span className="muted small">• {list[0].screenName}…</span></div>
              {list.map((s) => (
                <button key={s.id} className={`time-btn ${s.availableSeats < 15 ? 'low' : ''}`}
                  onClick={() => (user ? navigate(`/shows/${s.id}/seats`) : navigate('/login', { state: { from: `/shows/${s.id}/seats` } }))}>
                  {new Date(s.showTime).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' })}
                  <small>{s.screenName} • ₹{s.price} • {s.availableSeats} left</small>
                </button>
              ))}
            </div>
          ))}
          {!user && <div className="small muted">You will be asked to login when you pick a show.</div>}
        </div>
      )}

      <h4 className="section-title">Ratings &amp; reviews</h4>
      <div className="row g-4">
        <div className="col-lg-7">
          {reviews.length === 0 && <div className="cb-card muted">No reviews yet. Be the first!</div>}
          {reviews.map((r) => (
            <div className="cb-card mb-3" key={r.id}>
              <div className="d-flex justify-content-between">
                <b>{r.userName}</b>
                <span className="gold">{'★'.repeat(r.rating)}<span style={{ color: '#3b4170' }}>{'★'.repeat(5 - r.rating)}</span></span>
              </div>
              <div className="muted small">{new Date(r.createdAt).toLocaleDateString('en-IN')}</div>
              <p className="mb-0 mt-2">{r.comment}</p>
            </div>
          ))}
        </div>
        <div className="col-lg-5">
          <form className="cb-card" onSubmit={submitReview}>
            <h6>Write a review</h6>
            {user ? (
              <>
                <div className="mb-2">{[1, 2, 3, 4, 5].map((n) => <span key={n} className={`star ${n <= rating ? 'on' : ''}`} onClick={() => setRating(n)}>★</span>)}</div>
                <textarea className="form-control mb-3" rows="3" placeholder="What did you think?" value={comment} onChange={(e) => setComment(e.target.value)} maxLength={1000} />
                <button className="btn-cb">Submit review</button>
              </>
            ) : <div className="muted">Please <Link to="/login" className="gold">login</Link> to write a review.</div>}
          </form>
        </div>
      </div>

      <MovieRow title="More like this" movies={similar} />
    </div>
  );
}
