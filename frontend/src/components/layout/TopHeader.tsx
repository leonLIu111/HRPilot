import { Avatar, Badge, Button, Input, Tooltip } from 'antd';
import { BellOutlined, SearchOutlined, QuestionCircleOutlined } from '@ant-design/icons';
import { useLocation } from 'react-router-dom';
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
  const title = resolveTitle(location.pathname);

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
        <div className={styles.user}>
          <Avatar size={32} style={{ background: 'var(--color-brand-500)', fontWeight: 600 }}>
            HR
          </Avatar>
          <div className={styles.userMeta}>
            <div className={styles.userName}>林招聘</div>
            <div className={styles.userRole}>招聘经理</div>
          </div>
        </div>
      </div>
    </header>
  );
}
