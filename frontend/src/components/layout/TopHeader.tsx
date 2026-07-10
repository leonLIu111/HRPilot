import { Avatar, Badge, Button, Dropdown, Input, Tooltip, type MenuProps } from 'antd';
import { BellOutlined, SearchOutlined, QuestionCircleOutlined, LogoutOutlined } from '@ant-design/icons';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/stores/authStore';
import styles from './TopHeader.module.css';

const ROUTE_TITLE: Record<string, string> = {
  '/app/dashboard': '数据中心',
  '/app/jobs': '岗位管理',
  '/app/candidates': '候选人管理',
  '/app/interviews': '面试管理',
  '/app/talent-pool': '人才池',
  '/app/help': '帮助中心',
};

function resolveTitle(pathname: string): string {
  if (ROUTE_TITLE[pathname]) return ROUTE_TITLE[pathname];
  for (const k of Object.keys(ROUTE_TITLE)) {
    if (pathname.startsWith(k + '/')) return ROUTE_TITLE[k];
  }
  return 'AI 秒聘';
}

export function TopHeader() {
  const location = useLocation();
  const navigate = useNavigate();
  const title = resolveTitle(location.pathname);
  const user = useAuthStore((state) => state.user);
  const signOut = useAuthStore((state) => state.signOut);
  const avatarLabel = user?.displayName.trim().slice(0, 2) || 'AI';

  const userMenu: MenuProps['items'] = [
    {
      key: 'logout',
      danger: true,
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: async () => {
        await signOut();
        navigate('/login', { replace: true });
      },
    },
  ];

  return (
    <header className={styles.root}>
      <div className={styles.left}>
        <div className={styles.crumb}>AI 秒聘</div>
        <div className={styles.sep}>/</div>
        <div className={styles.title}>{title}</div>
      </div>

      <div className={styles.center}>
        <Input
          size="middle"
          placeholder="搜索岗位、候选人、面试…"
          prefix={<SearchOutlined style={{ color: 'var(--color-text-tertiary)' }} />}
          className={styles.search}
          allowClear
        />
      </div>

      <div className={styles.right}>
        <Tooltip title="使用帮助">
          <Button type="text" icon={<QuestionCircleOutlined />} />
        </Tooltip>
        <Tooltip title="通知">
          <Badge count={3} size="small" offset={[-4, 4]}>
            <Button type="text" icon={<BellOutlined />} />
          </Badge>
        </Tooltip>
        <Dropdown menu={{ items: userMenu }} trigger={['click']} placement="bottomRight">
          <button type="button" className={styles.user} aria-label="打开用户菜单">
            <Avatar size={32} style={{ background: 'var(--color-brand-500)', fontWeight: 600 }}>
              {avatarLabel}
            </Avatar>
            <div className={styles.userMeta}>
              <div className={styles.userName}>{user?.displayName || '个人管理员'}</div>
              <div className={styles.userRole}>个人管理员</div>
            </div>
          </button>
        </Dropdown>
      </div>
    </header>
  );
}
