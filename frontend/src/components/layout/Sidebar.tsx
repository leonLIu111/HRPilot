import { Menu } from 'antd';
import type { MenuProps } from 'antd';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  AppstoreOutlined,
  TeamOutlined,
  SolutionOutlined,
  CalendarOutlined,
  DatabaseOutlined,
  QuestionCircleOutlined,
} from '@ant-design/icons';
import styles from './Sidebar.module.css';

type MenuItem = Required<MenuProps>['items'][number];

const ITEMS: MenuItem[] = [
  { key: '/app/dashboard', icon: <AppstoreOutlined />,    label: '数据中心' },
  { key: '/app/jobs',      icon: <SolutionOutlined />,   label: '岗位管理' },
  { key: '/app/candidates',icon: <TeamOutlined />,        label: '候选人管理' },
  { key: '/app/interviews',icon: <CalendarOutlined />,    label: '面试管理' },
  { key: '/app/talent-pool', icon: <DatabaseOutlined />,  label: '人才池' },
  { key: '/app/help',      icon: <QuestionCircleOutlined/>, label: '帮助中心' },
];

export function Sidebar() {
  const location = useLocation();
  const navigate = useNavigate();
  const selectedKey = ITEMS.map((i) => i!.key as string)
    .find((k) => location.pathname === k || location.pathname.startsWith(k + '/'));

  return (
    <aside className={styles.root}>
      <div className={styles.brand}>
        <div className={styles.logoMark}>
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M4 12L10 6L10 10L20 10L20 14L10 14L10 18L4 12Z" fill="#2E7D5B"/>
          </svg>
        </div>
        <div className={styles.brandText}>
          <div className={styles.brandName}>AI 秒聘</div>
          <div className={styles.brandTagline}>Recruit OS</div>
        </div>
      </div>

      <nav className={styles.nav}>
        <div className={styles.navGroupLabel}>主导航</div>
        <Menu
          mode="inline"
          selectedKeys={selectedKey ? [selectedKey] : []}
          onClick={({ key }) => navigate(key)}
          items={ITEMS}
          className={styles.menu}
        />
      </nav>

      <div className={styles.footer}>
        <div className={styles.tip}>
          <div className={styles.tipTitle}>演示数据 · H2</div>
          <div className={styles.tipDesc}>切换至 MySQL 仅一行 dialect</div>
        </div>
      </div>
    </aside>
  );
}
