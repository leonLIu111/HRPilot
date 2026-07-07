import { Button } from 'antd';
import styles from './ErrorState.module.css';

export interface ErrorStateProps {
  title?: string;
  description?: string;
  onRetry?: () => void;
}

export function ErrorState({
  title = '加载失败',
  description = '请稍后再试，或检查网络连接',
  onRetry,
}: ErrorStateProps) {
  return (
    <div className={styles.root}>
      <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
        <circle cx="32" cy="32" r="22" fill="#F8E4E2" stroke="#B04343" strokeWidth="1.5" />
        <path d="M32 22V34" stroke="#B04343" strokeWidth="2.5" strokeLinecap="round" />
        <circle cx="32" cy="40" r="1.75" fill="#B04343" />
      </svg>
      <div className={styles.title}>{title}</div>
      <div className={styles.description}>{description}</div>
      {onRetry && (
        <Button type="primary" onClick={onRetry}>
          重试
        </Button>
      )}
    </div>
  );
}
