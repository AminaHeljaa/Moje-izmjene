import React, { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { Exam, ExamResult, ExamType } from '../../types/models';
import { formatDateOnly, formatDateTime, getInitials } from '../../utils/formatters';

interface ExamsPageProps {
  globalSearch: string;
}

function useAnimatedNumber(target: number, duration = 650): number {
  const [val, setVal] = useState(0);
  useEffect(() => {
    let raf = 0;
    const start = performance.now();
    const tick = (now: number) => {
      const progress = Math.min(1, (now - start) / duration);
      const eased = 1 - Math.pow(1 - progress, 3);
      setVal(target * eased);
      if (progress < 1) {
        raf = requestAnimationFrame(tick);
      } else {
        setVal(target);
      }
    };
    raf = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(raf);
  }, [target, duration]);
  return val;
}

const EXAM_TYPE_LABELS: Record<ExamType, string> = {
  THEORY: 'Teorija (Testovi)',
  FIRST_AID: 'Prva pomoć',
  PRACTICAL: 'Vožnja (Praktični dio)',
};

const EXAM_TYPE_BADGES: Record<ExamType, { label: string; cls: string }> = {
  THEORY: { label: 'Teorija', cls: 'exam-type-theory' },
  FIRST_AID: { label: 'Prva pomoć', cls: 'exam-type-first-aid' },
  PRACTICAL: { label: 'Vožnja', cls: 'exam-type-practical' },
};

const EXAM_STATUS_META: Record<ExamResult, { label: string; badgeCls: string }> = {
  SCHEDULED: { label: 'Zakazan', badgeCls: 'status-pending' },
  PASSED: { label: 'Položio', badgeCls: 'status-paid' },
  FAILED: { label: 'Pao', badgeCls: 'status-overdue' },
  POSTPONED: { label: 'Odgođen', badgeCls: 'status-postponed' },
};

const TYPE_SEGMENTS: { id: 'ALL' | ExamType; label: string }[] = [
  { id: 'ALL', label: 'Svi' },
  { id: 'THEORY', label: 'Teorija' },
  { id: 'FIRST_AID', label: 'Prva pomoć' },
  { id: 'PRACTICAL', label: 'Vožnja' },
];

export const ExamsPage: React.FC<ExamsPageProps> = ({ globalSearch }) => {
  const { state, currentUser, currentInstructor, addExam, updateExam, deleteExam } = useDriveDesk();
  const isAdmin = currentUser?.roleName === 'ADMIN';

  // Filters
  const [search, setSearch] = useState('');
  const [typeFilter, setTypeFilter] = useState<'ALL' | ExamType>('ALL');
  const [statusFilter, setStatusFilter] = useState<'ALL' | ExamResult>('ALL');
  const [instructorFilter, setInstructorFilter] = useState<string>('ALL');
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo, setDateTo] = useState('');

  // Segmented indicator geometry
  const segmentedTrackRef = useRef<HTMLDivElement | null>(null);
  const segBtnRefs = useRef<Record<string, HTMLButtonElement | null>>({});
  const [sliderStyle, setSliderStyle] = useState<{ x: number; width: number }>({ x: 4, width: 52 });

  useLayoutEffect(() => {
    const btn = segBtnRefs.current[typeFilter];
    if (btn) {
      setSliderStyle({ x: btn.offsetLeft, width: btn.offsetWidth });
    }
  }, [typeFilter]);

  useEffect(() => {
    const handleResize = () => {
      const btn = segBtnRefs.current[typeFilter];
      if (btn) {
        setSliderStyle({ x: btn.offsetLeft, width: btn.offsetWidth });
      }
    };
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, [typeFilter]);

  // Drawer state
  const [drawerMode, setDrawerMode] = useState<'closed' | 'form' | 'success' | 'details' | 'delete'>('closed');
  const [editingExam, setEditingExam] = useState<Exam | null>(null);
  const [activeExam, setActiveExam] = useState<Exam | null>(null);
  const [highlightedId, setHighlightedId] = useState<number | null>(null);

  // Form fields
  const [formCandidateId, setFormCandidateId] = useState<number>(state.candidates[0]?.candidateId ?? 1);
  const [formCategoryId, setFormCategoryId] = useState<number>(2);
  const [formType, setFormType] = useState<ExamType>('THEORY');
  const [formDate, setFormDate] = useState('2026-12-20');
  const [formTime, setFormTime] = useState('09:30');
  const [formAttempt, setFormAttempt] = useState('1');
  const [formScore, setFormScore] = useState('');
  const [formStatus, setFormStatus] = useState<ExamResult>('SCHEDULED');
  const [formNotes, setFormNotes] = useState('');
  const [formError, setFormError] = useState<string | null>(null);
  const [successInfo, setSuccessInfo] = useState<{ title: string; detail: string }>({ title: '', detail: '' });

  const scopedExams = useMemo(() => {
    if (isAdmin) return state.exams;
    const instId = currentInstructor?.instructorId ?? -1;
    const myCandIds = new Set(state.candidates.filter((c) => c.instructorId === instId).map((c) => c.candidateId));
    return state.exams.filter((e) => myCandIds.has(e.candidateId));
  }, [state.exams, state.candidates, isAdmin, currentInstructor]);

  const enrichedExams = useMemo(() => {
    return scopedExams.map((exam, idx, arr) => {
      const cand = state.candidates.find((c) => c.candidateId === exam.candidateId);
      const inst = cand ? state.instructors.find((i) => i.instructorId === cand.instructorId) : undefined;
      const cat = state.categories.find((ct) => ct.categoryId === exam.categoryId);
      const computedAttempt =
        exam.attemptNumber ??
        arr
          .slice(idx)
          .filter(
            (other) =>
              other.candidateId === exam.candidateId &&
              other.categoryId === exam.categoryId &&
              other.examType === exam.examType &&
              other.examDate <= exam.examDate
          ).length;
      return {
        exam,
        candidate: cand,
        instructor: inst,
        categoryCode: cat?.categoryCode ?? 'B',
        attemptNumber: Math.max(1, computedAttempt),
      };
    });
  }, [scopedExams, state.candidates, state.instructors, state.categories]);

  const filtered = useMemo(() => {
    const q = (search || globalSearch).trim().toLowerCase();
    return enrichedExams.filter((item) => {
      const { exam, candidate, categoryCode } = item;
      if (typeFilter !== 'ALL' && exam.examType !== typeFilter) return false;
      if (statusFilter !== 'ALL' && exam.result !== statusFilter) return false;
      if (isAdmin && instructorFilter !== 'ALL' && String(candidate?.instructorId ?? '') !== instructorFilter) {
        return false;
      }
      const examDay = exam.examDate.slice(0, 10);
      if (dateFrom && examDay < dateFrom) return false;
      if (dateTo && examDay > dateTo) return false;
      if (!q) return true;
      const fullName = candidate ? `${candidate.firstName} ${candidate.lastName}`.toLowerCase() : '';
      const jmbg = candidate?.jmbg.toLowerCase() ?? '';
      const notes = (exam.notes ?? exam.location ?? '').toLowerCase();
      return (
        fullName.includes(q) ||
        jmbg.includes(q) ||
        categoryCode.toLowerCase().includes(q) ||
        notes.includes(q)
      );
    });
  }, [enrichedExams, search, globalSearch, typeFilter, statusFilter, isAdmin, instructorFilter, dateFrom, dateTo]);

  // KPI metrics
  const totalCount = filtered.length;
  const passedCount = filtered.filter((x) => x.exam.result === 'PASSED').length;
  const failedCount = filtered.filter((x) => x.exam.result === 'FAILED').length;
  const scheduledCount = filtered.filter((x) => x.exam.result === 'SCHEDULED').length;
  const postponedCount = filtered.filter((x) => x.exam.result === 'POSTPONED').length;
  const evaluatedCount = passedCount + failedCount;
  const passRate = evaluatedCount > 0 ? (passedCount / evaluatedCount) * 100 : 0;

  const animTotal = Math.round(useAnimatedNumber(totalCount));
  const animPassed = Math.round(useAnimatedNumber(passedCount));
  const animPassRate = useAnimatedNumber(passRate);
  const animScheduled = Math.round(useAnimatedNumber(scheduledCount));
  const animFailed = Math.round(useAnimatedNumber(failedCount));

  const openNewDrawer = () => {
    if (!isAdmin) return;
    const firstCand = state.candidates[0];
    setEditingExam(null);
    setFormCandidateId(firstCand?.candidateId ?? 1);
    setFormCategoryId(firstCand?.categories[0]?.categoryId ?? 2);
    setFormType('THEORY');
    setFormDate('2026-12-20');
    setFormTime('09:30');
    setFormAttempt('1');
    setFormScore('');
    setFormStatus('SCHEDULED');
    setFormNotes('');
    setFormError(null);
    setDrawerMode('form');
  };

  const openEditDrawer = (exam: Exam, attemptNum: number) => {
    if (!isAdmin) return;
    setEditingExam(exam);
    setFormCandidateId(exam.candidateId);
    setFormCategoryId(exam.categoryId);
    setFormType(exam.examType);
    setFormDate(exam.examDate.slice(0, 10));
    setFormTime(exam.examDate.slice(11, 16) || '09:30');
    setFormAttempt(String(attemptNum));
    setFormScore(exam.score !== null ? exam.score.toFixed(2).replace('.', ',') : '');
    setFormStatus(exam.result);
    setFormNotes(exam.notes ?? exam.location ?? '');
    setFormError(null);
    setDrawerMode('form');
  };

  const openDetailsDrawer = (exam: Exam) => {
    setActiveExam(exam);
    setDrawerMode('details');
  };

  const openDeleteDrawer = (exam: Exam) => {
    if (!isAdmin) return;
    setActiveExam(exam);
    setDrawerMode('delete');
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!isAdmin) return;
    if (!formDate) {
      setFormError('Odaberite datum ispita.');
      return;
    }
    if (!/^\d{2}:\d{2}$/.test(formTime)) {
      setFormError('Unesite ispravno vrijeme u formatu HH:mm.');
      return;
    }
    const parsedAttempt = Number(formAttempt);
    if (!Number.isInteger(parsedAttempt) || parsedAttempt < 1 || parsedAttempt > 20) {
      setFormError('Broj pokušaja mora biti cijeli broj između 1 i 20.');
      return;
    }
    let parsedScore: number | null = null;
    if (formScore.trim()) {
      const norm = formScore.trim().replace(',', '.');
      if (!/^\d{1,3}(\.\d{1,2})?$/.test(norm)) {
        setFormError('Bodovi moraju biti broj između 0 i 100 (najviše 2 decimale).');
        return;
      }
      parsedScore = Number(norm);
      if (parsedScore < 0 || parsedScore > 100) {
        setFormError('Bodovi moraju biti između 0 i 100.');
        return;
      }
    }
    if (formNotes.trim().length > 255) {
      setFormError('Napomena može sadržavati najviše 255 znakova.');
      return;
    }

    const cand = state.candidates.find((c) => c.candidateId === formCandidateId);
    const isoDateTime = `${formDate}T${formTime}:00`;
    let savedId: number;

    if (editingExam) {
      updateExam({
        ...editingExam,
        candidateId: formCandidateId,
        categoryId: formCategoryId,
        examType: formType,
        examDate: isoDateTime,
        result: formStatus,
        score: parsedScore,
        attemptNumber: parsedAttempt,
        notes: formNotes.trim(),
      });
      savedId = editingExam.examId;
    } else {
      const created = addExam({
        candidateId: formCandidateId,
        categoryId: formCategoryId,
        examType: formType,
        examDate: isoDateTime,
        result: formStatus,
        score: parsedScore,
        attemptNumber: parsedAttempt,
        notes: formNotes.trim(),
      });
      savedId = created.examId;
    }

    setSuccessInfo({
      title: editingExam ? 'Ispit uspješno ažuriran' : 'Ispit uspješno zakazan',
      detail: `${cand ? `${cand.firstName} ${cand.lastName}` : 'Kandidat'} · ${EXAM_TYPE_LABELS[formType]} (${EXAM_STATUS_META[formStatus].label})`,
    });
    setDrawerMode('success');
    setTimeout(() => {
      setDrawerMode('closed');
      setHighlightedId(savedId);
      setTimeout(() => setHighlightedId(null), 1600);
    }, 1250);
  };

  const confirmDelete = () => {
    if (isAdmin && activeExam) {
      deleteExam(activeExam.examId);
    }
    setDrawerMode('closed');
  };

  const activeDetailsEnriched = activeExam
    ? enrichedExams.find((x) => x.exam.examId === activeExam.examId)
    : undefined;

  return (
    <div className="payments-body">
      {/* EXECUTIVE HERO HEADER BANNER */}
      <div className="hero-banner exec-stagger-0">
        <div className="hero-decor-1" />
        <div className="hero-decor-2" />
        <div className="hero-decor-3" />
        <div className="hero-icon-emblem">
          <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M9 11l3 3L22 4" />
            <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11" />
          </svg>
        </div>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <h2 className="hero-title">Ispiti i polaganja</h2>
            <span className={`hero-role-chip ${isAdmin ? '' : 'role-chip-instructor'}`}>
              {isAdmin ? 'ADMIN' : 'INSTRUKTOR'}
            </span>
          </div>
          <p className="hero-subtitle">
            {isAdmin
              ? 'Upravljanje ispitnim rokovima, rezultatima i prolaznošću kandidata'
              : 'Pregled ispita i rezultata za Vaše dodijeljene kandidate'}
          </p>
        </div>
        <div style={{ flex: 1 }} />
        {isAdmin && (
          <button type="button" className="hero-cta-button" onClick={openNewDrawer}>
            ＋ Zakaži ispit
          </button>
        )}
      </div>

      {/* 4 EXECUTIVE ELEVATED KPI CARDS */}
      <div className="kpi-grid-4">
        <div className="exec-kpi-card exec-accent-indigo exec-stagger-1">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">UKUPNO ISPITA</span>
            <div className="exec-kpi-icon-well exec-well-indigo">
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                <polyline points="14 2 14 8 20 8" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">{animTotal}</div>
          <div className="exec-kpi-footer">
            <span className="exec-meta-text">
              {filtered.filter((x) => x.exam.examType === 'THEORY').length} teorija ·{' '}
              {filtered.filter((x) => x.exam.examType === 'PRACTICAL').length} vožnja
            </span>
          </div>
        </div>

        <div className="exec-kpi-card exec-accent-emerald exec-stagger-2">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">POLOŽENO &amp; PROLAZNOST</span>
            <div className="exec-kpi-icon-well exec-well-emerald">
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.3" strokeLinecap="round" strokeLinejoin="round">
                <polyline points="20 6 9 17 4 12" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">
            {animPassed}{' '}
            <span className="exec-kpi-subvalue">({animPassRate.toFixed(1).replace('.', ',')}%)</span>
          </div>
          <div className="exec-kpi-footer">
            <span className="exec-meta-text">
              {evaluatedCount > 0 ? `Od ${evaluatedCount} ocijenjenih ispita` : 'Nema ocijenjenih ispita'}
            </span>
          </div>
        </div>

        <div className="exec-kpi-card exec-accent-amber exec-stagger-3">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">ZAKAZANO (NADOLAZEĆI)</span>
            <div className="exec-kpi-icon-well exec-well-amber">
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <rect x="3" y="4" width="18" height="18" rx="2" />
                <line x1="16" y1="2" x2="16" y2="6" />
                <line x1="8" y1="2" x2="8" y2="6" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">{animScheduled}</div>
          <div className="exec-kpi-footer">
            <span className="exec-meta-text">Aktivni predstojeći rokovi</span>
          </div>
        </div>

        <div className="exec-kpi-card exec-accent-rose exec-stagger-4">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">PALO / NA PONAVLJANJU</span>
            <div className="exec-kpi-icon-well exec-well-rose">
              <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                <circle cx="12" cy="12" r="10" />
                <line x1="15" y1="9" x2="9" y2="15" />
                <line x1="9" y1="9" x2="15" y2="15" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">{animFailed}</div>
          <div className="exec-kpi-footer">
            <span className="exec-meta-text">
              {postponedCount > 0 ? `${postponedCount} odgođenih termina` : 'Kandidati za ponovni izlazak'}
            </span>
          </div>
        </div>
      </div>

      {/* INTERACTIVE SEGMENTED FILTER BAR */}
      <div className="filter-card exec-filter-bar exec-stagger-5">
        <div className="exec-filter-top-row">
          <div className="segmented-control" ref={segmentedTrackRef} role="tablist" aria-label="Filter po tipu ispita">
            <div
              className="segmented-slider"
              style={{
                transform: `translateX(${sliderStyle.x}px)`,
                width: `${sliderStyle.width}px`,
              }}
            />
            {TYPE_SEGMENTS.map((seg) => (
              <button
                key={seg.id}
                ref={(el) => {
                  segBtnRefs.current[seg.id] = el;
                }}
                type="button"
                role="tab"
                aria-selected={typeFilter === seg.id}
                className={`segmented-btn ${typeFilter === seg.id ? 'segmented-btn-active' : ''}`}
                onClick={() => setTypeFilter(seg.id)}
              >
                {seg.label}
              </button>
            ))}
          </div>

          <div style={{ flex: 1 }} />

          <span className="exec-result-counter">
            Prikazano <strong>{filtered.length}</strong> od {scopedExams.length} ispita
          </span>
        </div>

        <div className="exec-filter-controls-row">
          <div className="filter-group" style={{ flex: 1, minWidth: 210 }}>
            <label className="filter-label">Pretraga</label>
            <input
              className="filter-input"
              placeholder="Ime kandidata, JMBG, napomena..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>

          <div className="filter-group">
            <label className="filter-label">Status ispita</label>
            <select
              className="filter-select"
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value as 'ALL' | ExamResult)}
            >
              <option value="ALL">Svi statusi</option>
              <option value="SCHEDULED">Zakazan</option>
              <option value="PASSED">Položio</option>
              <option value="FAILED">Pao</option>
              <option value="POSTPONED">Odgođen</option>
            </select>
          </div>

          {isAdmin && (
            <div className="filter-group">
              <label className="filter-label">Instruktor</label>
              <select
                className="filter-select"
                value={instructorFilter}
                onChange={(e) => setInstructorFilter(e.target.value)}
              >
                <option value="ALL">Svi instruktori</option>
                {state.instructors.map((inst) => (
                  <option key={inst.instructorId} value={String(inst.instructorId)}>
                    {inst.firstName} {inst.lastName}
                  </option>
                ))}
              </select>
            </div>
          )}

          <div className="filter-group">
            <label className="filter-label">Od</label>
            <input type="date" className="filter-input" value={dateFrom} onChange={(e) => setDateFrom(e.target.value)} />
          </div>

          <div className="filter-group">
            <label className="filter-label">Do</label>
            <input type="date" className="filter-input" value={dateTo} onChange={(e) => setDateTo(e.target.value)} />
          </div>

          <button
            type="button"
            className="clear-button"
            onClick={() => {
              setSearch('');
              setTypeFilter('ALL');
              setStatusFilter('ALL');
              setInstructorFilter('ALL');
              setDateFrom('');
              setDateTo('');
            }}
          >
            Poništi filtere
          </button>
        </div>
      </div>

      {/* EXAMS TABLE */}
      <div className="table-card exec-table-card exec-stagger-6">
        <div style={{ overflowX: 'auto' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Kandidat</th>
                {isAdmin && <th>Instruktor</th>}
                <th>Tip ispita</th>
                <th>Datum i vrijeme</th>
                <th>Pokušaj</th>
                <th>Bodovi</th>
                <th>Status</th>
                <th>Akcije</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={isAdmin ? 8 : 7} style={{ textAlign: 'center', padding: 36, color: '#64748b' }}>
                    Nema evidentiranih ispita za odabrane kriterije.
                  </td>
                </tr>
              ) : (
                filtered.map(({ exam, candidate, instructor, categoryCode, attemptNumber }, idx) => {
                  const typeMeta = EXAM_TYPE_BADGES[exam.examType] ?? EXAM_TYPE_BADGES.THEORY;
                  const statusMeta = EXAM_STATUS_META[exam.result] ?? EXAM_STATUS_META.SCHEDULED;
                  const isPulsing = highlightedId === exam.examId;
                  return (
                    <tr
                      key={exam.examId}
                      className={`exam-row-hoverable exec-row-enter ${isPulsing ? 'exam-row-pulse' : ''}`}
                      style={{ animationDelay: `${Math.min(idx, 12) * 40}ms` }}
                    >
                      <td>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                          <div className={`avatar-circle avatar-grad-${exam.candidateId % 6}`}>
                            {getInitials(candidate?.firstName, candidate?.lastName)}
                          </div>
                          <div>
                            <div className="cell-name">
                              {candidate ? `${candidate.firstName} ${candidate.lastName}` : `Kandidat #${exam.candidateId}`}
                            </div>
                            <div className="cell-muted exec-mono">
                              {candidate?.jmbg ?? '—'} · Kat. {categoryCode}
                            </div>
                          </div>
                        </div>
                      </td>
                      {isAdmin && (
                        <td>{instructor ? `${instructor.firstName} ${instructor.lastName}` : '—'}</td>
                      )}
                      <td>
                        <span className={`exam-type-pill ${typeMeta.cls}`}>{typeMeta.label}</span>
                      </td>
                      <td className="exec-mono" style={{ fontWeight: 600 }}>
                        {formatDateTime(exam.examDate)}
                      </td>
                      <td>
                        <span className="exec-meta-text" style={{ fontWeight: 600 }}>{attemptNumber}. pokušaj</span>
                      </td>
                      <td className="exec-mono" style={{ fontWeight: 700, color: '#0f172a' }}>
                        {exam.score !== null ? `${exam.score.toFixed(2).replace('.', ',')}` : '—'}
                      </td>
                      <td>
                        <span className={`status-pill ${statusMeta.badgeCls}`}>{statusMeta.label}</span>
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: 6 }}>
                          <button type="button" className="row-icon-button" onClick={() => openDetailsDrawer(exam)}>
                            Detalji
                          </button>
                          {isAdmin && (
                            <>
                              <button
                                type="button"
                                className="row-icon-button"
                                onClick={() => openEditDrawer(exam, attemptNumber)}
                              >
                                Uredi
                              </button>
                              <button
                                type="button"
                                className="row-icon-button row-icon-danger"
                                onClick={() => openDeleteDrawer(exam)}
                              >
                                Obriši
                              </button>
                            </>
                          )}
                        </div>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* SLIDE-OVER DRAWER */}
      {drawerMode !== 'closed' && (
        <div className="drawer-overlay" onClick={() => setDrawerMode('closed')}>
          <div className="drawer-card" onClick={(e) => e.stopPropagation()}>
            {drawerMode === 'form' && (
              <>
                <div className="drawer-header-gradient">
                  <div>
                    <div style={{ fontSize: 16, fontWeight: 700 }}>
                      {editingExam ? 'Uredi ispit' : 'Zakaži ispit'}
                    </div>
                    <div style={{ fontSize: 12, color: '#c7d2fe' }}>
                      {editingExam
                        ? `Izmjena termina ili rezultata #ISP-${String(editingExam.examId).padStart(5, '0')}`
                        : 'Dodajte novi ispitni rok ili evidentirajte ishod'}
                    </div>
                  </div>
                  <div style={{ flex: 1 }} />
                  <button
                    type="button"
                    className="drawer-close-x"
                    onClick={() => setDrawerMode('closed')}
                    aria-label="Zatvori"
                  >
                    ✕
                  </button>
                </div>

                <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', flex: 1, overflow: 'hidden' }}>
                  <div className="drawer-form-body">
                    {formError && <div className="login-alert login-alert-error">{formError}</div>}

                    <div className="filter-group">
                      <label className="filter-label">Kandidat</label>
                      <select
                        className="filter-select"
                        value={formCandidateId}
                        onChange={(e) => {
                          const id = Number(e.target.value);
                          setFormCandidateId(id);
                          const c = state.candidates.find((x) => x.candidateId === id);
                          if (c?.categories[0]) {
                            setFormCategoryId(c.categories[0].categoryId);
                          }
                        }}
                      >
                        {state.candidates.map((c) => (
                          <option key={c.candidateId} value={c.candidateId}>
                            {c.firstName} {c.lastName} ({c.jmbg})
                          </option>
                        ))}
                      </select>
                    </div>

                    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                      <div className="filter-group">
                        <label className="filter-label">Kategorija</label>
                        <select
                          className="filter-select"
                          value={formCategoryId}
                          onChange={(e) => setFormCategoryId(Number(e.target.value))}
                        >
                          {state.categories.map((cat) => (
                            <option key={cat.categoryId} value={cat.categoryId}>
                              {cat.categoryCode} — {cat.categoryName}
                            </option>
                          ))}
                        </select>
                      </div>
                      <div className="filter-group">
                        <label className="filter-label">Tip ispita</label>
                        <select
                          className="filter-select"
                          value={formType}
                          onChange={(e) => setFormType(e.target.value as ExamType)}
                        >
                          <option value="THEORY">Teorija (Testovi)</option>
                          <option value="FIRST_AID">Prva pomoć</option>
                          <option value="PRACTICAL">Vožnja (Praktični dio)</option>
                        </select>
                      </div>
                    </div>

                    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                      <div className="filter-group">
                        <label className="filter-label">Datum ispita</label>
                        <input
                          type="date"
                          className="filter-input"
                          value={formDate}
                          onChange={(e) => setFormDate(e.target.value)}
                        />
                      </div>
                      <div className="filter-group">
                        <label className="filter-label">Vrijeme (HH:mm)</label>
                        <input
                          type="time"
                          className="filter-input"
                          value={formTime}
                          onChange={(e) => setFormTime(e.target.value)}
                        />
                      </div>
                    </div>

                    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                      <div className="filter-group">
                        <label className="filter-label">Broj pokušaja</label>
                        <input
                          type="number"
                          min={1}
                          max={20}
                          className="filter-input"
                          value={formAttempt}
                          onChange={(e) => setFormAttempt(e.target.value)}
                        />
                      </div>
                      <div className="filter-group">
                        <label className="filter-label">Bodovi (0–100)</label>
                        <input
                          type="text"
                          className="filter-input"
                          placeholder="npr. 92,50"
                          value={formScore}
                          onChange={(e) => setFormScore(e.target.value)}
                        />
                      </div>
                    </div>

                    <div className="filter-group">
                      <label className="filter-label">Status ispita</label>
                      <div className="status-cards-grid-4">
                        {(['SCHEDULED', 'PASSED', 'FAILED', 'POSTPONED'] as ExamResult[]).map((st) => {
                          const active = formStatus === st;
                          return (
                            <button
                              key={st}
                              type="button"
                              className={`status-select-card ${active ? 'status-select-card-active' : ''}`}
                              onClick={() => setFormStatus(st)}
                            >
                              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke={active ? '#4338ca' : '#64748b'} strokeWidth="2.2">
                                {st === 'PASSED' && <polyline points="20 6 9 17 4 12" />}
                                {st === 'FAILED' && (
                                  <>
                                    <line x1="18" y1="6" x2="6" y2="18" />
                                    <line x1="6" y1="6" x2="18" y2="18" />
                                  </>
                                )}
                                {st === 'SCHEDULED' && (
                                  <>
                                    <circle cx="12" cy="12" r="9" />
                                    <polyline points="12 7 12 12 15 14" />
                                  </>
                                )}
                                {st === 'POSTPONED' && (
                                  <>
                                    <rect x="6" y="4" width="4" height="16" />
                                    <rect x="14" y="4" width="4" height="16" />
                                  </>
                                )}
                              </svg>
                              <span style={{ fontSize: 12, fontWeight: 700, color: '#0f172a' }}>
                                {EXAM_STATUS_META[st].label}
                              </span>
                            </button>
                          );
                        })}
                      </div>
                    </div>

                    <div className="filter-group">
                      <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                        <label className="filter-label">Napomena / Lokacija</label>
                        <span className="cell-muted">{formNotes.length} / 255</span>
                      </div>
                      <textarea
                        className="filter-input"
                        style={{ height: 68, padding: '8px 11px', resize: 'vertical' }}
                        maxLength={255}
                        value={formNotes}
                        onChange={(e) => setFormNotes(e.target.value)}
                      />
                    </div>
                  </div>

                  <div className="drawer-footer">
                    <button type="button" className="secondary-button" onClick={() => setDrawerMode('closed')}>
                      Otkaži
                    </button>
                    <button type="submit" className="primary-button">
                      {editingExam ? 'Sačuvaj izmjene' : 'Sačuvaj ispit'}
                    </button>
                  </div>
                </form>
              </>
            )}

            {drawerMode === 'success' && (
              <div style={{ padding: '48px 28px', textAlign: 'center', margin: 'auto' }}>
                <div className="success-ring-wrap">
                  <div className="success-ring-pulse" />
                  <div className="success-check-orb">
                    <svg width="34" height="34" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round">
                      <polyline points="20 6 9 17 4 12" />
                    </svg>
                  </div>
                </div>
                <h3 style={{ margin: '0 0 8px 0', color: '#0f172a', fontSize: 18 }}>{successInfo.title}</h3>
                <p style={{ margin: 0, color: '#64748b', fontSize: 13 }}>{successInfo.detail}</p>
              </div>
            )}

            {drawerMode === 'details' && activeDetailsEnriched && (
              <>
                <div className="drawer-header-gradient">
                  <div>
                    <div style={{ fontSize: 16, fontWeight: 700 }}>
                      Detalji ispita #ISP-{String(activeDetailsEnriched.exam.examId).padStart(5, '0')}
                    </div>
                    <div style={{ fontSize: 12, color: '#cbd5e1' }}>
                      {EXAM_TYPE_LABELS[activeDetailsEnriched.exam.examType]}
                    </div>
                  </div>
                  <div style={{ flex: 1 }} />
                  <button
                    type="button"
                    className="drawer-close-x"
                    onClick={() => setDrawerMode('closed')}
                    aria-label="Zatvori"
                  >
                    ✕
                  </button>
                </div>

                <div className="drawer-form-body">
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span className={`exam-type-pill ${EXAM_TYPE_BADGES[activeDetailsEnriched.exam.examType].cls}`}>
                      {EXAM_TYPE_LABELS[activeDetailsEnriched.exam.examType]}
                    </span>
                    <span className={`status-pill ${EXAM_STATUS_META[activeDetailsEnriched.exam.result].badgeCls}`}>
                      {EXAM_STATUS_META[activeDetailsEnriched.exam.result].label}
                    </span>
                  </div>

                  <div className="exec-detail-block">
                    <div style={{ fontSize: 16, fontWeight: 700, color: '#0f172a' }}>
                      {activeDetailsEnriched.candidate
                        ? `${activeDetailsEnriched.candidate.firstName} ${activeDetailsEnriched.candidate.lastName}`
                        : `Kandidat #${activeDetailsEnriched.exam.candidateId}`}
                    </div>
                    <div className="cell-muted exec-mono">
                      JMBG: {activeDetailsEnriched.candidate?.jmbg ?? '—'} · Kategorija {activeDetailsEnriched.categoryCode}
                    </div>
                    <div style={{ fontSize: 12, color: '#334155', marginTop: 8 }}>
                      <strong>Termin:</strong> {formatDateTime(activeDetailsEnriched.exam.examDate)}
                    </div>
                    <div style={{ fontSize: 12, color: '#334155' }}>
                      <strong>Instruktor:</strong>{' '}
                      {activeDetailsEnriched.instructor
                        ? `${activeDetailsEnriched.instructor.firstName} ${activeDetailsEnriched.instructor.lastName}`
                        : '—'}
                    </div>
                    <div style={{ fontSize: 12, color: '#334155' }}>
                      <strong>Pokušaj:</strong> {activeDetailsEnriched.attemptNumber}. pokušaj
                    </div>
                  </div>

                  <div className="exec-detail-block">
                    <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 12, fontWeight: 700, color: '#0f172a' }}>
                      <span>Rezultat (bodovi)</span>
                      <span className="exec-mono">
                        {activeDetailsEnriched.exam.score !== null
                          ? `${activeDetailsEnriched.exam.score.toFixed(2).replace('.', ',')} / 100`
                          : 'Nije ocijenjeno'}
                      </span>
                    </div>
                    <div className="progress-track">
                      <div
                        className="progress-fill"
                        style={{
                          width: `${
                            activeDetailsEnriched.exam.score !== null
                              ? Math.min(100, Math.max(0, activeDetailsEnriched.exam.score))
                              : 0
                          }%`,
                        }}
                      />
                    </div>
                    <div style={{ fontSize: 12, color: '#64748b', marginTop: 6 }}>
                      {activeDetailsEnriched.exam.notes ||
                        activeDetailsEnriched.exam.location ||
                        'Nema dodatne napomene'}
                    </div>
                  </div>
                </div>

                <div className="drawer-footer">
                  <button type="button" className="secondary-button" onClick={() => setDrawerMode('closed')}>
                    Zatvori
                  </button>
                  {isAdmin && (
                    <button
                      type="button"
                      className="primary-button"
                      onClick={() => openEditDrawer(activeDetailsEnriched.exam, activeDetailsEnriched.attemptNumber)}
                    >
                      Uredi ispit
                    </button>
                  )}
                </div>
              </>
            )}

            {drawerMode === 'delete' && activeExam && (
              <>
                <div className="drawer-header-gradient" style={{ background: 'linear-gradient(135deg, #7f1d1d, #be123c)' }}>
                  <div style={{ fontSize: 16, fontWeight: 700 }}>Potvrda brisanja ispita</div>
                  <div style={{ flex: 1 }} />
                  <button
                    type="button"
                    className="drawer-close-x"
                    onClick={() => setDrawerMode('closed')}
                    aria-label="Zatvori"
                  >
                    ✕
                  </button>
                </div>
                <div className="drawer-form-body">
                  <p style={{ margin: 0, fontSize: 13, color: '#334155' }}>
                    Da li ste sigurni da želite trajno ukloniti odabrani ispit?
                  </p>
                  <div className="exec-detail-block">
                    <strong style={{ color: '#0f172a' }}>{EXAM_TYPE_LABELS[activeExam.examType]}</strong>
                    <span className="cell-muted">{formatDateOnly(activeExam.examDate)}</span>
                  </div>
                </div>
                <div className="drawer-footer">
                  <button type="button" className="secondary-button" onClick={() => setDrawerMode('closed')}>
                    Otkaži
                  </button>
                  <button type="button" className="danger-button" onClick={confirmDelete}>
                    Trajno obriši
                  </button>
                </div>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
