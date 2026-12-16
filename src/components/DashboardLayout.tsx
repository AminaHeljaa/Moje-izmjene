import React, { useState } from 'react';
import { useDriveDesk } from '../store/DriveDeskContext';

export type AdminPage =
  | 'pocetna'
  | 'kandidati'
  | 'instruktori'
  | 'casovi'
  | 'uplate'
  | 'ispiti'
  | 'izvjestaji'
  | 'statistika'
  | 'dokumentacija'
  | 'korisnici'
  | 'postavke';

export type InstructorPage =
  | 'pocetna'
  | 'moji-kandidati'
  | 'raspored-casova'
  | 'evidencija-casova'
  | 'uplate'
  | 'dokumentacija'
  | 'postavke';

export type ActivePage = AdminPage | InstructorPage;

interface NavItem {
  id: ActivePage;
  label: string;
  icon: string;
}

const ADMIN_NAV: NavItem[] = [
  { id: 'pocetna', label: 'Početna', icon: '/images/home.png' },
  { id: 'kandidati', label: 'Kandidati', icon: '/images/candidates.png' },
  { id: 'instruktori', label: 'Instruktori', icon: '/images/instruktori.png' },
  { id: 'casovi', label: 'Časovi', icon: '/images/casovi.png' },
  { id: 'uplate', label: 'Uplate', icon: '/images/uplate.png' },
  { id: 'ispiti', label: 'Ispiti', icon: '/images/ispiti.png' },
  { id: 'izvjestaji', label: 'Izvještaji', icon: '/images/izvještaji.png' },
  { id: 'statistika', label: 'Statistika', icon: '' },
  { id: 'dokumentacija', label: 'Dokumentacija', icon: '/images/dokumentacija.png' },
  { id: 'korisnici', label: 'Korisnici', icon: '/images/korisnici.png' },
  { id: 'postavke', label: 'Postavke', icon: '/images/postavke.png' },
];

const INSTRUCTOR_NAV: NavItem[] = [
  { id: 'pocetna', label: 'Početna', icon: '/images/home.png' },
  { id: 'moji-kandidati', label: 'Moji kandidati', icon: '/images/candidates.png' },
  { id: 'raspored-casova', label: 'Raspored časova', icon: '/images/casovi.png' },
  { id: 'evidencija-casova', label: 'Evidencija časova', icon: '/images/casovi.png' },
  { id: 'uplate', label: 'Uplate', icon: '/images/uplate.png' },
  { id: 'dokumentacija', label: 'Dokumentacija', icon: '/images/dokumentacija.png' },
  { id: 'postavke', label: 'Postavke', icon: '/images/postavke.png' },
];

interface DashboardLayoutProps {
  activePage: ActivePage;
  onSelectPage: (page: ActivePage) => void;
  globalSearch: string;
  onGlobalSearchChange: (q: string) => void;
  children: React.ReactNode;
}

