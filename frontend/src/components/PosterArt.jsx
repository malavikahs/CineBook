// Cinematic poster: uses posterUrl when available, otherwise a generated gradient poster from the title.
const PALETTES = [
  ['#3b0764', '#1e3a8a'], ['#4c1d95', '#0e7490'], ['#7c2d12', '#312e81'],
  ['#14532d', '#1e1b4b'], ['#831843', '#1e3a8a'], ['#78350f', '#4c1d95'],
];

export function hashOf(str = '') {
  let h = 0;
  for (let i = 0; i < str.length; i++) h = (h * 31 + str.charCodeAt(i)) >>> 0;
  return h;
}

export const paletteFor = (title) => PALETTES[hashOf(title) % PALETTES.length];

export default function PosterArt({ movie, children }) {
  const [a, b] = paletteFor(movie.title);
  return (
    <div className="poster" style={{ background: `linear-gradient(160deg, ${a}, ${b})` }}>
      {movie.posterUrl ? (
        <img src={movie.posterUrl} alt={movie.title} loading="lazy" onError={(e) => (e.currentTarget.style.display = 'none')} />
      ) : null}
      {!movie.posterUrl && <div className="art-title">{movie.title}</div>}
      {children}
    </div>
  );
}
