import React, { useState } from 'react';
import { useDriveDesk } from '../../store/DriveDeskContext';

export const SettingsPage: React.FC = () => {
  const { state, currentUser, updateSettings, updateCurrentUserProfile, resetToSeed } = useDriveDesk();
  const [schoolName, setSchoolName] = useState(state.settings.schoolName);
  const [address, setAddress] = useState(state.settings.address);
  const [phone, setPhone] = useState(state.settings.phone);
  const [displayName, setDisplayName] = useState(currentUser?.displayName ?? '');
  const [email, setEmail] = useState(currentUser?.email ?? '');
  const [savedMsg, setSavedMsg] = useState<string | null>(null);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    updateSettings({ schoolName, address, phone });
    if (currentUser) {
      updateCurrentUserProfile(displayName, currentUser.username, email);
    }
    setSavedMsg('Postavke uspješno sačuvane.');
    setTimeout(() => setSavedMsg(null), 2500);
  };

  return (
    <div className="module-body">
      <div className="module-topbar">
        <h2 className="page-heading">Postavke sistema</h2>
        {savedMsg && <span className="pill pill-green">{savedMsg}</span>}
      </div>

      <form onSubmit={handleSave}>
        <div className="options-card">
          <div className="option-row">
            <div>
              <div className="cell-name">Naziv autoškole</div>
              <div className="cell-muted">Prikazuje se na izvještajima i u zaglavlju</div>
            </div>
            <input className="filter-input" style={{ width: 280 }} value={schoolName} onChange={(e) => setSchoolName(e.target.value)} />
          </div>
          <div className="option-row">
            <div>
              <div className="cell-name">Adresa sjedišta</div>
            </div>
            <input className="filter-input" style={{ width: 280 }} value={address} onChange={(e) => setAddress(e.target.value)} />
          </div>
          <div className="option-row">
            <div>
              <div className="cell-name">Kontakt telefon</div>
            </div>
            <input className="filter-input" style={{ width: 280 }} value={phone} onChange={(e) => setPhone(e.target.value)} />
          </div>
          <div className="option-row">
            <div>
              <div className="cell-name">Ime i prezime profila</div>
            </div>
            <input className="filter-input" style={{ width: 280 }} value={displayName} onChange={(e) => setDisplayName(e.target.value)} />
          </div>
          <div className="option-row">
            <div>
              <div className="cell-name">E-mail profila</div>
            </div>
            <input className="filter-input" style={{ width: 280 }} value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
        </div>

        <div style={{ display: 'flex', gap: 10, justifyContent: 'space-between' }}>
          <button type="button" className="secondary-button" onClick={resetToSeed}>
            Resetuj demo podatke
          </button>
          <button type="submit" className="primary-button">
            Sačuvaj postavke
          </button>
        </div>
      </form>
    </div>
  );
};
