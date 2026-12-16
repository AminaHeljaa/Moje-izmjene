import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { LessonStatus, LessonType } from '../../types/models';
import { formatDateOnly, formatTimeOnly } from '../../utils/formatters';

interface LessonsPageProps {
  globalSearch: string;
  mode: 'admin' | 'schedule' | 'log';
}

export const LessonsPage: React.FC<LessonsPageProps> = ({ globalSearch, mode }) => {
  const { state, currentUser, currentInstructor, addLesson, updateLesson, deleteLesson } = useDriveDesk();
  const isAdmin = currentUser?.roleName === 'ADMIN';

  const [typeFilter, setTypeFilter] = useState<'ALL' | LessonType>('ALL');
  const [statusFilter, setStatusFilter] = useState<'ALL' | LessonStatus>(
    mode === 'schedule' ? 'SCHEDULED' : mode === 'log' ? 'COMPLETED' : 'ALL'
  );
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [candidateId, setCandidateId] = useState<number>(state.candidates[0]?.candidateId ?? 1);
  const [lessonType, setLessonType] = useState<LessonType>('PRACTICAL');
  const [lessonStatus, setLessonStatus] = useState<LessonStatus>('SCHEDULED');
  const [lessonDate, setLessonDate] = useState('2026-12-16');
  const [lessonTime, setLessonTime] = useState('10:00');
  const [vehicle, setVehicle] = useState('VW Golf VII');

  const scopedLessons = useMemo(() => {
    if (isAdmin) return state.lessons;
    const id = currentInstructor?.instructorId ?? -1;
    return state.lessons.filter((l) => l.instructorId === id);
  }, [state.lessons, isAdmin, currentInstructor]);

  const filtered = useMemo(() => {
    const q = globalSearch.trim().toLowerCase();
    return scopedLessons.filter((l) => {
      if (typeFilter !== 'ALL' && l.lessonType !== typeFilter) return false;
      if (statusFilter !== 'ALL' && l.lessonStatus !== statusFilter) return false;
      if (!q) return true;
      const cand = state.candidates.find((c) => c.candidateId === l.candidateId);
      const name = cand ? `${cand.firstName} ${cand.lastName}`.toLowerCase() : '';
      return name.includes(q) || (l.vehicle ?? '').toLowerCase().includes(q);
    });
  }, [scopedLessons, typeFilter, statusFilter, globalSearch, state.candidates]);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    const cand = state.candidates.find((c) => c.candidateId === candidateId);
    const instId = currentInstructor?.instructorId ?? cand?.instructorId ?? 1;
    const catId = cand?.categories[0]?.categoryId ?? 2;
    addLesson({
      candidateId,
      instructorId: instId,
      categoryId: catId,
      lessonDate: `${lessonDate}T${lessonTime}:00`,
      lessonType,
      lessonStatus,
      vehicle,
    });
    setDrawerOpen(false);
  };

  const title =
    mode === 'schedule' ? 'Raspored časova' : mode === 'log' ? 'Evidencija časova' : 'Časovi obuke';

  return (
    <div className="module-body">
      <div className="module-topbar">
        <h2 className="page-heading">{title}</h2>
        <span className="count-badge">{filtered.length} termina</span>
        <div style={{ flex: 1 }} />
        <button type="button" className="action-button action-primary" onClick={() => setDrawerOpen(true)}>
          ＋ Novi čas
        </button>
      </div>

      <div className="filter-card">
        <div className="filter-group">
          <label className="filter-label">Tip časa</label>
          <select className="filter-select" value={typeFilter} onChange={(e) => setTypeFilter(e.target.value as 'ALL' | LessonType)}>
            <option value="ALL">Svi tipovi</option>
            <option value="THEORY">Teorija</option>
            <option value="PRACTICAL">Vožnja</option>
          </select>
        </div>
        <div className="filter-group">
          <label className="filter-label">Status</label>
          <select className="filter-select" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value as 'ALL' | LessonStatus)}>
            <option value="ALL">Svi statusi</option>
            <option value="SCHEDULED">Zakazan</option>
            <option value="COMPLETED">Održan</option>
            <option value="CANCELLED">Otkazan</option>
          </select>
        </div>
      </div>

      <div className="table-card">
        <table className="data-table">
          <thead>
            <tr>
              <th>Datum i vrijeme</th>
              <th>Kandidat</th>
              <th>Instruktor</th>
              <th>Tip časa</th>
              <th>Vozilo / Učionica</th>
              <th>Status</th>
              <th>Akcije</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((l) => {
              const cand = state.candidates.find((c) => c.candidateId === l.candidateId);
              const inst = state.instructors.find((i) => i.instructorId === l.instructorId);
              return (
                <tr key={l.lessonId}>
                  <td>
                    <div className="cell-name">{formatDateOnly(l.lessonDate)}</div>
                    <div className="cell-muted">{formatTimeOnly(l.lessonDate)}</div>
                  </td>
                  <td className="cell-name">{cand ? `${cand.firstName} ${cand.lastName}` : `#${l.candidateId}`}</td>
                  <td>{inst ? `${inst.firstName} ${inst.lastName}` : '—'}</td>
                  <td>
                    <span className={`pill ${l.lessonType === 'THEORY' ? 'pill-purple' : 'pill-blue'}`}>
                      {l.lessonType === 'THEORY' ? 'Teorija' : 'Vožnja'}
                    </span>
                  </td>
                  <td>{l.vehicle ?? '—'}</td>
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
                      {l.lessonStatus === 'COMPLETED' ? 'Održan' : l.lessonStatus === 'CANCELLED' ? 'Otkazan' : 'Zakazan'}
                    </span>
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: 6 }}>
                      {l.lessonStatus === 'SCHEDULED' && (
                        <button
                          type="button"
                          className="row-icon-button"
                          onClick={() => updateLesson({ ...l, lessonStatus: 'COMPLETED' })}
                        >
                          Završi
                        </button>
                      )}
                      {isAdmin && (
                        <button
                          type="button"
                          className="row-icon-button row-icon-danger"
                          onClick={() => deleteLesson(l.lessonId)}
                        >
                          Obriši
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {drawerOpen && (
        <div className="drawer-overlay" onClick={() => setDrawerOpen(false)}>
          <div className="drawer-card" onClick={(e) => e.stopPropagation()}>
            <div className="drawer-header-gradient">
              <div style={{ fontSize: 16, fontWeight: 700 }}>Evidentiraj / Zakaži čas</div>
              <div style={{ flex: 1 }} />
              <button type="button" className="secondary-button" style={{ padding: '6px 10px' }} onClick={() => setDrawerOpen(false)}>
                ✕
              </button>
            </div>
            <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', flex: 1 }}>
              <div className="drawer-form-body">
                <div className="filter-group">
                  <label className="filter-label">Kandidat</label>
                  <select className="filter-select" value={candidateId} onChange={(e) => setCandidateId(Number(e.target.value))}>
                    {state.candidates
                      .filter((c) => isAdmin || c.instructorId === currentInstructor?.instructorId)
                      .map((c) => (
                        <option key={c.candidateId} value={c.candidateId}>
                          {c.firstName} {c.lastName}
                        </option>
                      ))}
                  </select>
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">Datum</label>
                    <input type="date" className="filter-input" value={lessonDate} onChange={(e) => setLessonDate(e.target.value)} />
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Vrijeme</label>
                    <input type="time" className="filter-input" value={lessonTime} onChange={(e) => setLessonTime(e.target.value)} />
                  </div>
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">Tip časa</label>
                    <select className="filter-select" value={lessonType} onChange={(e) => setLessonType(e.target.value as LessonType)}>
                      <option value="PRACTICAL">Vožnja</option>
                      <option value="THEORY">Teorija</option>
                    </select>
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Status</label>
                    <select className="filter-select" value={lessonStatus} onChange={(e) => setLessonStatus(e.target.value as LessonStatus)}>
                      <option value="SCHEDULED">Zakazan</option>
                      <option value="COMPLETED">Održan</option>
                    </select>
                  </div>
                </div>
                <div className="filter-group">
                  <label className="filter-label">Vozilo / Učionica</label>
                  <input className="filter-input" value={vehicle} onChange={(e) => setVehicle(e.target.value)} />
                </div>
              </div>
              <div className="drawer-footer">
                <button type="button" className="secondary-button" onClick={() => setDrawerOpen(false)}>
                  Otkaži
                </button>
                <button type="submit" className="primary-button">
                  Sačuvaj čas
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
