import React from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { downloadCsv, formatDateTime, formatMoney } from '../../utils/formatters';

export const ReportsPage: React.FC = () => {
  const { state } = useDriveDesk();

  const totalPayments = state.payments.reduce((s, p) => s + p.amount, 0);
  const completedLessons = state.lessons.filter((l) => l.lessonStatus === 'COMPLETED').length;
  const passedExams = state.exams.filter((e) => e.result === 'PASSED').length;
  const evaluatedExams = state.exams.filter((e) => e.result === 'PASSED' || e.result === 'FAILED').length;
  const passRate = evaluatedExams > 0 ? ((passedExams / evaluatedExams) * 100).toFixed(1) : '0.0';

  const exportCandidates = () => {
    downloadCsv(
      'drivedesk-kandidati.csv',
      ['ID', 'Ime', 'Prezime', 'JMBG', 'Status', 'Cijena (KM)'],
      state.candidates.map((c) => [c.candidateId, c.firstName, c.lastName, c.jmbg, c.trainingStatus, c.totalPrice])
    );
  };

  const exportPayments = () => {
    downloadCsv(
      'drivedesk-uplate.csv',
      ['ID', 'Kandidat ID', 'Datum', 'Iznos (KM)', 'Opis'],
      state.payments.map((p) => [p.paymentId, p.candidateId, formatDateTime(p.paymentDate), p.amount, p.description])
    );
  };

  const exportExams = () => {
    downloadCsv(
      'drivedesk-ispiti.csv',
      ['ID', 'Kandidat ID', 'Tip', 'Datum', 'Rezultat', 'Bodovi'],
      state.exams.map((e) => [e.examId, e.candidateId, e.examType, formatDateTime(e.examDate), e.result, e.score ?? ''])
    );
  };

  return (
    <div className="module-body">
      <div className="module-topbar">
        <h2 className="page-heading">Izvještaji i izvoz</h2>
        <div style={{ flex: 1 }} />
        <button type="button" className="action-button" onClick={exportCandidates}>
          Izvezi kandidate (CSV)
        </button>
        <button type="button" className="action-button" onClick={exportPayments}>
          Izvezi uplate (CSV)
        </button>
        <button type="button" className="action-button action-primary" onClick={exportExams}>
          Izvezi ispite (CSV)
        </button>
      </div>

      <div className="summary-cards-row">
        <div className="summary-card">
          <span className="summary-title">Ukupno kandidata</span>
          <span className="summary-value">{state.candidates.length}</span>
        </div>
        <div className="summary-card">
          <span className="summary-title">Održani časovi</span>
          <span className="summary-value value-green">{completedLessons}</span>
        </div>
        <div className="summary-card">
          <span className="summary-title">Prolaznost ispita</span>
          <span className="summary-value">{passRate}%</span>
        </div>
        <div className="summary-card">
          <span className="summary-title">Naplaćeno ukupno</span>
          <span className="summary-value value-green">{formatMoney(totalPayments)}</span>
        </div>
      </div>

      <div className="table-card">
        <div style={{ padding: '14px 18px', borderBottom: '1px solid #eef0f4', fontWeight: 700, fontSize: 13 }}>
          Pregled kandidata po instruktorima
        </div>
        <table className="data-table">
          <thead>
            <tr>
              <th>Instruktor</th>
              <th>Vozilo</th>
              <th>Kandidata</th>
              <th>Održani časovi</th>
              <th>Položeni ispiti</th>
            </tr>
          </thead>
          <tbody>
            {state.instructors.map((inst) => {
              const candIds = new Set(
                state.candidates.filter((c) => c.instructorId === inst.instructorId).map((c) => c.candidateId)
              );
              const lessonCount = state.lessons.filter(
                (l) => l.instructorId === inst.instructorId && l.lessonStatus === 'COMPLETED'
              ).length;
              const passed = state.exams.filter(
                (e) => candIds.has(e.candidateId) && e.result === 'PASSED'
              ).length;
              return (
                <tr key={inst.instructorId}>
                  <td className="cell-name">
                    {inst.firstName} {inst.lastName}
                  </td>
                  <td>{inst.vehicle}</td>
                  <td>{candIds.size}</td>
                  <td>{lessonCount}</td>
                  <td>{passed}</td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
};
