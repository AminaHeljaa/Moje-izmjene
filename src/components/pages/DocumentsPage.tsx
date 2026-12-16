import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { CandidateDocument } from '../../types/models';
import { formatDateOnly, getInitials } from '../../utils/formatters';

interface DocumentsPageProps {
  globalSearch: string;
}

export const DocumentsPage: React.FC<DocumentsPageProps> = ({ globalSearch }) => {
  const { state, currentUser, currentInstructor, saveCandidateDocuments } = useDriveDesk();
  const isAdmin = currentUser?.roleName === 'ADMIN';

  const scopedCandidates = useMemo(() => {
    const q = globalSearch.trim().toLowerCase();
    const base = isAdmin
      ? state.candidates
      : state.candidates.filter((c) => c.instructorId === currentInstructor?.instructorId);
    if (!q) return base;
    return base.filter((c) => `${c.firstName} ${c.lastName}`.toLowerCase().includes(q));
  }, [state.candidates, isAdmin, currentInstructor, globalSearch]);

  const [selectedCandidateId, setSelectedCandidateId] = useState<number>(
    scopedCandidates[0]?.candidateId ?? state.candidates[0]?.candidateId ?? 1
  );
  const [savedNotice, setSavedNotice] = useState<string | null>(null);

  const selectedCandidate =
    scopedCandidates.find((c) => c.candidateId === selectedCandidateId) ?? scopedCandidates[0] ?? null;

  const docsForSelected = useMemo(() => {
    if (!selectedCandidate) return [];
    return state.documentTypes.map((dt) => {
      const existing = state.candidateDocuments.find(
        (d) => d.candidateId === selectedCandidate.candidateId && d.documentTypeId === dt.documentTypeId
      );
      return {
        dt,
        status: existing?.status ?? 'MISSING',
        submissionDate: existing?.submissionDate ?? null,
      };
    });
  }, [selectedCandidate, state.documentTypes, state.candidateDocuments]);

  const toggleDoc = (docTypeId: number) => {
    if (!selectedCandidate) return;
    const updated: Pick<CandidateDocument, 'documentTypeId' | 'status' | 'submissionDate'>[] = docsForSelected.map((row) => {
      if (row.dt.documentTypeId !== docTypeId) {
        return {
          documentTypeId: row.dt.documentTypeId,
          status: row.status,
          submissionDate: row.submissionDate,
        };
      }
      const nextStatus = row.status === 'SUBMITTED' ? 'MISSING' : 'SUBMITTED';
      return {
        documentTypeId: row.dt.documentTypeId,
        status: nextStatus,
        submissionDate: nextStatus === 'SUBMITTED' ? new Date().toISOString().slice(0, 10) : null,
      };
    });
    saveCandidateDocuments(selectedCandidate.candidateId, updated);
    setSavedNotice('Dokumentacija sačuvana.');
    setTimeout(() => setSavedNotice(null), 2000);
  };

  return (
    <div className="module-body">
      <div className="module-topbar">
        <h2 className="page-heading">Dokumentacija kandidata</h2>
        {savedNotice && <span className="pill pill-green">{savedNotice}</span>}
      </div>

      <div className="docs-split-grid">
        <div className="side-card">
          <div style={{ fontWeight: 700, fontSize: 13 }}>Kandidati ({scopedCandidates.length})</div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6, maxHeight: 500, overflowY: 'auto' }}>
            {scopedCandidates.map((cand) => {
              const submitted = state.candidateDocuments.filter(
                (d) => d.candidateId === cand.candidateId && d.status === 'SUBMITTED'
              ).length;
              const active = selectedCandidate?.candidateId === cand.candidateId;
              return (
                <div
                  key={cand.candidateId}
                  className={`candidate-list-item ${active ? 'selected' : ''}`}
                  onClick={() => setSelectedCandidateId(cand.candidateId)}
                >
                  <div className={`avatar-circle avatar-grad-${cand.candidateId % 6}`}>
                    {getInitials(cand.firstName, cand.lastName)}
                  </div>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div className="cell-name">
                      {cand.firstName} {cand.lastName}
                    </div>
                    <div className="cell-muted">
                      {submitted}/{state.documentTypes.length} dokumenata
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        <div className="side-card">
          {!selectedCandidate ? (
            <div style={{ color: '#8a8da0', padding: 20 }}>Odaberite kandidata sa lijeve strane.</div>
          ) : (
            <>
              <div className="panel-header">
                <div>
                  <h3 className="panel-title">
                    {selectedCandidate.firstName} {selectedCandidate.lastName}
                  </h3>
                  <span className="panel-subtitle">JMBG: {selectedCandidate.jmbg}</span>
                </div>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                {docsForSelected.map(({ dt, status, submissionDate }) => (
                  <div key={dt.documentTypeId} className="doc-row">
                    <div style={{ flex: 1 }}>
                      <div className="cell-name">{dt.documentName}</div>
                      <div className="cell-muted">
                        {dt.requirementLabel}
                        {submissionDate ? ` • Predato ${formatDateOnly(submissionDate)}` : ''}
                      </div>
                    </div>
                    <span className={`pill ${status === 'SUBMITTED' ? 'pill-green' : 'pill-orange'}`}>
                      {status === 'SUBMITTED' ? 'Predato' : 'Nedostaje'}
                    </span>
                    <button type="button" className="row-icon-button" onClick={() => toggleDoc(dt.documentTypeId)}>
                      {status === 'SUBMITTED' ? 'Označi kao fali' : 'Označi predato'}
                    </button>
                  </div>
                ))}
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
};
