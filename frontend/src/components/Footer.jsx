export default function Footer() {
  return (
    <footer className="footer">
      <div className="container d-flex flex-wrap justify-content-between gap-3">
        <div>
          <div className="logo">Cine<span>Book</span></div>
          <div>AI powered movie ticket booking platform.</div>
        </div>
        <div>© {new Date().getFullYear()} CineBook. Built with React, Spring Boot &amp; MySQL.</div>
      </div>
    </footer>
  );
}
