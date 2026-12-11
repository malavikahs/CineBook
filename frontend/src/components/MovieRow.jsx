import MovieCard from './MovieCard';

export default function MovieRow({ title, movies }) {
  if (!movies || movies.length === 0) return null;
  return (
    <>
      <h4 className="section-title">{title}</h4>
      <div className="row-scroll">
        {movies.map((m) => <MovieCard key={m.id} movie={m} />)}
      </div>
    </>
  );
}
