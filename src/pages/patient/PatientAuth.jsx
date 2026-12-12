import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { patientApi } from '../../api/services';
import { errMsg } from '../../api/axios';
import { useAuth } from '../../context/AuthContext';
import { Alert } from '../../components/ui';

export default function PatientAuth() {
  const [step, setStep] = useState('phone'); // phone | otp | profile
  const [phone, setPhone] = useState('');
  const [otp, setOtp] = useState('');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const redirectTo = location.state?.from || '/my-queue';

  const stepNo = step === 'phone' ? 1 : step === 'otp' ? 2 : 3;

  const run = async (fn) => {
    setLoading(true);
    setError('');
    try { await fn(); } catch (e) { setError(errMsg(e)); } finally { setLoading(false); }
  };

  const sendOtp = (e) => {
    e.preventDefault();
    run(async () => { await patientApi.requestOtp(phone); setStep('otp'); });
  };

  const verifyOtp = (e) => {
    e.preventDefault();
    run(async () => {
      const { data } = await patientApi.verifyOtp(phone, otp);
      if (data.isNewPatient) setStep('profile');
      else { login(data.token); navigate(redirectTo, { replace: true }); }
    });
  };

  const createProfile = (e) => {
    e.preventDefault();
    run(async () => {
      const { data } = await patientApi.createProfile(phone, { name, email: email.trim() || null });
      login(data.token);
      navigate(redirectTo, { replace: true });
    });
  };

  return (
    <div className="auth-wrap">
      <div className="auth-side">
        <span style={{ fontSize: '2.4rem' }}>🩺</span>
        <h2>Welcome to <span className="grad-text">QueueLess</span></h2>
        <ul>
          <li>No password, just your mobile number</li>
          <li>Book a token in seconds</li>
          <li>Track your turn live</li>
        </ul>
      </div>

      <div className="auth-main">
        <div className="stepper">
          {[1, 2, 3].map((n) => <span key={n} className={n <= stepNo ? 'on' : ''} />)}
        </div>
        <h2>{step === 'phone' ? 'Enter your mobile' : step === 'otp' ? 'Verify OTP' : 'Complete your profile'}</h2>
        <Alert>{error}</Alert>

        {step === 'phone' && (
          <form className="form" onSubmit={sendOtp}>
            <label>Mobile number
              <input value={phone} onChange={(e) => setPhone(e.target.value)} maxLength={10} placeholder="10-digit number" required />
            </label>
            <button className="btn block" disabled={loading}>{loading ? 'Sending...' : 'Send OTP'}</button>
          </form>
        )}

        {step === 'otp' && (
          <form className="form" onSubmit={verifyOtp}>
            <Alert type="info">OTP requested for {phone}. Dev tip: read it from the <code>patient_otps</code> table.</Alert>
            <label>6-digit OTP
              <input className="otp-input" value={otp} onChange={(e) => setOtp(e.target.value)} maxLength={6} required />
            </label>
            <button className="btn block" disabled={loading}>{loading ? 'Verifying...' : 'Verify OTP'}</button>
            <button type="button" className="btn ghost block" onClick={() => setStep('phone')}>Change number</button>
          </form>
        )}

        {step === 'profile' && (
          <form className="form" onSubmit={createProfile}>
            <Alert type="success">Number verified. Tell us your name to finish.</Alert>
            <label>Full name
              <input value={name} onChange={(e) => setName(e.target.value)} minLength={2} maxLength={50} required />
            </label>
            <label>Email (optional)
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
            </label>
            <button className="btn block" disabled={loading}>{loading ? 'Saving...' : 'Create Profile'}</button>
          </form>
        )}
      </div>
    </div>
  );
}