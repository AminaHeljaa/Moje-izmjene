import React, { useEffect, useState } from 'react';
import { DriveDeskProvider, useDriveDesk } from './store/DriveDeskContext';
import { LoginPage } from './components/LoginPage';
import { ActivePage, DashboardLayout } from './components/DashboardLayout';
import { AdminHome } from './components/AdminHome';
import { InstructorHome } from './components/InstructorHome';
import { CandidatesPage } from './components/pages/CandidatesPage';
import { InstructorsPage } from './components/pages/InstructorsPage';
import { LessonsPage } from './components/pages/LessonsPage';
import { PaymentsPage } from './components/pages/PaymentsPage';
import { ExamsPage } from './components/pages/ExamsPage';
import { ReportsPage } from './components/pages/ReportsPage';
import { StatisticsPage } from './components/pages/StatisticsPage';
import { DocumentsPage } from './components/pages/DocumentsPage';
import { UsersPage } from './components/pages/UsersPage';
import { SettingsPage } from './components/pages/SettingsPage';

const DriveDeskShell: React.FC = () => {
  const { currentUser } = useDriveDesk();
  const [activePage, setActivePage] = useState<ActivePage>('pocetna');
  const [globalSearch, setGlobalSearch] = useState('');

  useEffect(() => {
    setActivePage('pocetna');
    setGlobalSearch('');
  }, [currentUser?.userId]);

  if (!currentUser) {
    return <LoginPage />;
  }

  const isAdmin = currentUser.roleName === 'ADMIN';

  const renderPage = () => {
    switch (activePage) {
      case 'pocetna':
        return isAdmin ? (
          <AdminHome onNavigate={setActivePage} globalSearch={globalSearch} />
        ) : (
          <InstructorHome onNavigate={setActivePage} globalSearch={globalSearch} />
        );
      case 'kandidati':
        return <CandidatesPage globalSearch={globalSearch} />;
      case 'moji-kandidati':
        return <CandidatesPage globalSearch={globalSearch} instructorOnly />;
      case 'instruktori':
        return isAdmin ? <InstructorsPage globalSearch={globalSearch} /> : <AdminHome onNavigate={setActivePage} globalSearch={globalSearch} />;
      case 'casovi':
        return <LessonsPage globalSearch={globalSearch} mode="admin" />;
      case 'raspored-casova':
        return <LessonsPage globalSearch={globalSearch} mode="schedule" />;
      case 'evidencija-casova':
        return <LessonsPage globalSearch={globalSearch} mode="log" />;
      case 'uplate':
        return <PaymentsPage globalSearch={globalSearch} />;
      case 'ispiti':
        return isAdmin ? (
          <ExamsPage globalSearch={globalSearch} />
        ) : (
          <InstructorHome onNavigate={setActivePage} globalSearch={globalSearch} />
        );
      case 'izvjestaji':
        return isAdmin ? (
          <ReportsPage />
        ) : (
          <InstructorHome onNavigate={setActivePage} globalSearch={globalSearch} />
        );
      case 'statistika':
        return isAdmin ? (
          <StatisticsPage />
        ) : (
          <InstructorHome onNavigate={setActivePage} globalSearch={globalSearch} />
        );
      case 'dokumentacija':
        return <DocumentsPage globalSearch={globalSearch} />;
      case 'korisnici':
        return isAdmin ? <UsersPage globalSearch={globalSearch} /> : <SettingsPage />;
      case 'postavke':
        return <SettingsPage />;
      default:
        return isAdmin ? (
          <AdminHome onNavigate={setActivePage} globalSearch={globalSearch} />
        ) : (
          <InstructorHome onNavigate={setActivePage} globalSearch={globalSearch} />
        );
    }
  };

  return (
    <DashboardLayout
      activePage={activePage}
      onSelectPage={setActivePage}
      globalSearch={globalSearch}
      onGlobalSearchChange={setGlobalSearch}
    >
      {renderPage()}
    </DashboardLayout>
  );
};

export default function App() {
  return (
    <DriveDeskProvider>
      <DriveDeskShell />
    </DriveDeskProvider>
  );
}
