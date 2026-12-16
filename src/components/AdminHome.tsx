import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../store/DriveDeskContext';
import { ActivePage } from './DashboardLayout';
import { formatCompactMoney, formatTimeOnly } from '../utils/formatters';

interface AdminHomeProps {
  onNavigate: (page: ActivePage) => void;
  globalSearch: string;
}

export const AdminHome: React.FC<AdminHomeProps> = ({ onNavigate, globalSearch }) => {
  const { state, currentUser, addReminder, deleteReminder } = useDriveDesk();
  const [showReminderForm, setShowReminderForm] = useState(false);
  const [reminderText, setReminderText] = useState('');

  const activeCandidates = state.candidates.filter((c) => c.trainingStatus === 'ACTIVE');
  const todayStr = '2026-12-16';
  const todaysLessons = state.lessons.filter((l) => l.lessonDate.startsWith(todayStr));
  const upcomingLessons = useMemo(() => {
    const q = globalSearch.trim().toLowerCase();
    const list = todaysLessons.length > 0 ? todaysLessons : state.lessons.slice(0, 5);
    if (!q) return list;
    return list.filter((l) => {
      const c = state.candidates.find((x) => x.candidateId === l.candidateId);
      const i = state.instructors.find((x) => x.instructorId === l.instructorId);
      const cName = c ? `${c.firstName} ${c.lastName}`.toLowerCase() : '';
      const iName = i ? `${i.firstName} ${i.lastName}`.toLowerCase() : '';
      return cName.includes(q) || iName.includes(q);
    });
  }, [todaysLessons, state.lessons, state.candidates, state.instructors, globalSearch]);

  const scheduledExams = state.exams.filter((e) => e.result === 'SCHEDULED').length;
  const passedExams = state.exams.filter((e) => e.result === 'PASSED').length;
  const failedExams = state.exams.filter((e) => e.result === 'FAILED').length;
  const finishedExams = passedExams + failedExams;
  const passRate = finishedExams > 0 ? Math.round((passedExams / finishedExams) * 100) : 0;

  const currentMonth = '2026-12';
  const monthlyRevenue = state.payments
    .filter((p) => p.paymentDate.startsWith(currentMonth))
    .reduce((sum, p) => sum + p.amount, 0);

  const userReminders = state.reminders.filter((r) => r.ownerUserId === currentUser?.userId);

  const handleSaveReminder = (e: React.FormEvent) => {
    e.preventDefault();
    if (!reminderText.trim()) return;
    addReminder(reminderText);
    setReminderText('');
    setShowReminderForm(false);
  };

  // Monthly chart points (Oct, Nov, Dec 2026)
  const months = [
    { key: '2026-10', label: 'Okt' },
    { key: '2026-11', label: 'Nov' },
    { key: '2026-12', label: 'Dec' },
  ];
  const monthStats = months.map((m) => ({
    label: m.label,
    lessons: state.lessons.filter((l) => l.lessonDate.startsWith(m.key)).length,
    revenue: state.payments
      .filter((p) => p.paymentDate.startsWith(m.key))
      .reduce((s, p) => s + p.amount, 0),
  }));

  const maxRev = Math.max(1000, ...monthStats.map((m) => m.revenue));
  const maxLessons = Math.max(10, ...monthStats.map((m) => m.lessons));

  return (
    <div className="dashboard-body">
      {/* 4 STAT CARDS */}
      <div className="stat-cards-grid">
        <div className="stat-card stat-purple">
          <div className="stat-card-top">
            <span className="stat-title">Aktivni kandidati</span>
            <div className="stat-icon-box icon-purple">
              <img src="/images/candidates.png" alt="" />
            </div>
          </div>
          <div className="stat-value">{activeCandidates.length}</div>
          <div className="stat-footer">
            <span className="stat-badge badge-purple">{state.candidates.length} ukupno</span>
            <svg width="58" height="24" viewBox="0 0 80 32" fill="none" aria-hidden="true">
              <path
                d="M0 28 C 8 24, 14 10, 22 18 S 34 30, 42 16 S 56 2, 64 10 S 72 8, 80 2"
                stroke="#7C3AED"
                strokeWidth="2.3"
                strokeLinecap="round"
              />
            </svg>
          </div>
        </div>

        <div className="stat-card stat-blue">
          <div className="stat-card-top">
            <span className="stat-title">Časovi danas</span>
            <div className="stat-icon-box icon-blue">
              <img src="/images/casovi.png" alt="" />
            </div>
          </div>
          <div className="stat-value">{todaysLessons.length}</div>
          <div className="stat-footer">
            <span className="stat-note">
              {state.lessons.filter((l) => l.lessonStatus === 'SCHEDULED').length} zakazano •{' '}
              {state.lessons.filter((l) => l.lessonStatus === 'COMPLETED').length} završeno
            </span>
            <svg width="58" height="24" viewBox="0 0 80 32" fill="none" aria-hidden="true">
              <path
                d="M0 24 C 8 24, 12 8, 22 8 S 34 28, 44 24 S 56 14, 66 16 S 74 18, 80 16"
                stroke="#4F8DE8"
                strokeWidth="2.3"
                strokeLinecap="round"
              />
            </svg>
          </div>
        </div>

        <div className="stat-card stat-orange">
          <div className="stat-card-top">
            <span className="stat-title">Ispiti ove sedmice</span>
            <div className="stat-icon-box icon-orange">
              <img src="/images/ispiti.png" alt="" />
            </div>
          </div>
          <div className="stat-value">{scheduledExams}</div>
          <div className="stat-footer">
            <span className="stat-note">
              {scheduledExams} zakazanih • {passedExams} položenih
            </span>
            <svg width="58" height="24" viewBox="0 0 80 32" fill="none" aria-hidden="true">
              <path
                d="M0 20 C 10 20, 14 10, 24 12 S 36 24, 46 20 S 58 8, 68 14 S 76 20, 80 20"
                stroke="#F5A524"
                strokeWidth="2.3"
                strokeLinecap="round"
              />
            </svg>
          </div>
        </div>

        <div className="stat-card stat-violet">
          <div className="stat-card-top">
            <span className="stat-title">Mjesečni prihod</span>
            <div className="stat-icon-box icon-violet">
              <img src="/images/uplate.png" alt="" />
            </div>
          </div>
          <div className="stat-value">{formatCompactMoney(monthlyRevenue)} KM</div>
          <div className="stat-footer">
            <span className="stat-badge badge-green">Decembar 2026.</span>
            <svg width="58" height="24" viewBox="0 0 80 32" fill="none" aria-hidden="true">
              <path
                d="M0 30 C 8 26, 14 14, 22 20 S 34 28, 42 16 S 56 12, 64 8 S 72 6, 80 0"
                stroke="#A855F7"
                strokeWidth="2.3"
                strokeLinecap="round"
              />
            </svg>
          </div>
        </div>
      </div>

      {/* CHARTS ROW */}
      <div className="dashboard-grid-2col">
        <div className="panel">
          <div className="panel-header">
            <div>
              <h2 className="panel-title">Analitika prihoda i časova</h2>
              <span className="panel-subtitle">Mjesečni pregled</span>
            </div>
            <div className="legend-row">
              <span className="legend-purple">● Časovi</span>
              <span className="legend-blue">● Prihod</span>
            </div>
          </div>

          <div style={{ paddingTop: 6 }}>
            <svg viewBox="0 0 420 135" style={{ width: '100%', height: 135 }}>
              {[25, 55, 85, 110].map((y) => (
                <line key={y} x1="30" y1={y} x2="400" y2={y} stroke="#ECEEF4" strokeWidth="1" />
              ))}
              {monthStats.map((m, idx) => {
                const x = 80 + idx * 140;
                const revH = (m.revenue / maxRev) * 85;
                const lesH = (m.lessons / maxLessons) * 85;
                return (
                  <g key={m.label}>
                    <rect x={x - 24} y={110 - lesH} width="20" height={lesH} rx="4" fill="#6540C9" opacity="0.88" />
                    <rect x={x + 4} y={110 - revH} width="20" height={revH} rx="4" fill="#4F8DE8" opacity="0.88" />
                    <text x={x} y="128" textAnchor="middle" fontSize="11" fill="#777B8D">
                      {m.label} ({m.lessons} č / {formatCompactMoney(m.revenue)} KM)
                    </text>
                  </g>
                );
              })}
            </svg>
          </div>
        </div>

        <div className="panel">
          <div className="panel-header">
            <h2 className="panel-title">Statistika prolaznosti (ispiti)</h2>
            <button
              type="button"
              className="stats-shortcut-link"
              onClick={() => onNavigate('statistika')}
            >
              Otvori statistiku →
            </button>
          </div>
          <div className="donut-wrap">
            <div className="donut-circle-box">
              <svg width="112" height="112" viewBox="0 0 112 112">
                <circle cx="56" cy="56" r="44" fill="none" stroke="#E9EAF0" strokeWidth="13" />
                <circle
                  cx="56"
                  cy="56"
                  r="44"
                  fill="none"
                  stroke="#4F8DE8"
                  strokeWidth="13"
                  strokeDasharray={`${(passRate / 100) * 276.46} 276.46`}
                  strokeLinecap="round"
                  transform="rotate(-90 56 56)"
                />
              </svg>
              <div className="donut-center">
                <span className="donut-value">{passRate}%</span>
                <span className="donut-caption">Prolaznost</span>
              </div>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              <span className="legend-blue">● Položili: {passedExams}</span>
              <span className="legend-red">● Pali: {failedExams}</span>
              <span className="legend-orange">● U toku / Zakazani: {scheduledExams}</span>
            </div>
          </div>
          <span className="panel-subtitle">Ukupno evidentirano {state.exams.length} ispita u sistemu.</span>
        </div>
      </div>

      {/* BOTTOM ROW: TODAY'S LESSONS + QUICK ACTIONS & REMINDERS */}
      <div className="dashboard-grid-2col">
        <div className="panel">
          <div className="panel-header">
            <h2 className="panel-title">Današnji časovi vožnje</h2>
            <span className="panel-subtitle">{todaysLessons.length} termina danas</span>
          </div>

          <div style={{ overflowX: 'auto' }}>
            <table className="data-table">
              <thead>
                <tr>
                  <th>Vrijeme</th>
                  <th>Kandidat</th>
                  <th>Instruktor</th>
                  <th>Kat.</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {upcomingLessons.length === 0 ? (
                  <tr>
                    <td colSpan={5} style={{ textAlign: 'center', padding: 24, color: '#9699A7' }}>
                      Nema zakazanih časova za prikaz.
                    </td>
                  </tr>
                ) : (
                  upcomingLessons.map((lesson) => {
                    const cand = state.candidates.find((c) => c.candidateId === lesson.candidateId);
                    const inst = state.instructors.find((i) => i.instructorId === lesson.instructorId);
                    const cat = state.categories.find((ct) => ct.categoryId === lesson.categoryId);
                    const statusPill =
                      lesson.lessonStatus === 'COMPLETED'
                        ? 'pill-green'
                        : lesson.lessonStatus === 'CANCELLED'
                          ? 'pill-red'
                          : 'pill-orange';
                    const statusLabel =
                      lesson.lessonStatus === 'COMPLETED'
                        ? 'Održan'
                        : lesson.lessonStatus === 'CANCELLED'
                          ? 'Otkazan'
                          : 'Zakazan';
                    return (
                      <tr key={lesson.lessonId}>
                        <td>{formatTimeOnly(lesson.lessonDate)}</td>
                        <td className="cell-name">
                          {cand ? `${cand.firstName} ${cand.lastName}` : `#${lesson.candidateId}`}
                        </td>
                        <td>{inst ? `${inst.firstName} ${inst.lastName}` : '—'}</td>
                        <td>
                          <span className="category-chip">{cat?.categoryCode ?? 'B'}</span>
                        </td>
                        <td>
                          <span className={`pill ${statusPill}`}>{statusLabel}</span>
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 'auto' }}>
            <button type="button" className="panel-link" onClick={() => onNavigate('casovi')}>
              Prikaži sve časove →
            </button>
          </div>
        </div>

        <div className="panel">
          <h2 className="panel-title">Brze akcije</h2>
          <div className="quick-actions-grid">
            <button
              type="button"
              className="quick-button quick-primary"
              onClick={() => onNavigate('kandidati')}
            >
              ＋ Novi kandidat
            </button>
            <button
              type="button"
              className="quick-button quick-blue"
              onClick={() => onNavigate('casovi')}
            >
              ＋ Zakaži čas
            </button>
            <button type="button" className="quick-button" onClick={() => onNavigate('uplate')}>
              ＋ Evidentiraj uplatu
            </button>
            <button type="button" className="quick-button" onClick={() => onNavigate('ispiti')}>
              ▣ Novi ispitni termin
            </button>
          </div>

          <div className="reminders-panel">
            <div className="panel-header">
              <span className="notification-title">Podsjetnici</span>
              <button
                type="button"
                className="reminder-add-button"
                onClick={() => setShowReminderForm((v) => !v)}
              >
                ＋ Dodaj podsjetnik
              </button>
            </div>

            {showReminderForm && (
              <form onSubmit={handleSaveReminder} style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                <input
                  type="text"
                  className="reminder-input"
                  placeholder="Napiši podsjetnik..."
                  value={reminderText}
                  onChange={(e) => setReminderText(e.target.value)}
                  autoFocus
                />
                <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8 }}>
                  <button
                    type="button"
                    className="reminder-cancel-button"
                    onClick={() => {
                      setReminderText('');
                      setShowReminderForm(false);
                    }}
                  >
                    Otkaži
                  </button>
                  <button type="submit" className="reminder-save-button">
                    Sačuvaj
                  </button>
                </div>
              </form>
            )}

            {userReminders.length === 0 ? (
              <span style={{ color: '#8A8DA0', fontSize: 11 }}>Nema podsjetnika.</span>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6, maxHeight: 150, overflowY: 'auto' }}>
                {userReminders.map((rem) => (
                  <div key={rem.id} className="reminder-row">
                    <span className="reminder-text">• {rem.text}</span>
                    <button
                      type="button"
                      className="reminder-delete-button"
                      onClick={() => deleteReminder(rem.id)}
                      title="Obriši podsjetnik"
                    >
                      ✕
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
