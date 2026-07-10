import { useEffect } from 'react';
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { AUTH_UNAUTHORIZED_EVENT } from '@/api/client';
import { ErrorState } from '@/components/common/ErrorState';
import { LoadingState } from '@/components/common/LoadingState';
import { useAuthStore } from '@/stores/authStore';

export function ProtectedRoute() {
  const location = useLocation();
  const status = useAuthStore((state) => state.status);
  const hydrate = useAuthStore((state) => state.hydrate);
  const markAnonymous = useAuthStore((state) => state.markAnonymous);

  useEffect(() => {
    if (status === 'idle') {
      void hydrate();
    }
  }, [hydrate, status]);

  useEffect(() => {
    window.addEventListener(AUTH_UNAUTHORIZED_EVENT, markAnonymous);
    return () => window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, markAnonymous);
  }, [markAnonymous]);

  if (status === 'idle' || status === 'loading') {
    return <LoadingState fullscreen tip="正在确认登录状态…" />;
  }

  if (status === 'error') {
    return (
      <div style={{ minHeight: '100vh', display: 'grid', placeItems: 'center' }}>
        <ErrorState
          title="暂时无法确认登录状态"
          description="请检查网络连接后重试"
          onRetry={() => void hydrate()}
        />
      </div>
    );
  }

  if (status === 'anonymous') {
    const from = `${location.pathname}${location.search}${location.hash}`;
    return <Navigate to="/login" replace state={{ from }} />;
  }

  return <Outlet />;
}
