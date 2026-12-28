import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, StatusBadge, KV, EmptyState, Alert, Field, Select, Input, MoneyInput } from '../../components/common/ui';
import { applicationApi, approvalApi, creditApi, customerApi, documentApi, eligibilityApi, productApi, notificationApi } from '../../api/endpoints';
import { money, dateTime, titleCase, date } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';
import { hasAny } from '../../utils/roles';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';
import DocumentLink from '../../components/common/DocumentLink';

export default function ApplicationWorkspace() {
  const { id } = useParams();
  const { roles } = useAuth();
  const toast = useToast();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');

  // recommendation form
  const [rec, setRec] = useState('RECOMMEND_APPROVE');
  const [recComment, setRecComment] = useState('');
  // decision form
  const [decAmount, setDecAmount] = useState('');
  const [decMonths, setDecMonths] = useState('');
  const [decReason, setDecReason] = useState('');
  const [decComment, setDecComment] = useState('');

  const load = async () => {
    const app = await applicationApi.get(id);
    const [history, docs, eligibility, credit, approvals, profile] = await Promise.all([
      applicationApi.history(id).catch(() => []),
      documentApi.forApplication(id).catch(() => []),
      eligibilityApi.latest(id).catch(() => null),
      creditApi.latest(id).catch(() => null),
      approvalApi.summary(id).catch(() => ({ recommendations: [], decisions: [] })),
      customerApi.byUser(app.customerId).catch(() => null),
    ]);
    setData({ app, history, docs, eligibility, credit, approvals, profile });
    setDecAmount(String(app.requestedAmount));
    setDecMonths(String(app.requestedMonths));
  };

  useEffect(() => { load().finally(() => setLoading(false)); }, [id]);

  async function act(fn, ok) {
    setBusy(true); setErr('');
    try { await fn(); toast.success(ok); await load(); }
    catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  async function runCredit() {
    await act(() => creditApi.assess({ applicationId: id }), 'Credit assessment requested.');
  }

  async function runEligibility() {
    const { app, profile, credit } = data;
    if (!profile) { setErr('Customer profile is incomplete; cannot assess eligibility.'); return; }
    const snap = app.termsSnapshot || {};
    setBusy(true); setErr('');
    try {
      const quote = await productApi.emiQuote({ productId: app.productId, amount: Number(app.requestedAmount), months: app.requestedMonths });
      await eligibilityApi.evaluate({
        applicationId: id,
        policyVersion: snap.policyVersion,
        monthlyIncome: Number(profile.monthlyIncome || 0),
        existingMonthlyObligations: Number(profile.existingMonthlyObligations || 0),
        estimatedEmi: Number(quote.monthlyEmi),
        employmentType: profile.employmentType || 'OTHER',
        requestedAmount: Number(app.requestedAmount),
        requestedMonths: app.requestedMonths,
        productMinAmount: Number(snap.minAmount || 0),
        productMaxAmount: Number(snap.maxAmount || app.requestedAmount),
        productMinMonths: Number(snap.minMonths || 1),
        productMaxMonths: Number(snap.maxMonths || app.requestedMonths),
        creditScore: credit?.score ?? null,
      });
      toast.success('Eligibility evaluated.');
      await load();
    } catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  async function submitRecommendation() {
    await act(() => approvalApi.recommend(id, { recommendation: rec, comment: recComment }), 'Recommendation recorded.');
    setRecComment('');
  }

  async function decide(kind) {
    const { app } = data;
    if (kind !== 'APPROVE' && !decReason) { setErr('A reason code is required to reject or return.'); return; }
    setBusy(true); setErr('');
    try {
      const comment = kind === 'APPROVE' && !decComment.trim() ? 'Approved by approver.' : decComment;
      const body = { decision: kind, reasonCode: decReason, comment, policyVersion: app.policyVersion };
      if (kind === 'APPROVE') { body.approvedAmount = Number(decAmount); body.approvedMonths = Number(decMonths); }
      await approvalApi.decide(id, body);
      const toStatus = kind === 'APPROVE' ? 'APPROVED' : kind === 'REJECT' ? 'REJECTED' : 'RETURNED_FOR_CORRECTION';
      await applicationApi.changeStatus(id, { toStatus, note: decReason || 'Decision recorded' });
      await notificationApi.create({
        userId: app.customerId, type: 'APPLICATION_DECISION',
        title: `Application ${titleCase(toStatus)}`,
        message: kind === 'APPROVE'
          ? 'Your loan application has been approved by the approver.'
          : `Your loan application has been ${titleCase(toStatus).toLowerCase()}.`,
      }).catch((e) => {
        toast.error(`Decision recorded, but the notification could not be sent: ${apiError(e)}`);
      });
      toast.success(`Application ${titleCase(toStatus).toLowerCase()}.`);
      await load();
    } catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  if (loading) return <Spinner />;
  if (!data) return <EmptyState title="Application not found" />;
  const { app, history, docs, eligibility, credit, approvals, profile } = data;

  const canReview = hasAny(roles, 'LOAN_OFFICER', 'CREDIT_ANALYST', 'ADMIN');
  const canCredit = hasAny(roles, 'CREDIT_ANALYST', 'LOAN_OFFICER', 'ADMIN');
  const canApprove = hasAny(roles, 'LOAN_APPROVER', 'ADMIN');
  const isUnderReview = app.status === 'UNDER_REVIEW';
  const isSubmitted = app.status === 'SUBMITTED';

  return (
    <>
      <PageHeader title={`Application ${app.id.slice(0, 8)}`}
        subtitle={`${money(app.requestedAmount)} · ${app.requestedMonths} months · ${app.purpose}`}
        actions={<StatusBadge status={app.status} />} />
      <Alert type="err">{err}</Alert>

      <div className="grid cols-2">
        <div className="stack">
          <Card title="Applicant">
            {!profile ? <EmptyState icon="☺" title="Profile unavailable" /> : <>
              <KV k="Name">{profile.fullName || '-'}</KV>
              <KV k="Date of birth">{date(profile.dateOfBirth)}</KV>
              <KV k="Employment">{titleCase(profile.employmentType)}</KV>
              <KV k="Monthly income">{money(profile.monthlyIncome)}</KV>
              <KV k="Existing obligations">{money(profile.existingMonthlyObligations)}</KV>
            </>}
          </Card>

          <Card title="Eligibility"
            actions={canReview && isUnderReview && <Button size="sm" variant="ghost" disabled={busy} onClick={runEligibility}>Run eligibility</Button>}>
            {!eligibility ? <EmptyState icon="⚖" title="Not assessed" hint="Start review, then run eligibility." /> : <>
              <KV k="Outcome"><StatusBadge status={eligibility.outcome} /></KV>
              <div className="divider" />
              {eligibility.rules.map((r) => (
                <div key={r.code} className="spread" style={{ padding: '6px 0' }}>
                  <div><div style={{ fontWeight: 600 }}>{titleCase(r.code)}</div><div className="small muted">{r.reason}</div></div>
                  <StatusBadge status={r.result} />
                </div>
              ))}
            </>}
          </Card>

          <Card title="Credit assessment"
            actions={canCredit && isUnderReview && <Button size="sm" variant="ghost" disabled={busy} onClick={runCredit}>Request credit</Button>}>
            {!credit ? <EmptyState icon="📊" title="No credit assessment" /> : <>
              <KV k="Status"><StatusBadge status={credit.status} /></KV>
              <KV k="Score">{credit.score ?? 'Pending'}</KV>
              <KV k="Band">{credit.scoreBand ? <StatusBadge status={credit.scoreBand} /> : '-'}</KV>
              <KV k="Provider ref">{credit.providerReference || '-'}</KV>
            </>}
          </Card>
        </div>

        <div className="stack">
          <Card title="Documents">
            {docs.length === 0 ? <EmptyState icon="📄" title="No documents" /> : docs.map((d) => (
              <div key={d.id} className="spread" style={{ padding: '7px 0', borderBottom: '1px solid var(--line)' }}>
                <div><div style={{ fontWeight: 600 }}>{titleCase(d.category)} <span className="small muted">v{d.version}</span></div>
                  <div className="small muted"><DocumentLink document={d} /></div></div>
                <StatusBadge status={d.status} />
              </div>
            ))}
          </Card>

          <Card title="Recommendations & decisions">
            {approvals.recommendations.length === 0 && approvals.decisions.length === 0
              ? <EmptyState icon="🧾" title="No recommendations yet" /> : <>
                {approvals.recommendations.map((r, i) => (
                  <div key={`r${i}`} className="spread" style={{ padding: '7px 0', borderBottom: '1px solid var(--line)' }}>
                    <div><div style={{ fontWeight: 600 }}>{titleCase(r.recommendation)}</div>
                      <div className="small muted">{r.comment} · {dateTime(r.createdAt)}</div></div>
                    <span className="badge info">Recommendation</span>
                  </div>
                ))}
                {approvals.decisions.map((d, i) => (
                  <div key={`d${i}`} className="spread" style={{ padding: '7px 0', borderBottom: '1px solid var(--line)' }}>
                    <div><div style={{ fontWeight: 600 }}>{titleCase(d.decision)} {d.approvedAmount ? `· ${money(d.approvedAmount)}` : ''}</div>
                      <div className="small muted">{d.reasonCode || ''} {d.comment || ''} · {dateTime(d.decidedAt)}</div></div>
                    <span className="badge ok">Decision</span>
                  </div>
                ))}
              </>}
          </Card>
        </div>
      </div>

      <div style={{ height: 18 }} />

      {/* Action panels */}
      {canReview && isSubmitted && (
        <Card title="Start review">
          <p className="small muted" style={{ marginBottom: 12 }}>Move this application into review to run eligibility and credit checks.</p>
          <Button disabled={busy} onClick={() => act(() => applicationApi.changeStatus(id, { toStatus: 'UNDER_REVIEW', note: 'Review started' }), 'Review started.')}>
            Start review
          </Button>
        </Card>
      )}

      {canReview && isUnderReview && (
        <Card title="Record recommendation">
          <div className="form-row">
            <Field label="Recommendation">
              <Select value={rec} onChange={(e) => setRec(e.target.value)}>
                <option value="RECOMMEND_APPROVE">Recommend approve</option>
                <option value="RECOMMEND_REJECT">Recommend reject</option>
                <option value="NEEDS_INFO">Needs more information</option>
              </Select>
            </Field>
            <Field label="Comment"><Input value={recComment} onChange={(e) => setRecComment(e.target.value)} placeholder="Summary for the approver" /></Field>
          </div>
          <Button disabled={busy} onClick={submitRecommendation}>Submit recommendation</Button>
        </Card>
      )}

      {canApprove && isUnderReview && (
        <>
          <div style={{ height: 18 }} />
          <Card title="Approval decision">
            <Alert type="info"><div>Maker-checker: if you recommended on this application, you cannot approve it.</div></Alert>
            <div className="form-row">
              <Field label="Approved amount"><MoneyInput value={decAmount} onChange={setDecAmount} /></Field>
              <Field label="Approved tenure (months)"><Input type="number" value={decMonths} onChange={(e) => setDecMonths(e.target.value)} /></Field>
            </div>
            <div className="form-row">
              <Field label="Reason code"><Input value={decReason} onChange={(e) => setDecReason(e.target.value)} placeholder="e.g. POLICY_MET" /></Field>
              <Field label="Comment"><Input value={decComment} onChange={(e) => setDecComment(e.target.value)} /></Field>
            </div>
            <div className="row wrap">
              <Button variant="success" disabled={busy} onClick={() => decide('APPROVE')}>Approve</Button>
              <Button variant="danger" disabled={busy} onClick={() => decide('REJECT')}>Reject</Button>
              <Button variant="ghost" disabled={busy} onClick={() => decide('RETURN')}>Return for correction</Button>
            </div>
          </Card>
        </>
      )}

      <div style={{ height: 18 }} />
      <Card title="Status history">
        <ul className="timeline">
          {history.map((h, i) => (
            <li key={i}><div className="t-title">{h.fromStatus ? `${titleCase(h.fromStatus)} → ` : ''}{titleCase(h.toStatus)}</div>
              <div className="t-meta">{h.note || ''} · {dateTime(h.changedAt)}</div></li>
          ))}
        </ul>
      </Card>
    </>
  );
}
