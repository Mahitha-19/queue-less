import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { clinicApi, tokenApi } from '../api/services';
import { errMsg } from '../api/axios';
import { useAuth } from '../context/AuthContext';
import { Alert, EmptyState, Loader, PageHead } from '../components/ui';

function isOpenNow(open, close) {
  if (!open || !close) return false;
  const now = new Date();
  const mins = now.getHours() * 60 + now.getMinutes();
  const toMin = (t) => Number(t.slice(0, 2)) * 60 + Number(t.slice(3, 5));
  return mins >= toMin(open) && mins < toMin(close);
}

export default function Clinics() {
  const [search, setSearch] = useState('');
  const [clinics, setClinics] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [bookingId, setBookingId] = useState(null);
  const { role } = useAuth();
  const navigate = useNavigate();

  const load = useCallback(async (q) => {
    setLoading(true);
    setError('');
    try {
      const { data } = await clinicApi.search(q);
      setClinics(data);
    } catch (e) {
      setError(errMsg(e));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(''); }, [load]);

  const handleSearch = (e) => {
    e.preventDefault();
    load(search);
  };

  const handleBook = async (clinic) => {
    setError('');
    if (!role) return navigate('/patient/login', { state: { from: '/clinics' } });
    if (role !== 'PATIENT') return setError('Clinic owners cannot book tokens. Please log in as a patient.');

    setBookingId(clinic.id);
    try {
      await tokenApi.book(clinic.id);
      navigate('/my-queue');
    } catch (e) {
      setError(errMsg(e));
    } finally {
      setBookingId(null);
    }
  };

  return (
    <>
      <PageHead title="Find a clinic" subtitle="Pick a clinic and take your token in one tap." />
      <form className="search" onSubmit={handleSearch}>
        <input placeholder="🔎  Search by clinic name..." value={search} onChange={(e) => setSearch(e.target.value)} />
        <button className="btn">Search</button>
      </form>
      <Alert>{error}</Alert>

      {loading ? <Loader text="Loading clinics..." /> : clinics.length === 0 ? (
        <EmptyState emoji="🏥" title="No clinics found">
          <p>Try a different name, or check back soon.</p>
        </EmptyState>
      ) : (
        <div className="grid">
          {clinics.map((c) => {
            const open = isOpenNow(c.openingTime, c.closingTime);
            return (
              <div className="card" key={c.id}>
                <div className="clinic-top">
                  <div className="avatar">{c.clinicName?.charAt(0).toUpperCase()}</div>
                  <div>
                    <h3>{c.clinicName}</h3>
                    <span className={`badge ${open ? 'open' : 'closed'}`}>{open ? 'Open now' : 'Closed'}</span>
                  </div>
                </div>
                <div className="meta">
                  <span>📍 {c.address}</span>
                  <span>🕒 {c.openingTime?.slice(0, 5)} – {c.closingTime?.slice(0, 5)}</span>
                </div>
                <button className="btn block" disabled={bookingId === c.id} onClick={() => handleBook(c)}>
                  {bookingId === c.id ? 'Booking...' : 'Book Token 🎟️'}
                </button>
              </div>
            );
          })}
        </div>
      )}
    </>
  );
}