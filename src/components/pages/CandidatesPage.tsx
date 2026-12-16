import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { Candidate, CandidateCategory, TrainingStatus } from '../../types/models';
import { formatDateOnly, formatMoney, getInitials } from '../../utils/formatters';

interface CandidatesPageProps {
  globalSearch: string;
  instructorOnly?: boolean;
}

export const CandidatesPage: React.FC<CandidatesPageProps> = ({ globalSearch, instructorOnly = false }) => {
  const { state, currentUser, currentInstructor, addCandidate, updateCandidate, deleteCandidate } = useDriveDesk();
  const isAdmin = currentUser?.roleName === 'ADMIN' && !instructorOnly;

  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<'ALL' | TrainingStatus>('ALL');
  const [categoryFilter, setCategoryFilter] = useState<string>('ALL');
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [editing, setEditing] = useState<Candidate | null>(null);
  const [formError, setFormError] = useState<string | null>(null);

  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [jmbg, setJmbg] = useState('');
  const [dateOfBirth, setDateOfBirth] = useState('2004-01-01');
  const [address, setAddress] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [instructorId, setInstructorId] = useState<number>(state.instructors[0]?.instructorId ?? 1);
  const [trainingStatus, setTrainingStatus] = useState<TrainingStatus>('ACTIVE');
  const [totalPrice, setTotalPrice] = useState('1400');
  const [selectedCategories, setSelectedCategories] = useState<string[]>(['B']);

  const scopedCandidates = useMemo(() => {
    if (isAdmin) return state.candidates;
    const id = currentInstructor?.instructorId ?? -1;
    return state.candidates.filter((c) => c.instructorId === id);
  }, [state.candidates, isAdmin, currentInstructor]);

  const filtered = useMemo(() => {
    const q = (search || globalSearch).trim().toLowerCase();
    return scopedCandidates.filter((c) => {
      if (statusFilter !== 'ALL' && c.trainingStatus !== statusFilter) return false;
      if (categoryFilter !== 'ALL' && !c.categories.some((cat) => cat.categoryCode === categoryFilter)) return false;
      if (!q) return true;
      return (
        `${c.firstName} ${c.lastName}`.toLowerCase().includes(q) ||
        c.jmbg.toLowerCase().includes(q) ||
        c.phone.toLowerCase().includes(q) ||
        c.address.toLowerCase().includes(q)
      );
    });
  }, [scopedCandidates, search, globalSearch, statusFilter, categoryFilter]);

  const openNew = () => {
    setEditing(null);
    setFirstName('');
    setLastName('');
    setJmbg('');
    setDateOfBirth('2004-01-01');
    setAddress('');
    setPhone('');
    setEmail('');
    setInstructorId(state.instructors[0]?.instructorId ?? 1);
    setTrainingStatus('ACTIVE');
    setTotalPrice('1400');
    setSelectedCategories(['B']);
    setFormError(null);
    setDrawerOpen(true);
  };

  const openEdit = (c: Candidate) => {
    setEditing(c);
    setFirstName(c.firstName);
    setLastName(c.lastName);
    setJmbg(c.jmbg);
    setDateOfBirth(c.dateOfBirth);
    setAddress(c.address);
    setPhone(c.phone);
    setEmail(c.email);
    setInstructorId(c.instructorId);
    setTrainingStatus(c.trainingStatus);
    setTotalPrice(String(c.totalPrice));
    setSelectedCategories(c.categories.map((cat) => cat.categoryCode));
    setFormError(null);
    setDrawerOpen(true);
  };

  const toggleCategory = (code: string) => {
    setSelectedCategories((prev) =>
      prev.includes(code) ? (prev.length > 1 ? prev.filter((x) => x !== code) : prev) : [...prev, code]
    );
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!firstName.trim() || !lastName.trim()) {
      setFormError('Ime i prezime su obavezni.');
      return;
    }
    if (!/^\d{13}$/.test(jmbg.trim())) {
      setFormError('JMBG mora sadržavati tačno 13 cifara.');
      return;
    }
    const price = Number(totalPrice);
    if (!Number.isFinite(price) || price <= 0) {
      setFormError('Unesite ispravnu cijenu obuke.');
      return;
    }

    const cats: CandidateCategory[] = selectedCategories.map((code) => {
      const catDef = state.categories.find((x) => x.categoryCode === code);
      return {
        categoryId: catDef?.categoryId ?? 2,
        categoryCode: code,
        enrollmentDate: new Date().toISOString().slice(0, 10),
        status: trainingStatus,
      };
    });

    if (editing) {
      updateCandidate({
        ...editing,
        instructorId,
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        jmbg: jmbg.trim(),
        dateOfBirth,
        address: address.trim(),
        phone: phone.trim(),
        email: email.trim(),
        trainingStatus,
        totalPrice: price,
        categories: cats,
      });
    } else {
      addCandidate({
        instructorId,
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        jmbg: jmbg.trim(),
        dateOfBirth,
        address: address.trim(),
        phone: phone.trim(),
        email: email.trim(),
        trainingStatus,
        totalPrice: price,
        categories: cats,
      });
    }
    setDrawerOpen(false);
  };

  return (
    <div className="module-body">
      <div className="module-topbar">
        <h2 className="page-heading">{instructorOnly ? 'Moji kandidati' : 'Kandidati'}</h2>
        <span className="count-badge">{filtered.length} kandidata</span>
        <div style={{ flex: 1 }} />
        {isAdmin && (
          <button type="button" className="action-button action-primary" onClick={openNew}>
            ＋ Novi kandidat
          </button>
        )}
      </div>

      <div className="filter-card">
        <div className="filter-group" style={{ flex: 1, minWidth: 220 }}>
          <label className="filter-label">Pretraga</label>
          <input
            type="text"
            className="filter-input"
            placeholder="Ime, prezime, JMBG, grad..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
        <div className="filter-group">
          <label className="filter-label">Status obuke</label>
          <select
            className="filter-select"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value as 'ALL' | TrainingStatus)}
          >
            <option value="ALL">Svi statusi</option>
            <option value="ACTIVE">Aktivni</option>
            <option value="COMPLETED">Završeni</option>
            <option value="DROPPED">Odustali</option>
          </select>
        </div>
        <div className="filter-group">
          <label className="filter-label">Kategorija</label>
          <select
            className="filter-select"
            value={categoryFilter}
            onChange={(e) => setCategoryFilter(e.target.value)}
          >
            <option value="ALL">Sve kategorije</option>
            {state.categories.map((cat) => (
              <option key={cat.categoryId} value={cat.categoryCode}>
                Kategorija {cat.categoryCode}
              </option>
            ))}
          </select>
        </div>
        <button
          type="button"
          className="clear-button"
          onClick={() => {
            setSearch('');
            setStatusFilter('ALL');
            setCategoryFilter('ALL');
          }}
        >
          Poništi
        </button>
      </div>

      <div className="table-card">
        <div style={{ overflowX: 'auto' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Kandidat</th>
                <th>Kontakt / Adresa</th>
                <th>Kategorije</th>
                <th>Instruktor</th>
                <th>Cijena obuke</th>
                <th>Status</th>
                {isAdmin && <th>Akcije</th>}
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={isAdmin ? 7 : 6} style={{ textAlign: 'center', padding: 28, color: '#8a8da0' }}>
                    Nema kandidata za odabrane filtere.
                  </td>
                </tr>
              ) : (
                filtered.map((c) => {
                  const inst = state.instructors.find((i) => i.instructorId === c.instructorId);
                  const pillClass =
                    c.trainingStatus === 'COMPLETED'
                      ? 'pill-green'
                      : c.trainingStatus === 'DROPPED'
                        ? 'pill-red'
                        : 'pill-blue';
                  const statusText =
                    c.trainingStatus === 'COMPLETED'
                      ? 'Završena obuka'
                      : c.trainingStatus === 'DROPPED'
                        ? 'Odustao'
                        : 'Aktivan';
                  return (
                    <tr key={c.candidateId}>
                      <td>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                          <div className={`avatar-circle avatar-grad-${c.candidateId % 6}`}>
                            {getInitials(c.firstName, c.lastName)}
                          </div>
                          <div>
                            <div className="cell-name">
                              {c.firstName} {c.lastName}
                            </div>
                            <div className="cell-muted">
                              JMBG: {c.jmbg} • {formatDateOnly(c.dateOfBirth)}
                            </div>
                          </div>
                        </div>
                      </td>
                      <td>
                        <div>{c.phone}</div>
                        <div className="cell-muted">{c.address}</div>
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: 4, flexWrap: 'wrap' }}>
                          {c.categories.map((cat) => (
                            <span key={cat.categoryId} className="category-chip">
                              {cat.categoryCode}
                            </span>
                          ))}
                        </div>
                      </td>
                      <td>{inst ? `${inst.firstName} ${inst.lastName}` : '—'}</td>
                      <td style={{ fontWeight: 700 }}>{formatMoney(c.totalPrice)}</td>
                      <td>
                        <span className={`pill ${pillClass}`}>{statusText}</span>
                      </td>
                      {isAdmin && (
                        <td>
                          <div style={{ display: 'flex', gap: 6 }}>
                            <button type="button" className="row-icon-button" onClick={() => openEdit(c)}>
                              Uredi
                            </button>
                            <button
                              type="button"
                              className="row-icon-button row-icon-danger"
                              onClick={() => deleteCandidate(c.candidateId)}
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
                <div style={{ fontSize: 16, fontWeight: 700 }}>{editing ? 'Uredi kandidata' : 'Novi kandidat'}</div>
                <div style={{ fontSize: 12, color: '#c7d2fe' }}>Podaci kandidata i upisana kategorija</div>
              </div>
              <div style={{ flex: 1 }} />
              <button
                type="button"
                className="secondary-button"
                style={{ padding: '6px 10px' }}
                onClick={() => setDrawerOpen(false)}
              >
                ✕
              </button>
            </div>
            <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', flex: 1, overflow: 'hidden' }}>
              <div className="drawer-form-body">
                {formError && <div className="login-alert login-alert-error">{formError}</div>}
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">Ime</label>
                    <input className="filter-input" value={firstName} onChange={(e) => setFirstName(e.target.value)} />
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Prezime</label>
                    <input className="filter-input" value={lastName} onChange={(e) => setLastName(e.target.value)} />
                  </div>
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">JMBG</label>
                    <input className="filter-input" value={jmbg} onChange={(e) => setJmbg(e.target.value)} maxLength={13} />
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Datum rođenja</label>
                    <input type="date" className="filter-input" value={dateOfBirth} onChange={(e) => setDateOfBirth(e.target.value)} />
                  </div>
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">Telefon</label>
                    <input className="filter-input" value={phone} onChange={(e) => setPhone(e.target.value)} />
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Adresa</label>
                    <input className="filter-input" value={address} onChange={(e) => setAddress(e.target.value)} />
                  </div>
                </div>
                <div className="filter-group">
                  <label className="filter-label">E-mail</label>
                  <input type="email" className="filter-input" value={email} onChange={(e) => setEmail(e.target.value)} />
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">Instruktor</label>
                    <select
                      className="filter-select"
                      value={instructorId}
                      onChange={(e) => setInstructorId(Number(e.target.value))}
                    >
                      {state.instructors.map((inst) => (
                        <option key={inst.instructorId} value={inst.instructorId}>
                          {inst.firstName} {inst.lastName}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Cijena obuke (KM)</label>
                    <input className="filter-input" type="number" value={totalPrice} onChange={(e) => setTotalPrice(e.target.value)} />
                  </div>
                </div>
                <div className="filter-group">
                  <label className="filter-label">Status obuke</label>
                  <select
                    className="filter-select"
                    value={trainingStatus}
                    onChange={(e) => setTrainingStatus(e.target.value as TrainingStatus)}
                  >
                    <option value="ACTIVE">Aktivan</option>
                    <option value="COMPLETED">Završena obuka</option>
                    <option value="DROPPED">Odustao</option>
                  </select>
                </div>
                <div className="filter-group">
                  <label className="filter-label">Kategorije</label>
                  <div style={{ display: 'flex', gap: 8 }}>
                    {state.categories.map((cat) => {
                      const active = selectedCategories.includes(cat.categoryCode);
                      return (
                        <button
                          key={cat.categoryId}
                          type="button"
                          className={`action-button ${active ? 'action-primary' : ''}`}
                          style={{ height: 32, padding: '0 12px' }}
                          onClick={() => toggleCategory(cat.categoryCode)}
                        >
                          {cat.categoryCode}
                        </button>
                      );
                    })}
                  </div>
                </div>
              </div>
              <div className="drawer-footer">
                <button type="button" className="secondary-button" onClick={() => setDrawerOpen(false)}>
                  Otkaži
                </button>
                <button type="submit" className="primary-button">
                  Sačuvaj kandidata
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
