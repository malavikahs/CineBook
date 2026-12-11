import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { movieApi } from '../api/api';
import MovieCard from '../components/MovieCard';
import Spinner from '../components/Spinner';

const LANGS = ['English', 'Hindi', 'Tamil', 'Telugu', 'Kannada'];
const GENRES = ['Action', 'Comedy', 'Drama', 'Romance', 'Thriller', 'Horror', 'Sci-Fi', 'Animation', 'Family', 'Crime', 'Mystery', 'Adventure'];

export default function Movies() {
  const [params, setParams] = useSearchParams();
  const q = params.get('q') || '';
  const [text, setText] = useState(q);
  const [language, setLanguage] = useState('');
  const [genre, setGenre] = useState('');
  const [movies, setMovies] = useState(null);
  const [smart, setSmart] = useState(false);

  useEffect(() => setText(q), [q]);

  useEffect(() => {
    setMovies(null);
    const run = async () => {
      if (smart && q) return movieApi.smart(q);                    // AI-style smart search
      return movieApi.search({ q, language, genre });              // normal filters
    };
    run().then(setMovies).catch(() => setMovies([]));
  }, [q, language, genre, smart]);

  const submit = (e) => {
    e.preventDefault();
    setParams(text.trim() ? { q: text.trim() } : {});
  };

  return (
    <div className="container">
      <h3 className="mb-3">Browse movies</h3>
      <form className="filter-bar" onSubmit={submit}>
        <input className="form-control" style={{ flex: '2 1 260px' }} placeholder="Search by name, cast or director" value={text} onChange={(e) => setText(e.target.value)} />
        <select className="form-select" value={language} onChange={(e) => setLanguage(e.target.value)} disabled={smart}>
          <option value="">All languages</option>
          {LANGS.map((l) => <option key={l}>{l}</option>)}
        </select>
        <select className="form-select" value={genre} onChange={(e) => setGenre(e.target.value)} disabled={smart}>
          <option value="">All genres</option>
          {GENRES.map((g) => <option key={g}>{g}</option>)}
        </select>
        <button className="btn-cb" style={{ flex: '0 0 auto' }}>Search</button>
      </form>
      <div className="form-check form-switch mb-4">
        <input className="form-check-input" type="checkbox" id="smart" checked={smart} onChange={(e) => setSmart(e.target.checked)} />
        <label className="form-check-label muted" htmlFor="smart">
          ✨ Smart search – try “funny hindi movie” or “scary telugu”
        </label>
      </div>

      {movies === null ? <Spinner /> : movies.length === 0 ? (
        <div className="cb-card text-center muted">No movies found. Try different words or filters.</div>
      ) : (
        <div className="row g-4">
          {movies.map((m) => <div className="col-6 col-md-4 col-lg-3 col-xl-2" key={m.id}><MovieCard movie={m} /></div>)}
        </div>
      )}
    </div>
  );
}
