import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { Payment } from '../../types/models';
import { formatDateTime, formatMoney, getInitials } from '../../utils/formatters';
import { parsePaymentAmount, sanitizeCurrencyInput, validatePayment } from '../../utils/paymentValidator';

interface PaymentsPageProps {
  globalSearch: string;
}

type PaymentMethod = 'Gotovina' | 'Žiralno' | 'Kartica';

function extractMethod(desc: string): PaymentMethod {
  if (desc.startsWith('[Žiralno]')) return 'Žiralno';
  if (desc.startsWith('[Kartica]')) return 'Kartica';
  return 'Gotovina';
}

export const PaymentsPage: React.FC<PaymentsPageProps> = ({ globalSearch }) => {
  const { state, currentUser, currentInstructor, addPayment, updatePayment, deletePayment } = useDriveDesk();
  const isAdmin = currentUser?.roleName === 'ADMIN';

  const [search, setSearch] = useState('');
  const [selectedCandidateId, setSelectedCandidateId] = useState<number | null>(null);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [editing, setEditing] = useState<Payment | null>(null);
  const [formCandId, setFormCandId] = useState<number>(state.candidates[0]?.candidateId ?? 1);
  const [amountText, setAmountText] = useState('');
  const [paymentDate, setPaymentDate] = useState('2026-12-16');
  const [method, setMethod] = useState<PaymentMethod>('Gotovina');
  const [note, setNote] = useState('');
  const [formError, setFormError] = useState<string | null>(null);

  const scopedCandidates = useMemo(() => {
    if (isAdmin) return state.candidates;
    const id = currentInstructor?.instructorId ?? -1;
    return state.candidates.filter((c) => c.instructorId === id);
  }, [state.candidates, isAdmin, currentInstructor]);

  const scopedPayments = useMemo(() => {
    const allowedIds = new Set(scopedCandidates.map((c) => c.candidateId));
    return state.payments.filter((p) => allowedIds.has(p.candidateId));
  }, [state.payments, scopedCandidates]);

  const candidateTotals = useMemo(() => {
    const map = new Map<number, number>();
    for (const p of scopedPayments) {
      map.set(p.candidateId, (map.get(p.candidateId) ?? 0) + p.amount);
    }
    return map;
  }, [scopedPayments]);

  const totalCollected = useMemo(
    () => scopedPayments.reduce((s, p) => s + p.amount, 0),
    [scopedPayments]
  );
  const totalContracted = useMemo(
    () => scopedCandidates.reduce((s, c) => s + c.totalPrice, 0),
    [scopedCandidates]
  );
  const totalDebt = Math.max(0, totalContracted - totalCollected);

  const filteredPayments = useMemo(() => {
    const q = (search || globalSearch).trim().toLowerCase();
    return scopedPayments.filter((p) => {
      if (selectedCandidateId !== null && p.candidateId !== selectedCandidateId) return false;
      if (!q) return true;
      const cand = state.candidates.find((c) => c.candidateId === p.candidateId);
      const name = cand ? `${cand.firstName} ${cand.lastName}`.toLowerCase() : '';
      return name.includes(q) || p.description.toLowerCase().includes(q);
    });
  }, [scopedPayments, selectedCandidateId, search, globalSearch, state.candidates]);

  const openNew = () => {
    setEditing(null);
    setFormCandId(scopedCandidates[0]?.candidateId ?? 1);
    setAmountText('');
    setPaymentDate('2026-12-16');
    setMethod('Gotovina');
    setNote('');
    setFormError(null);
    setDrawerOpen(true);
  };

  const openEdit = (p: Payment) => {
    setEditing(p);
    setFormCandId(p.candidateId);
    setAmountText(p.amount.toFixed(2).replace('.', ','));
    setPaymentDate(p.paymentDate.slice(0, 10));
    setMethod(extractMethod(p.description));
    setNote(p.description.replace(/^\[(Gotovina|Žiralno|Kartica)\]\s*/, ''));
    setFormError(null);
    setDrawerOpen(true);
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    const cand = state.candidates.find((c) => c.candidateId === formCandId);
    const err = validatePayment(cand, amountText, paymentDate, note);
    if (err) {
      setFormError(err);
      return;
    }
    const parsedAmount = parsePaymentAmount(amountText);
    const formattedDesc = `[${method}] ${note.trim() || 'Rata obuke'}`;
    if (editing) {
      updatePayment({
        ...editing,
        candidateId: formCandId,
        amount: parsedAmount,
        paymentDate: `${paymentDate}T12:00:00`,
        description: formattedDesc,
      });
    } else {
      addPayment({
        candidateId: formCandId,
        amount: parsedAmount,
        paymentDate: `${paymentDate}T12:00:00`,
        description: formattedDesc,
      });
    }
    setDrawerOpen(false);
  };

  return (
    <div className="payments-body">
      <div className="hero-banner exec-stagger-0">
        <div className="hero-decor-1" />
        <div className="hero-decor-2" />
        <div className="hero-icon-emblem">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <rect x="2" y="5" width="20" height="14" rx="2" />
            <path d="M2 10h20" />
          </svg>
        </div>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <h2 className="hero-title">Uplate i finansije</h2>
            <span className={`hero-role-chip ${isAdmin ? '' : 'role-chip-instructor'}`}>
              {isAdmin ? 'ADMIN' : 'INSTRUKTOR'}
            </span>
          </div>
          <p className="hero-subtitle">
            {isAdmin
              ? 'Pregled naplate, dugovanja kandidata i evidentiranje novih transakcija'
              : 'Read-only pregled uplata i statusa školarine za Vaše dodijeljene kandidate'}
          </p>
        </div>
        <div style={{ flex: 1 }} />
        {isAdmin && (
          <button type="button" className="hero-cta-button" onClick={openNew}>
            ＋ Nova uplata
          </button>
        )}
      </div>

      <div className="kpi-grid-3">
        <div className="kpi-card kpi-card-emerald exec-stagger-1">
          <div className="kpi-decor-circle" />
          <div className="kpi-decor-circle-soft" />
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 4 }}>
            <span className="kpi-label">UKUPNO NAPLAĆENO</span>
            <div className="kpi-icon-circle">
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                <path d="M17 9V7a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2m2 4h10a2 2 0 002-2v-6a2 2 0 00-2-2H9a2 2 0 00-2 2v6a2 2 0 002 2zm7-5a2 2 0 11-4 0 2 2 0 014 0z" />
              </svg>
            </div>
          </div>
          <div className="kpi-number exec-mono">{formatMoney(totalCollected)}</div>
          <div className="kpi-description">{scopedPayments.length} evidentiranih uplata</div>
        </div>
        <div className="kpi-card kpi-card-amber exec-stagger-2">
          <div className="kpi-decor-circle" />
          <div className="kpi-decor-circle-soft" />
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 4 }}>
            <span className="kpi-label">PREOSTALO DUGOVANJE</span>
            <div className="kpi-icon-circle">
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                <path d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </div>
          </div>
          <div className="kpi-number exec-mono">{formatMoney(totalDebt)}</div>
          <div className="kpi-description">Od ukupno ugovorenih {formatMoney(totalContracted)}</div>
        </div>
        <div className="kpi-card kpi-card-indigo exec-stagger-3">
          <div className="kpi-decor-circle" />
          <div className="kpi-decor-circle-soft" />
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 4 }}>
            <span className="kpi-label">UKUPNA ZARADA</span>
            <div className="kpi-icon-circle">
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                <path d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8V7m0 1v8m0 0v1" />
              </svg>
            </div>
          </div>
          <div className="kpi-number exec-mono">{formatMoney(totalContracted)}</div>
          <div className="kpi-description">Ukupna vrijednost ugovorenih obuka</div>
        </div>
      </div>

      {!isAdmin && (
        <div className="progress-section-card exec-stagger-4">
          <div className="panel-header">
            <span className="panel-title">Status otplate po kandidatima</span>
            {selectedCandidateId !== null && (
              <button type="button" className="panel-link" onClick={() => setSelectedCandidateId(null)}>
                Prikaži sve kandidate
              </button>
            )}
          </div>
          <div className="carousel-track">
            {scopedCandidates.map((cand) => {
              const paid = candidateTotals.get(cand.candidateId) ?? 0;
              const pct = cand.totalPrice > 0 ? Math.min(100, Math.round((paid / cand.totalPrice) * 100)) : 0;
              const active = selectedCandidateId === cand.candidateId;
              return (
                <div
                  key={cand.candidateId}
                  className={`candidate-carousel-card ${active ? 'candidate-carousel-card-active' : ''}`}
                  onClick={() => setSelectedCandidateId(active ? null : cand.candidateId)}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                    <div className={`avatar-circle avatar-grad-${cand.candidateId % 6}`}>
                      {getInitials(cand.firstName, cand.lastName)}
                    </div>
                    <div style={{ minWidth: 0, flex: 1 }}>
                      <div className="cell-name" style={{ whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                        {cand.firstName} {cand.lastName}
                      </div>
                      <div className="cell-muted exec-mono">{pct}% naplaćeno</div>
                    </div>
                    <span className={`status-pill ${pct >= 100 ? 'status-paid' : pct > 0 ? 'status-pending' : 'status-overdue'}`}>
                      {pct >= 100 ? 'Plaćeno' : `${formatMoney(cand.totalPrice - paid)}`}
                    </span>
                  </div>
                  <div className="progress-track">
                    <div className="progress-fill" style={{ width: `${pct}%` }} />
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}

      <div className="filter-card exec-filter-bar exec-stagger-4">
        <div className="exec-filter-top-row">
          <div className="filter-group" style={{ flex: 1, minWidth: 220 }}>
            <label className="filter-label">Pretraga uplata</label>
            <input
              className="filter-input"
              placeholder="Kandidat, opis, način plaćanja..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <span className="exec-result-counter" style={{ alignSelf: 'flex-end', paddingBottom: 8 }}>
            Prikazano <strong>{filteredPayments.length}</strong> od {scopedPayments.length} uplata
          </span>
        </div>
      </div>

      <div className="table-card exec-table-card exec-stagger-5">
        <div style={{ overflowX: 'auto' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Kandidat</th>
                <th>Način plaćanja</th>
                <th>Datum</th>
                <th>Opis</th>
                <th>Iznos</th>
                {isAdmin && <th>Akcije</th>}
              </tr>
            </thead>
            <tbody>
              {filteredPayments.length === 0 ? (
                <tr>
                  <td colSpan={isAdmin ? 6 : 5} style={{ textAlign: 'center', padding: 36, color: '#64748b' }}>
                    Nema evidentiranih uplata za odabrane kriterije.
                  </td>
                </tr>
              ) : (
                filteredPayments.map((p, idx) => {
                  const cand = state.candidates.find((c) => c.candidateId === p.candidateId);
                  const m = extractMethod(p.description);
                  const pillCls = m === 'Žiralno' ? 'method-pill-bank' : m === 'Kartica' ? 'method-pill-card' : 'method-pill-cash';
                  return (
                    <tr
                      key={p.paymentId}
                      className="exam-row-hoverable exec-row-enter"
                      style={{ animationDelay: `${Math.min(idx, 12) * 35}ms` }}
                    >
                      <td>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                          <div className={`avatar-circle avatar-grad-${p.candidateId % 6}`}>
                            {getInitials(cand?.firstName, cand?.lastName)}
                          </div>
                          <div>
                            <div className="cell-name">
                              {cand ? `${cand.firstName} ${cand.lastName}` : `Kandidat #${p.candidateId}`}
                            </div>
                            <div className="cell-muted exec-mono">
                              {cand?.jmbg ?? `#UPL-${String(p.paymentId).padStart(5, '0')}`}
                            </div>
                          </div>
                        </div>
                      </td>
                      <td>
                        <span className={`method-pill ${pillCls}`}>{m}</span>
                      </td>
                      <td className="exec-mono" style={{ fontWeight: 600 }}>
                        {formatDateTime(p.paymentDate)}
                      </td>
                      <td>{p.description}</td>
                      <td className="exec-mono" style={{ fontWeight: 700, color: '#047857' }}>
                        {formatMoney(p.amount)}
                      </td>
                      {isAdmin && (
                        <td>
                          <div style={{ display: 'flex', gap: 6 }}>
                            <button type="button" className="row-icon-button" onClick={() => openEdit(p)}>
                              Uredi
                            </button>
                            <button
                              type="button"
                              className="row-icon-button row-icon-danger"
                              onClick={() => deletePayment(p.paymentId)}
                            >
                              Obriši
                            </button>
                          </div>
                        </td>
                      )}
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      {drawerOpen && (
        <div className="drawer-overlay" onClick={() => setDrawerOpen(false)}>
          <div className="drawer-card" onClick={(e) => e.stopPropagation()}>
            <div className="drawer-header-gradient">
              <div>
                <div style={{ fontSize: 16, fontWeight: 700 }}>{editing ? 'Uredi uplatu' : 'Nova uplata'}</div>
                <div style={{ fontSize: 12, color: '#c7d2fe' }}>
                  {editing ? 'Izmjena evidentirane transakcije' : 'Unesite podatke o novoj uplati kandidata'}
                </div>
              </div>
              <div style={{ flex: 1 }} />
              <button type="button" className="drawer-close-x" onClick={() => setDrawerOpen(false)}>
                ✕
              </button>
            </div>
            <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', flex: 1 }}>
              <div className="drawer-form-body">
                {formError && <div className="login-alert login-alert-error">{formError}</div>}
                <div className="filter-group">
                  <label className="filter-label">Kandidat</label>
                  <select className="filter-select" value={formCandId} onChange={(e) => setFormCandId(Number(e.target.value))}>
                    {scopedCandidates.map((c) => (
                      <option key={c.candidateId} value={c.candidateId}>
                        {c.firstName} {c.lastName}
                      </option>
                    ))}
                  </select>
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">Iznos (KM)</label>
                    <input
                      className="filter-input"
                      placeholder="npr. 250,00"
                      value={amountText}
                      onChange={(e) => setAmountText(sanitizeCurrencyInput(e.target.value))}
                    />
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Datum uplate</label>
                    <input type="date" className="filter-input" value={paymentDate} onChange={(e) => setPaymentDate(e.target.value)} />
                  </div>
                </div>
                <div className="filter-group">
                  <label className="filter-label">Način plaćanja</label>
                  <div className="method-cards-row">
                    {(['Gotovina', 'Žiralno', 'Kartica'] as PaymentMethod[]).map((m) => (
                      <button
                        key={m}
                        type="button"
                        className={`method-card ${method === m ? 'method-card-active' : ''}`}
                        onClick={() => setMethod(m)}
                      >
                        <span style={{ fontSize: 12, fontWeight: 700, color: '#1b1a2e' }}>{m}</span>
                      </button>
                    ))}
                  </div>
                </div>
                <div className="filter-group">
                  <label className="filter-label">Napomena</label>
                  <input className="filter-input" value={note} onChange={(e) => setNote(e.target.value)} placeholder="npr. Druga rata" />
                </div>
              </div>
              <div className="drawer-footer">
                <button type="button" className="secondary-button" onClick={() => setDrawerOpen(false)}>
                  Otkaži
                </button>
                <button type="submit" className="primary-button">
                  Sačuvaj uplatu
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
