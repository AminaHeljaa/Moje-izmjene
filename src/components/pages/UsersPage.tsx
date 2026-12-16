import React, { useMemo, useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';
import { RoleName } from '../../types/models';

interface UsersPageProps {
  globalSearch: string;
}

export const UsersPage: React.FC<UsersPageProps> = ({ globalSearch }) => {
  const { state, addUser, updateUser, deleteUser } = useDriveDesk();
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [username, setUsername] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('password123');
  const [roleName, setRoleName] = useState<RoleName>('EMPLOYEE');

  const filtered = useMemo(() => {
    const q = globalSearch.trim().toLowerCase();
    if (!q) return state.users;
    return state.users.filter(
      (u) =>
        u.username.toLowerCase().includes(q) ||
        u.displayName.toLowerCase().includes(q) ||
        u.email.toLowerCase().includes(q)
    );
  }, [state.users, globalSearch]);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!username.trim() || !displayName.trim()) return;
    addUser({
      username: username.trim(),
      displayName: displayName.trim(),
      email: email.trim(),
      password: password || 'password123',
      roleName,
      active: true,
    });
    setUsername('');
    setDisplayName('');
    setEmail('');
    setDrawerOpen(false);
  };

  return (
    <div className="module-body">
      <div className="module-topbar">
        <h2 className="page-heading">Korisnici sistema</h2>
        <span className="count-badge">{filtered.length} korisnika</span>
        <div style={{ flex: 1 }} />
        <button type="button" className="action-button action-primary" onClick={() => setDrawerOpen(true)}>
          ＋ Novi korisnik
        </button>
      </div>

      <div className="table-card">
        <table className="data-table">
          <thead>
            <tr>
              <th>Korisnik</th>
              <th>Korisničko ime</th>
              <th>E-mail</th>
              <th>Uloga</th>
              <th>Status</th>
              <th>Akcije</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((u) => (
              <tr key={u.userId}>
                <td className="cell-name">{u.displayName}</td>
                <td>{u.username}</td>
                <td>{u.email}</td>
                <td>
                  <span className={`pill ${u.roleName === 'ADMIN' ? 'pill-purple' : 'pill-blue'}`}>
                    {u.roleName}
                  </span>
                </td>
                <td>
                  <span className={`pill ${u.active ? 'pill-green' : 'pill-red'}`}>
                    {u.active ? 'Aktivan' : 'Deaktiviran'}
                  </span>
                </td>
                <td>
                  <div style={{ display: 'flex', gap: 6 }}>
                    <button
                      type="button"
                      className="row-icon-button"
                      onClick={() => updateUser({ ...u, active: !u.active })}
                    >
                      {u.active ? 'Deaktiviraj' : 'Aktiviraj'}
                    </button>
                    {u.userId !== 1 && (
                      <button
                        type="button"
                        className="row-icon-button row-icon-danger"
                        onClick={() => deleteUser(u.userId)}
                      >
                        Obriši
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {drawerOpen && (
        <div className="drawer-overlay" onClick={() => setDrawerOpen(false)}>
          <div className="drawer-card" onClick={(e) => e.stopPropagation()}>
            <div className="drawer-header-gradient">
              <div style={{ fontSize: 16, fontWeight: 700 }}>Novi korisnički račun</div>
              <div style={{ flex: 1 }} />
              <button type="button" className="secondary-button" style={{ padding: '6px 10px' }} onClick={() => setDrawerOpen(false)}>
                ✕
              </button>
            </div>
            <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', flex: 1 }}>
              <div className="drawer-form-body">
                <div className="filter-group">
                  <label className="filter-label">Ime i prezime</label>
                  <input className="filter-input" value={displayName} onChange={(e) => setDisplayName(e.target.value)} required />
                </div>
                <div className="filter-group">
                  <label className="filter-label">Korisničko ime</label>
                  <input className="filter-input" value={username} onChange={(e) => setUsername(e.target.value)} required />
                </div>
                <div className="filter-group">
                  <label className="filter-label">E-mail</label>
                  <input type="email" className="filter-input" value={email} onChange={(e) => setEmail(e.target.value)} />
                </div>
                <div className="filter-group">
                  <label className="filter-label">Lozinka</label>
                  <input type="password" className="filter-input" value={password} onChange={(e) => setPassword(e.target.value)} />
                </div>
                <div className="filter-group">
                  <label className="filter-label">Uloga</label>
                  <select className="filter-select" value={roleName} onChange={(e) => setRoleName(e.target.value as RoleName)}>
                    <option value="EMPLOYEE">EMPLOYEE (Instruktor)</option>
                    <option value="ADMIN">ADMIN (Administrator)</option>
                  </select>
                </div>
              </div>
              <div className="drawer-footer">
                <button type="button" className="secondary-button" onClick={() => setDrawerOpen(false)}>
                  Otkaži
                </button>
                <button type="submit" className="primary-button">
                  Kreiraj račun
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