export const DashboardLayout: React.FC<DashboardLayoutProps> = ({
  activePage,
  onSelectPage,
  globalSearch,
  onGlobalSearchChange,
  children,
}) => {
  const { currentUser, currentInstructor, state, logout } = useDriveDesk();
  const [showNotifMenu, setShowNotifMenu] = useState(false);

  const isAdmin = currentUser?.roleName === 'ADMIN';
  const navItems = isAdmin ? ADMIN_NAV : INSTRUCTOR_NAV;

  const upcomingExamsCount = state.exams.filter((e) => {
    if (e.result !== 'SCHEDULED') return false;
    if (!isAdmin && currentInstructor) {
      const c = state.candidates.find((cand) => cand.candidateId === e.candidateId);
      return c?.instructorId === currentInstructor.instructorId;
    }
    return true;
  }).length;

  const scheduledLessonsCount = state.lessons.filter((l) => {
    if (l.lessonStatus !== 'SCHEDULED') return false;
    if (!isAdmin && currentInstructor) {
      return l.instructorId === currentInstructor.instructorId;
    }
    return true;
  }).length;

  const displayName = isAdmin
    ? currentUser?.displayName || 'Marko Horvat'
    : currentInstructor
      ? `${currentInstructor.firstName} ${currentInstructor.lastName}`
      : currentUser?.displayName || 'Instruktor';

  const roleSubtitle = isAdmin ? 'Voditelj autoškole' : 'Instruktor';

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="logo-container">
          <img src="/images/logo.png" alt="DriveDesk Logo" />
        </div>

        <nav className="navigation">
          {navItems.map((item) => (
            <button
              key={item.id}
              type="button"
              className={`nav-item ${activePage === item.id ? 'active' : ''}`}
              onClick={() => onSelectPage(item.id)}
            >
              {item.id === 'statistika' ? (
                <svg
                  width="20"
                  height="20"
                  viewBox="0 0 18 18"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="1.9"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  style={{ color: activePage === item.id ? '#FFFFFF' : '#D8D3EE', flexShrink: 0 }}
                >
                  <path d="M2 15.5 L16 15.5 M4.5 12.5 L4.5 8.5 M9 12.5 L9 3.5 M13.5 12.5 L13.5 6.5" />
                </svg>
              ) : (
                <img src={item.icon} alt="" />
              )}
              <span className="nav-label">{item.label}</span>
            </button>
          ))}
        </nav>

        <div className="sidebar-spacer" />

        <button type="button" className="logout-item" onClick={logout}>
          <img src="/images/odjava.png" alt="" />
          <span className="nav-label">Odjava</span>
        </button>
      </aside>

      <div className="main-content">
        <header className="header">
          <div className="header-title-wrap">
            <h1 className="header-title">
              {isAdmin ? 'Dobrodošli, Administrator' : `Dobrodošli, ${displayName}`}
            </h1>
            <p className="header-subtitle">
              {isAdmin
                ? `Pregled rada autoškole za danas • 16. decembra 2026.`
                : 'Pregled Vaših kandidata i časova'}
            </p>
          </div>

          <div className="header-spacer" />

          <div className="search-box">
            <img src="/images/search.png" alt="" />
            <input
              type="text"
              className="search-field"
              placeholder={
                isAdmin ? 'Pretraži kandidate, instruktore, termine...' : 'Pretraži kandidate i časove...'
              }
              value={globalSearch}
              onChange={(e) => onGlobalSearchChange(e.target.value)}
            />
          </div>

          <div style={{ position: 'relative' }}>
            <button
              type="button"
              className="icon-button"
              onClick={() => setShowNotifMenu((v) => !v)}
              title="Obavijesti"
            >
              <img src="/images/bell.png" alt="Obavijesti" />
              {(upcomingExamsCount > 0 || scheduledLessonsCount > 0) && <span className="notification-dot" />}
            </button>
            {showNotifMenu && (
              <div
                style={{
                  position: 'absolute',
                  right: 0,
                  top: 46,
                  width: 280,
                  background: '#fff',
                  border: '1px solid #e2e8f0',
                  borderRadius: 11,
                  boxShadow: '0 10px 25px rgba(25,23,47,0.12)',
                  padding: 12,
                  zIndex: 40,
                }}
              >
                <div style={{ fontWeight: 700, fontSize: 12, marginBottom: 8, color: '#1b1a2e' }}>
                  Obavijesti sistema
                </div>
                <div style={{ fontSize: 12, color: '#475569', display: 'flex', flexDirection: 'column', gap: 6 }}>
                  <div>• Zakazanih časova: <strong>{scheduledLessonsCount}</strong></div>
                  {isAdmin && <div>• Predstojećih ispita: <strong>{upcomingExamsCount}</strong></div>}
                </div>
              </div>
            )}
          </div>

          <div
            className="profile-box"
            onClick={() => onSelectPage('postavke')}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => e.key === 'Enter' && onSelectPage('postavke')}
          >
            <img className="profile-avatar" src="/images/avatar.png" alt="" />
            <div>
              <div className="profile-name">{displayName}</div>
              <div className="profile-role">{roleSubtitle}</div>
            </div>
            <img src="/images/chevron-down.png" alt="" style={{ width: 12, height: 12 }} />
          </div>
        </header>

        <div className="page-scroll-area">{children}</div>
      </div>
    </div>
  );
};
