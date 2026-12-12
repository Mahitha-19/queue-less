import { useEffect, useState } from 'react';
import { tokenApi } from '../../api/services';
import { errMsg } from '../../api/axios';
import { Alert, EmptyState, Loader, PageHead, StatusBadge, fmt } from '../../components/ui';

export default function History() {
  const [tokens, setTokens] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    tokenApi.my()
      .then(({ data }) => setTokens(data))
      .catch((e) => setError(errMsg(e)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Loader text="Loading history..." />;

  return (
    <>
      <PageHead title="Booking history" subtitle="All the tokens you have booked" />
      <Alert>{error}</Alert>
      {tokens.length === 0 ? (
        <EmptyState emoji="🗂️" title="No bookings yet">
          <p>Your past tokens will appear here.</p>
        </EmptyState>
      ) : (
        <div className="card table-wrap">
          <table>
            <thead><tr><th>Token</th><th>Clinic</th><th>Status</th><th>Booked at</th></tr></thead>
            <tbody>
              {tokens.map((t) => (
                <tr key={t.tokenId}>
                  <td><b>#{t.tokenNumber}</b></td>
                  <td>{t.clinicName}</td>
                  <td><StatusBadge status={t.status} /></td>
                  <td>{fmt(t.bookedAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}