import { useCallback, useEffect, useState } from 'react';
import { patientApi, tokenApi } from '../../api/services';
import { errMsg } from '../../api/axios';
import { Link } from 'react-router-dom';
import { Alert, EmptyState, Loader, PageHead, StatusBadge, fmt } from '../../components/ui';

export default function MyQueue() {
  const [q, setQ] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    try {
      const { data } = await patientApi.myQueue();
      setQ(data);
      setError('');
    } catch (e) {
      if (e.response?.status === 404) setQ(null);
      else setError(errMsg(e));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
    const id = setInterval(load, 10000);
    return () => clearInterval(id);
  }, [load]);

  const cancel = async () => {
    if (!window.confirm('Cancel this token?')) return;
    setBusy(true);
    try { await tokenApi.cancel(q.tokenId); await load(); }
    catch (e) { setError(errMsg(e)); }
    finally { setBusy(false); }
  };

  if (loading) return <Loader text="Loading your queue status..." />;

  return (
    <>
      <PageHead title="My Queue" subtitle="Updates automatically every 10 seconds">
        <span className="live-dot">Live</span>
      </PageHead>
      <Alert>{error}</Alert>

      {!q ? (
        <EmptyState emoji="🎟️" title="You don't have a token yet">
          <p>Pick a clinic and take your token.</p>
          <Link to="/clinics" className="btn">Find a clinic</Link>
        </EmptyState>
      ) : (
        <div className="ticket">
          <div className="ticket-top">
            <div className="clinic">{q.clinicName}</div>
            <div className="muted" style={{ fontSize: '0.85rem' }}>{q.patientName}</div>
            <div className="ticket-no">#{q.tokenNumber}</div>
            <StatusBadge status={q.status} />
          </div>

          <div className="ticket-cut" />

          <div className="ticket-bottom">
            {q.status === 'WAITING' && (
              <div className="ticket-stats">
                <div><b>{q.peopleAhead}</b><small>people ahead</small></div>
                <div><b>{q.estimatedWaitMinutes} min</b><small>estimated wait</small></div>
              </div>
            )}
            {q.status === 'SERVING' && <Alert type="success">🎉 It's your turn! Please go in.</Alert>}
            {q.status === 'COMPLETED' && <Alert type="info">Consultation completed. Take care!</Alert>}
            {q.status === 'CANCELLED' && <Alert type="error">This token was cancelled.</Alert>}
            <p className="muted" style={{ fontSize: '0.82rem' }}>Booked: {fmt(q.bookedAt)}</p>
            {q.status === 'WAITING' && (
              <button className="btn danger block" disabled={busy} onClick={cancel}>
                {busy ? 'Cancelling...' : 'Cancel token'}
              </button>
            )}
          </div>
        </div>
      )}
    </>
  );
}