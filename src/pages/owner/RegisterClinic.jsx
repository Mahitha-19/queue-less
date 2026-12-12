import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ownerApi } from '../../api/services';
import { errMsg } from '../../api/axios';
import { Alert } from '../../components/ui';

const empty = {
  ownerName: '', email: '', phoneNumber: '', password: '',
  clinicName: '', address: '', openingTime: '09:00', closingTime: '18:00',
};

export default function RegisterClinic() {
  const [form, setForm] = useState(empty);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await ownerApi.register(form); // backend returns a plain string
      navigate('/owner/login');
    } catch (err) {
      setError(errMsg(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card" style={{ maxWidth: 560, margin: '0 auto' }}>
      <h2 style={{ marginTop: 0 }}>Register your clinic</h2>
      <Alert>{error}</Alert>
      <form className="form" style={{ maxWidth: 'none' }} onSubmit={submit}>
        <label>Owner name<input value={form.ownerName} onChange={set('ownerName')} required /></label>
        <label>Email<input type="email" value={form.email} onChange={set('email')} required /></label>
        <label>Phone<input value={form.phoneNumber} onChange={set('phoneNumber')} maxLength={10} required /></label>
        <label>Password (8–72 chars)<input type="password" value={form.password} onChange={set('password')} minLength={8} maxLength={72} required /></label>
        <label>Clinic name<input value={form.clinicName} onChange={set('clinicName')} required /></label>
        <label>Address<input value={form.address} onChange={set('address')} minLength={5} required /></label>
        <div className="row">
          <label style={{ flex: 1 }}>Opens<input type="time" value={form.openingTime} onChange={set('openingTime')} required /></label>
          <label style={{ flex: 1 }}>Closes<input type="time" value={form.closingTime} onChange={set('closingTime')} required /></label>
        </div>
        <button className="btn" disabled={loading}>{loading ? 'Registering...' : 'Register'}</button>
      </form>
      <p className="muted">Already registered? <Link to="/owner/login">Login</Link></p>
    </div>
  );
}