import { Outlet } from 'react-router';
import { useSessionRecovery } from '../../hooks/useSessionRecovery';
import { AdminNavbar } from './AdminNavbar';
import { ReauthModal } from './ReauthModal';
import { ToastContainer } from './ToastContainer';

export function AdminShell() {
  useSessionRecovery();

  return (
    <div className="flex min-h-screen flex-col bg-surface font-body-md text-on-surface antialiased">
      <AdminNavbar />
      <main className="min-h-[calc(100vh-4rem)] w-full flex-1 bg-surface pt-16">
        <Outlet />
      </main>
      <ToastContainer />
      <ReauthModal />
    </div>
  );
}
