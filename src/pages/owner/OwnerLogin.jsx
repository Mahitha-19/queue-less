import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ownerApi } from '../../api/services';
import { errMsg } from '../../api/axios';
import { useAuth } from '../../context/AuthContext';
import { Alert } from '../../components/ui';

export default function OwnerLogin() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await ownerApi.login(email.trim().toLowerCase(), password);
      login(data.token);
      navigate('/owner/dashboard', { replace: true });
    } catch (err) {
      setError(err.response?.status === 500 ? 'Invalid email or password' : errMsg(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-wrap">
      <div className="auth-side">
        <span style={{ fontSize: '2.4rem' }}>🧑‍⚕️</span>
        <h2>Clinic <span className="grad-text">control room</span></h2>
        <ul>
          <li>Call the next patient in one click</li>
          <li>See who is waiting, live</li>
          <li>Complete consultations easily</li>
        </ul>
      </div>
      <div className="auth-main">
        <h2>Owner login</h2>
        <Alert>{error}</Alert>
        <form className="form" onSubmit={submit}>
          <label>Email<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required /></label>
          <label>Password<input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required /></label>
          <button className="btn block" disabled={loading}>{loading ? 'Logging in...' : 'Login'}</button>
        </form>
        <p className="muted">New clinic? <Link to="/owner/register">Register here</Link></p>
      </div>
    </div>
  );
}