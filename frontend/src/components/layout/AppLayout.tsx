import { Layout } from 'antd';
import { Outlet } from 'react-router-dom';
import { Sidebar } from './Sidebar';
import { TopHeader } from './TopHeader';
import styles from './AppLayout.module.css';

export function AppLayout() {
  return (
    <Layout className={styles.root}>
      <Sidebar />
      <Layout className={styles.main}>
        <TopHeader />
        <Layout.Content className={styles.content}>
          <Outlet />
        </Layout.Content>
      </Layout>
    </Layout>
  );
}
