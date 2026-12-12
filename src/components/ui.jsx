export const Loader = ({ text = 'Loading...' }) => (
  <div className="loader"><span className="spinner" /> {text}</div>
);

export const Alert = ({ type = 'error', children }) =>
  children ? <div className={`alert ${type}`}>{children}</div> : null;

export const StatusBadge = ({ status }) => (
  <span className={`badge ${(status || '').toLowerCase()}`}>{status}</span>
);

export const EmptyState = ({ emoji = '📭', title, children }) => (
  <div className="card empty">
    <div className="emoji">{emoji}</div>
    <h3 style={{ color: 'var(--text)' }}>{title}</h3>
    {children}
  </div>
);

export const PageHead = ({ title, subtitle, children }) => (
  <div className="page-head">
    <div>
      <h2>{title}</h2>
      {subtitle && <p className="muted">{subtitle}</p>}
    </div>
    {children}
  </div>
);

export const fmt = (iso) => (iso ? new Date(iso).toLocaleString() : '-');