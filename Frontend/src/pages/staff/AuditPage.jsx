import { useEffect, useState } from 'react';
import { PageHeader, Card, Spinner, EmptyState, Field, Input, Button } from '../../components/common/ui';
import { auditApi } from '../../api/endpoints';
import { dateTime, titleCase } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

export default function AuditPage() {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [entityId, setEntityId] = useState('');
  const [loading, setLoading] = useState(true);

  const load = (params = {}) => {
    setLoading(true);
    auditApi.list({ page: 0, size: 50, ...params })
      .then((r) => setRows(r.content || []))
      .catch((e) => toast.error(apiError(e)))
      .finally(() => setLoading(false));
  };
  useEffect(() => { load(); }, []);

  return (
    <>
      <PageHeader title="Audit log" subtitle="Append-only record of significant actions." />
      <Card pad={false}>
        <div className="card-pad row" style={{ maxWidth: 480 }}>
          <div style={{ flex: 1 }}>
            <Field label="Filter by entity id">
              <Input value={entityId} onChange={(e) => setEntityId(e.target.value)} placeholder="Application / loan id" />
            </Field>
          </div>
          <Button variant="ghost" onClick={() => load(entityId ? { entityId } : {})}>Search</Button>
        </div>
        {loading ? <div className="card-pad"><Spinner /></div>
          : rows.length === 0 ? <div className="card-pad"><EmptyState icon="🛡" title="No audit events" /></div> : (
            <div className="table-wrap">
              <table className="tbl">
                <thead><tr><th>Time</th><th>Action</th><th>Entity</th><th>Actor</th><th>Outcome</th><th>Correlation</th></tr></thead>
                <tbody>
                  {rows.map((e) => (
                    <tr key={e.id}>
                      <td className="small muted">{dateTime(e.eventTime)}</td>
                      <td style={{ fontWeight: 600 }}>{titleCase(e.action)}</td>
                      <td className="small">{titleCase(e.entityType)} {e.entityId ? e.entityId.slice(0, 8) : ''}</td>
                      <td className="small muted">{e.actorId ? e.actorId.slice(0, 8) : 'system'}</td>
                      <td className="small">{e.outcome}</td>
                      <td className="small muted">{e.correlationId ? e.correlationId.slice(0, 8) : '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
      </Card>
    </>
  );
}
