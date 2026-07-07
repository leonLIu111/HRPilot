/**
 * 应用路由。Phase 3
 * - `/`              → LandingPage（无 layout）
 * - `/app/*`         → AppLayout（Sidebar + TopHeader + Outlet）
 * - 其他              → redirect to `/`
 */
import { Routes, Route, Navigate } from 'react-router-dom';
import { LandingPage } from '@/pages/LandingPage';
import { DashboardPage } from '@/pages/DashboardPage';
import { JobManagementPage } from '@/pages/JobManagementPage';
import { JobAiCreatePage } from '@/pages/JobAiCreatePage';
import { CandidateManagementPage } from '@/pages/CandidateManagementPage';
import { InterviewManagementPage } from '@/pages/InterviewManagementPage';
import { TalentPoolPage } from '@/pages/TalentPoolPage';
import { HelpCenterPage } from '@/pages/HelpCenterPage';
import { AppLayout } from '@/components/layout/AppLayout';

export function AppRouter() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />

      <Route path="/app" element={<AppLayout />}>
        <Route index element={<Navigate to="/app/dashboard" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="jobs" element={<JobManagementPage />} />
        <Route path="jobs/create-ai" element={<JobAiCreatePage />} />
        <Route path="candidates" element={<CandidateManagementPage />} />
        <Route path="interviews" element={<InterviewManagementPage />} />
        <Route path="talent-pool" element={<TalentPoolPage />} />
        <Route path="help" element={<HelpCenterPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}