import { useCallback, useEffect, useState } from 'react';
import { clinicApi, ownerApi } from '../../api/services';
import { errMsg } from '../../api/axios';
import { useAuth } from '../../context/AuthContext';
import { Alert, Loader, PageHead, StatusBadge, fmt } from '../../components/ui';

export default function Dashboard() {
  const { ownerId } = useAuth();
  const [clinic, setClinic] = useState(null);
  const [waiting, setWaiting] = useState([]);
  const [current, setCurrent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    clinicApi.search()
      .then(({ data }) => {
        const mine = data.find((c) => c.owner?.id === ownerId);
        if (!mine) setError('No clinic found for your account.');
        setClinic(mine || null);
      })
      .catch((e) => setError(errMsg(e)))
      .finally(() => setLoading(false));
  }, [ownerId]);

  const refresh = useCallback(async () => {
    if (!clinic) return;
    try {
      const [w, c] = await Promise.all([
        ownerApi.queue(clinic.id),
        ownerApi.current(clinic.id)
          .then((r) => r.data)
          .catch((e) => { if (e.response?.status === 404) return null; throw e; }),
      ]);
      setWaiting(w.data);
      setCurrent(c);
      setError('');
    } catch (e) {
      setError(errMsg(e));
    }
  }, [clinic]);

  useEffect(() => {
    refresh();
    const id = setInterval(refresh, 5000);
    return () => clearInterval(id);
  }, [refresh]);

  const act = async (fn) => {
    setBusy(true);
    setError('');
    try { await fn(clinic.id); await refresh(); }
    catch (e) { setError(errMsg(e)); }
    finally { setBusy(false); }
  };

  if (loading) return <Loader text="Loading dashboard..." />;
  if (!clinic) return <Alert>{error || 'No clinic found.'}</Alert>;

  return (
    <>
      <PageHead title={clinic.clinicName} subtitle={`📍 ${clinic.address} · refreshes every 5 seconds`}>
        <span className="live-dot">Live</span>
      </PageHead>
      <Alert>{error}</Alert>

      <div className="serving-panel">
        <div>
          <div className="label">Now serving</div>
          {current ? (
            <>
              <div className="serving-no grad-text">#{current.tokenNumber}</div>
              <div><b>{current.patientName}</b> · {current.patientPhone} <StatusBadge status={current.status} /></div>
            </>
          ) : (
            <>
              <div className="serving-no" style={{ color: 'var(--muted)' }}>—</div>
              <div className="muted">No patient is being served</div>
            </>
          )}
        </div>
        <div className="serving-actions">
          <button className="btn lg" disabled={busy || !!current || waiting.length === 0} onClick={() => act(ownerApi.next)}>
            📣 Call next patient
          </button>
          <button className="btn danger lg" disabled={busy || !current} onClick={() => act(ownerApi.complete)}>
            ✅ Complete consultation
          </button>
        </div>
      </div>

      <div className="stats">
        <div className="card stat"><b>{waiting.length}</b><span className="muted">waiting</span></div>
        <div className="card stat"><b>{waiting[0] ? `#${waiting[0].tokenNumber}` : '—'}</b><span className="muted">next in line</span></div>
      </div>

      <div className="card table-wrap">
        <h3>Waiting queue</h3>
        {waiting.length === 0 ? <p className="muted">🎉 Queue is empty.</p> : (
          <table>
            <thead><tr><th>Token</th><th>Patient</th><th>Phone</th><th>Booked at</th></tr></thead>
            <tbody>
              {waiting.map((t) => (
                <tr key={t.tokenId}>
                  <td><b>#{t.tokenNumber}</b></td><td>{t.patientName}</td><td>{t.patientPhone}</td><td>{fmt(t.bookedAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}