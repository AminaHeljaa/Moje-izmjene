import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../store/DriveDeskContext';
import { ActivePage } from './DashboardLayout';
import { formatDateOnly, formatTimeOnly } from '../utils/formatters';

interface InstructorHomeProps {
  onNavigate: (page: ActivePage) => void;
  globalSearch: string;
}

export const InstructorHome: React.FC<InstructorHomeProps> = ({ onNavigate, globalSearch }) => {
  const { state, currentUser, currentInstructor, addReminder, deleteReminder } = useDriveDesk();
  const [showReminderForm, setShowReminderForm] = useState(false);
  const [reminderText, setReminderText] = useState('');

  const instructorId = currentInstructor?.instructorId ?? -1;
  const myCandidates = state.candidates.filter((c) => c.instructorId === instructorId);
  const myLessons = state.lessons.filter((l) => l.instructorId === instructorId);
  const todayStr = '2026-12-16';
  const todaysLessons = myLessons.filter((l) => l.lessonDate.startsWith(todayStr));
  const completedLessons = myLessons.filter((l) => l.lessonStatus === 'COMPLETED');
  const scheduledLessonsCount = myLessons.filter((l) => l.lessonStatus === 'SCHEDULED').length;

  const filteredCandidates = useMemo(() => {
    const q = globalSearch.trim().toLowerCase();
    if (!q) return myCandidates;
    return myCandidates.filter((c) => `${c.firstName} ${c.lastName}`.toLowerCase().includes(q));
  }, [myCandidates, globalSearch]);

  const userReminders = state.reminders.filter((r) => r.ownerUserId === currentUser?.userId);

  const handleSaveReminder = (e: React.FormEvent) => {
    e.preventDefault();
    if (!reminderText.trim()) return;
    addReminder(reminderText);
    setReminderText('');
    setShowReminderForm(false);
  };

  const schedulePreview = todaysLessons.length > 0 ? todaysLessons : myLessons.filter((l) => l.lessonStatus === 'SCHEDULED').slice(0, 4);

  return (
    <div className="dashboard-body">
      {/* 4 STAT CARDS */}
      <div className="stat-cards-grid">
        <div className="stat-card stat-purple">
          <div className="stat-card-top">
            <span className="stat-title">Moji kandidati</span>
            <div className="stat-icon-box icon-purple">
              <img src="/images/candidates.png" alt="" />
            </div>
          </div>
          <div className="stat-value">{myCandidates.length}</div>
          <div className="stat-footer">
            <span className="stat-note">
              {myCandidates.filter((c) => c.trainingStatus === 'ACTIVE').length} aktivnih na obuci
            </span>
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
              {todaysLessons.length > 0 ? `${todaysLessons.length} zakazano za danas` : 'Nema zakazanih časova danas'}
            </span>
          </div>
        </div>

        <div className="stat-card stat-orange">
          <div className="stat-card-top">
            <span className="stat-title">Održani časovi</span>
            <div className="stat-icon-box icon-orange">
              <img src="/images/casovi.png" alt="" />
            </div>
          </div>
          <div className="stat-value">{completedLessons.length}</div>
          <div className="stat-footer">
            <span className="stat-note">Ukupno evidentirano</span>
          </div>
        </div>

        <div className="stat-card stat-violet">
          <div className="stat-card-top">
            <span className="stat-title">Predstojeći termini</span>
            <div className="stat-icon-box icon-violet">
              <img src="/images/ispiti.png" alt="" />
            </div>
          </div>
          <div className="stat-value">{scheduledLessonsCount}</div>
          <div className="stat-footer">
            <span className="stat-note">Zakazani termini vožnje</span>
          </div>
        </div>
      </div>

      {/* TOP PANELS */}
      <div className="dashboard-grid-instructor">
        <div className="panel">
          <div className="panel-header">
            <div>
              <h2 className="panel-title">Današnji raspored</h2>
              <span className="panel-subtitle">Pregled Vaših zakazanih časova</span>
            </div>
            <button type="button" className="panel-link" onClick={() => onNavigate('raspored-casova')}>
              Svi časovi
            </button>
          </div>

          <table className="data-table">
            <thead>
              <tr>
                <th>Vrijeme</th>
                <th>Kandidat</th>
                <th>Vrsta časa</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {schedulePreview.length === 0 ? (
                <tr>
                  <td colSpan={4} style={{ textAlign: 'center', padding: 20, color: '#9699A7' }}>
                    Nema zakazanih časova.
                  </td>
                </tr>
              ) : (
                schedulePreview.map((l) => {
                  const c = state.candidates.find((cand) => cand.candidateId === l.candidateId);
                  return (
                    <tr key={l.lessonId}>
                      <td>
                        <div className="cell-name">{formatTimeOnly(l.lessonDate)}</div>
                        <div className="cell-muted">{formatDateOnly(l.lessonDate)}</div>
                      </td>
                      <td className="cell-name">{c ? `${c.firstName} ${c.lastName}` : '—'}</td>
                      <td>{l.lessonType === 'THEORY' ? 'Teorija' : 'Vožnja'}</td>
                      <td>
                        <span
                          className={`pill ${
                            l.lessonStatus === 'COMPLETED'
                              ? 'pill-green'
                              : l.lessonStatus === 'CANCELLED'
                                ? 'pill-red'
                                : 'pill-orange'
                          }`}
                        >
                          {l.lessonStatus === 'COMPLETED'
                            ? 'Održan'
                            : l.lessonStatus === 'CANCELLED'
                              ? 'Otkazan'
                              : 'Zakazan'}
                        </span>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>

        <div className="panel">
          <div className="panel-header">
            <div>
              <h2 className="panel-title">Moji kandidati</h2>
              <span className="panel-subtitle">Kandidati dodijeljeni Vama</span>
            </div>
            <button type="button" className="panel-link" onClick={() => onNavigate('moji-kandidati')}>
              Prikaži sve
            </button>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 6, maxHeight: 220, overflowY: 'auto' }}>
            {filteredCandidates.length === 0 ? (
              <div style={{ textAlign: 'center', padding: 24, color: '#9699A7', fontSize: 12 }}>
                Još nemate dodijeljenih kandidata.
              </div>
            ) : (
              filteredCandidates.slice(0, 5).map((cand) => (
                <div
                  key={cand.candidateId}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    padding: '8px 10px',
                    borderRadius: 8,
                    border: '1px solid #eef0f4',
                  }}
                >
                  <div>
                    <div className="cell-name">
                      {cand.firstName} {cand.lastName}
                    </div>
                    <div className="cell-muted">
                      {cand.phone} • {cand.address}
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: 4 }}>
                    {cand.categories.map((cat) => (
                      <span key={cat.categoryId} className="category-chip">
                        {cat.categoryCode}
                      </span>
                    ))}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      {/* BOTTOM PANELS */}
      <div className="dashboard-grid-instructor">
        <div className="panel">
          <div>
            <h2 className="panel-title">Brze akcije</h2>
            <span className="panel-subtitle">Najčešće aktivnosti instruktora</span>
          </div>
          <div className="quick-actions-grid">
            <button
              type="button"
              className="quick-button quick-primary"
              onClick={() => onNavigate('evidencija-casova')}
            >
              ＋ Evidentiraj čas
            </button>
            <button
              type="button"
              className="quick-button quick-blue"
              onClick={() => onNavigate('moji-kandidati')}
            >
              Moji kandidati
            </button>
            <button
              type="button"
              className="quick-button"
              onClick={() => onNavigate('raspored-casova')}
            >
              Raspored časova
            </button>
            <button
              type="button"
              className="quick-button"
              onClick={() => onNavigate('dokumentacija')}
            >
              Dokumentacija
            </button>
          </div>
          <span className="panel-subtitle" style={{ marginTop: 'auto' }}>
            Brz pristup najčešćim aktivnostima.
          </span>
        </div>

        <div className="panel">
          <div className="panel-header">
            <h2 className="panel-title">Podsjetnici</h2>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span className="stat-badge badge-purple">{userReminders.length}</span>
              <button
                type="button"
                className="reminder-add-button"
                onClick={() => setShowReminderForm((v) => !v)}
              >
                ＋ Dodaj
              </button>
            </div>
          </div>

          <div className="reminders-panel">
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
                    onClick={() => setShowReminderForm(false)}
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
              <span style={{ color: '#8A8DA0', fontSize: 11 }}>
                Predstojeći časovi i važni termini prikazivat će se ovdje.
              </span>
            ) : (
              userReminders.map((rem) => (
                <div key={rem.id} className="reminder-row">
                  <span className="reminder-text">• {rem.text}</span>
                  <button
                    type="button"
                    className="reminder-delete-button"
                    onClick={() => deleteReminder(rem.id)}
                  >
                    ✕
                  </button>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
