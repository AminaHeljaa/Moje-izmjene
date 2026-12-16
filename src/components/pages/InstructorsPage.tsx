import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { Instructor } from '../../types/models';
import { getInitials } from '../../utils/formatters';

interface InstructorsPageProps {
  globalSearch: string;
}

export const InstructorsPage: React.FC<InstructorsPageProps> = ({ globalSearch }) => {
  const { state, addInstructor, updateInstructor, deleteInstructor } = useDriveDesk();
  const [search, setSearch] = useState('');
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [editing, setEditing] = useState<Instructor | null>(null);
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [vehicle, setVehicle] = useState('');
  const [categories, setCategories] = useState<string[]>(['B']);
  const [active, setActive] = useState(true);

  const filtered = useMemo(() => {
    const q = (search || globalSearch).trim().toLowerCase();
    if (!q) return state.instructors;
    return state.instructors.filter(
      (i) =>
        `${i.firstName} ${i.lastName}`.toLowerCase().includes(q) ||
        i.vehicle.toLowerCase().includes(q) ||
        i.email.toLowerCase().includes(q)
    );
  }, [state.instructors, search, globalSearch]);

  const openNew = () => {
    setEditing(null);
    setFirstName('');
    setLastName('');
    setPhone('');
    setEmail('');
    setVehicle('');
    setCategories(['B']);
    setActive(true);
    setDrawerOpen(true);
  };

  const openEdit = (inst: Instructor) => {
    setEditing(inst);
    setFirstName(inst.firstName);
    setLastName(inst.lastName);
    setPhone(inst.phone);
    setEmail(inst.email);
    setVehicle(inst.vehicle);
    setCategories(inst.categories);
    setActive(inst.active);
    setDrawerOpen(true);
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!firstName.trim() || !lastName.trim()) return;
    if (editing) {
      updateInstructor({
        ...editing,
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        phone: phone.trim(),
        email: email.trim(),
        vehicle: vehicle.trim(),
        categories,
        active,
      });
    } else {
      addInstructor({
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        phone: phone.trim(),
        email: email.trim(),
        vehicle: vehicle.trim() || 'VW Golf',
        categories,
        active,
      });
    }
    setDrawerOpen(false);
  };

  return (
    <div className="module-body">
      <div className="module-topbar">
        <h2 className="page-heading">Instruktori</h2>
        <span className="count-badge">{filtered.length} instruktora</span>
        <div style={{ flex: 1 }} />
        <button type="button" className="action-button action-primary" onClick={openNew}>
          ＋ Novi instruktor
        </button>
      </div>

      <div className="filter-card">
        <div className="filter-group" style={{ flex: 1 }}>
          <label className="filter-label">Pretraga instruktora</label>
          <input
            className="filter-input"
            placeholder="Ime, vozilo, e-mail..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>

      <div className="table-card">
        <table className="data-table">
          <thead>
            <tr>
              <th>Instruktor</th>
              <th>Kontakt</th>
              <th>Kategorije</th>
              <th>Vozilo</th>
              <th>Kandidata</th>
              <th>Status</th>
              <th>Akcije</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((inst) => {
              const candCount = state.candidates.filter((c) => c.instructorId === inst.instructorId).length;
              return (
                <tr key={inst.instructorId}>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                      <div className={`avatar-circle avatar-grad-${inst.instructorId % 6}`}>
                        {getInitials(inst.firstName, inst.lastName)}
                      </div>
                      <div className="cell-name">
                        {inst.firstName} {inst.lastName}
                      </div>
                    </div>
                  </td>
                  <td>
                    <div>{inst.phone}</div>
                    <div className="cell-muted">{inst.email}</div>
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: 4 }}>
                      {inst.categories.map((c) => (
                        <span key={c} className="category-chip">
                          {c}
                        </span>
                      ))}
                    </div>
                  </td>
                  <td>{inst.vehicle}</td>
                  <td>
                    <span className="pill pill-purple">{candCount} kandidata</span>
                  </td>
                  <td>
                    <span className={`pill ${inst.active ? 'pill-green' : 'pill-gray'}`}>
                      {inst.active ? 'Aktivan' : 'Neaktivan'}
                    </span>
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: 6 }}>
                      <button type="button" className="row-icon-button" onClick={() => openEdit(inst)}>
                        Uredi
                      </button>
                      <button
                        type="button"
                        className="row-icon-button row-icon-danger"
                        onClick={() => deleteInstructor(inst.instructorId)}
                      >
                        Obriši
                      </button>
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
              <div style={{ fontSize: 16, fontWeight: 700 }}>{editing ? 'Uredi instruktora' : 'Novi instruktor'}</div>
              <div style={{ flex: 1 }} />
              <button type="button" className="secondary-button" style={{ padding: '6px 10px' }} onClick={() => setDrawerOpen(false)}>
                ✕
              </button>
            </div>
            <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', flex: 1 }}>
              <div className="drawer-form-body">
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <div className="filter-group">
                    <label className="filter-label">Ime</label>
                    <input className="filter-input" value={firstName} onChange={(e) => setFirstName(e.target.value)} required />
                  </div>
                  <div className="filter-group">
                    <label className="filter-label">Prezime</label>
                    <input className="filter-input" value={lastName} onChange={(e) => setLastName(e.target.value)} required />
                  </div>
                </div>
                <div className="filter-group">
                  <label className="filter-label">Telefon</label>
                  <input className="filter-input" value={phone} onChange={(e) => setPhone(e.target.value)} />
                </div>
                <div className="filter-group">
                  <label className="filter-label">E-mail</label>
                  <input className="filter-input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
                </div>
                <div className="filter-group">
                  <label className="filter-label">Vozilo</label>
                  <input className="filter-input" value={vehicle} onChange={(e) => setVehicle(e.target.value)} />
                </div>
                <div className="filter-group">
                  <label className="filter-label">Kategorije</label>
                  <div style={{ display: 'flex', gap: 8 }}>
                    {['A', 'B', 'C', 'D'].map((code) => {
                      const on = categories.includes(code);
                      return (
                        <button
                          key={code}
                          type="button"
                          className={`action-button ${on ? 'action-primary' : ''}`}
                          style={{ height: 32 }}
                          onClick={() =>
                            setCategories((prev) =>
                              prev.includes(code) ? (prev.length > 1 ? prev.filter((x) => x !== code) : prev) : [...prev, code]
                            )
                          }
                        >
                          {code}
                        </button>
                      );
                    })}
                  </div>
                </div>
                <label className="login-checkbox-label">
                  <input type="checkbox" checked={active} onChange={(e) => setActive(e.target.checked)} />
                  <span>Instruktor aktivan</span>
                </label>
              </div>
              <div className="drawer-footer">
                <button type="button" className="secondary-button" onClick={() => setDrawerOpen(false)}>
                  Otkaži
                </button>
                <button type="submit" className="primary-button">
                  Sačuvaj
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
