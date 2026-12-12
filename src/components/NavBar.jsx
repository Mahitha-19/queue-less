import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// function Logo() {
//   return (
//     <span className="brand-logo">
//       <svg viewBox="0 0 32 32" width="24" height="24" fill="none" aria-hidden="true">
//         {/* medical cross */}
//         <path d="M16 5v11M10.5 10.5h11" stroke="#fff" strokeWidth="3.2" strokeLinecap="round" />
//         {/* queue dots: the last one is fading, like people waiting */}
//         <circle cx="8" cy="24" r="2.4" fill="#fff" />
//         <circle cx="16" cy="24" r="2.4" fill="#fff" fillOpacity="0.7" />
//         <circle cx="24" cy="24" r="2.4" fill="#fff" fillOpacity="0.4" />
//       </svg>
//     </span>
//   );
// }

// export default function Navbar() {
//   const { role, isAuthenticated, logout } = useAuth();
//   const navigate = useNavigate();

//   const handleLogout = () => {
//     logout();
//     navigate('/');
//   };

//   const cls = ({ isActive }) => (isActive ? 'active' : '');

//   return (
//     <header className="nav">
//       <Link to="/" className="brand">
//         <Logo />
//         <span>Queue<b>Less</b></span>
//       </Link>
//       <nav>
//         <NavLink to="/clinics" className={cls}>Find Clinics</NavLink>
//         {role === 'PATIENT' && (
//           <>
//             <NavLink to="/my-queue" className={cls}>My Queue</NavLink>
//             <NavLink to="/history" className={cls}>History</NavLink>
//           </>
//         )}
//         {role === 'CLINIC_OWNER' && <NavLink to="/owner/dashboard" className={cls}>Dashboard</NavLink>}
//         {isAuthenticated ? (
//           <>
//             <span className="role-chip">{role === 'PATIENT' ? 'Patient' : 'Clinic Owner'}</span>
//             <button className="btn ghost" style={{ marginLeft: 8 }} onClick={handleLogout}>Logout</button>
//           </>
//         ) : (
//           <>
//             <NavLink to="/owner/login" className={cls}>Clinic Owner</NavLink>
//             <Link to="/patient/login" className="btn" style={{ marginLeft: 6 }}>Patient Login</Link>
//           </>
//         )}
//       </nav>
//     </header>
//   );
// }
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

function Logo() {
  return (
    <span className="brand-logo">
      <svg viewBox="0 0 32 32" width="26" height="26" fill="none" aria-hidden="true">
        {/* ticket body with side notches */}
        <path
          d="M6 6H26a2 2 0 0 1 2 2v5a3 3 0 0 0 0 6v5a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-5a3 3 0 0 0 0-6V8a2 2 0 0 1 2-2z"
          fill="#fff"
        />
        {/* letter Q (uses your theme colour) */}
        <circle cx="16" cy="11" r="3.6" style={{ stroke: 'var(--c2)' }} strokeWidth="2" />
        <path d="M18.4 13.4L20.2 15" style={{ stroke: 'var(--c2)' }} strokeWidth="2" strokeLinecap="round" />
        {/* tear line */}
        <path d="M7.5 16H24.5" stroke="#cbd5e1" strokeWidth="1.2" strokeDasharray="2 2" strokeLinecap="round" />
        {/* queue dots */}
        <circle cx="10.5" cy="21" r="1.6" style={{ fill: 'var(--c2)' }} />
        <circle cx="16" cy="21" r="1.6" style={{ fill: 'var(--c2)' }} fillOpacity="0.65" />
        <circle cx="21.5" cy="21" r="1.6" style={{ fill: 'var(--c2)' }} fillOpacity="0.35" />
      </svg>
    </span>
  );
}

export default function Navbar() {
  const { role, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const cls = ({ isActive }) => (isActive ? 'active' : '');

  return (
    <header className="nav">
      <Link to="/" className="brand">
        <Logo />
        <span>Queue<b>Less</b></span>
      </Link>
      <nav>
        <NavLink to="/clinics" className={cls}>Find Clinics</NavLink>
        {role === 'PATIENT' && (
          <>
            <NavLink to="/my-queue" className={cls}>My Queue</NavLink>
            <NavLink to="/history" className={cls}>History</NavLink>
          </>
        )}
        {role === 'CLINIC_OWNER' && <NavLink to="/owner/dashboard" className={cls}>Dashboard</NavLink>}
        {isAuthenticated ? (
          <>
            <span className="role-chip">{role === 'PATIENT' ? 'Patient' : 'Clinic Owner'}</span>
            <button className="btn ghost" style={{ marginLeft: 8 }} onClick={handleLogout}>Logout</button>
          </>
        ) : (
          <>
            <NavLink to="/owner/login" className={cls}>Clinic Owner</NavLink>
            <Link to="/patient/login" className="btn" style={{ marginLeft: 6 }}>Patient Login</Link>
          </>
        )}
      </nav>
    </header>
  );
}