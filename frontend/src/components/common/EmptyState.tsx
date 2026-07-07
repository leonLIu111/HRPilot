import { type ReactNode } from 'react';
import styles from './EmptyState.module.css';

export interface EmptyStateProps {
  title?: ReactNode;
  description?: ReactNode;
  action?: ReactNode;
  icon?: ReactNode;
  /** 内置 SVG 占位 */
  variant?: 'document' | 'search' | 'inbox' | 'data';
}

export function EmptyState({
  title = '暂无数据',
  description,
  action,
  icon,
  variant = 'inbox',
}: EmptyStateProps) {
  return (
    <div className={styles.root}>
      <div className={styles.icon}>{icon ?? <DefaultGlyph variant={variant} />}</div>
      <div className={styles.title}>{title}</div>
      {description && <div className={styles.description}>{description}</div>}
      {action && <div className={styles.action}>{action}</div>}
    </div>
  );
}

function DefaultGlyph({ variant }: { variant: NonNullable<EmptyStateProps['variant']> }) {
  if (variant === 'document') {
    return (
      <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect x="14" y="10" width="36" height="44" rx="4" fill="#F1F5F2" stroke="#C9D5CC" strokeWidth="1.5" />
        <rect x="20" y="20" width="24" height="2.5" rx="1.25" fill="#C9D5CC" />
        <rect x="20" y="28" width="20" height="2.5" rx="1.25" fill="#C9D5CC" />
        <rect x="20" y="36" width="24" height="2.5" rx="1.25" fill="#C9D5CC" />
        <rect x="20" y="44" width="14" height="2.5" rx="1.25" fill="#C9D5CC" />
      </svg>
    );
  }
  if (variant === 'search') {
    return (
      <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
        <circle cx="28" cy="28" r="14" fill="#F1F5F2" stroke="#C9D5CC" strokeWidth="1.5" />
        <path d="M40 40L52 52" stroke="#C9D5CC" strokeWidth="2" strokeLinecap="round" />
      </svg>
    );
  }
  if (variant === 'data') {
    return (
      <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect x="10" y="40" width="8" height="14" rx="2" fill="#E6F4EC" />
        <rect x="22" y="28" width="8" height="26" rx="2" fill="#A8D0B8" />
        <rect x="34" y="20" width="8" height="34" rx="2" fill="#6FBE9D" />
        <rect x="46" y="34" width="8" height="20" rx="2" fill="#2E7D5B" />
      </svg>
    );
  }
  return (
    <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
      <rect x="10" y="14" width="44" height="36" rx="4" fill="#F1F5F2" stroke="#C9D5CC" strokeWidth="1.5" />
      <path d="M10 24H54" stroke="#C9D5CC" strokeWidth="1.5" />
      <circle cx="16" cy="19" r="1.25" fill="#C9D5CC" />
      <circle cx="21" cy="19" r="1.25" fill="#C9D5CC" />
    </svg>
  );
}
