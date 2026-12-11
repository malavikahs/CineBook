export default function Modal({ title, onClose, children }) {
  return (
    <div className="cb-modal-bg" onClick={onClose}>
      <div className="cb-modal fade-in" onClick={(e) => e.stopPropagation()}>
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h5 className="mb-0">{title}</h5>
          <button className="btn-ghost btn-sm-cb" onClick={onClose}>✕</button>
        </div>
        {children}
      </div>
    </div>
  );
}
