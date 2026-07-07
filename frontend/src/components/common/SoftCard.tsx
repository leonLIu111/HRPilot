import { type CSSProperties, type ReactNode, forwardRef } from 'react';
import styles from './SoftCard.module.css';

export interface SoftCardProps {
  title?: ReactNode;
  extra?: ReactNode;
  children?: ReactNode;
  /** hover 抬升 */
  hoverable?: boolean;
  /** 内边距宽松档 */
  padding?: 'sm' | 'md' | 'lg';
  /** 背景层级 */
  surface?: 'default' | 'elevated' | 'subtle';
  className?: string;
  style?: CSSProperties;
  onClick?: () => void;
}

/**
 * SoftCard · 设计语言主卡片
 * 圆角 16、柔和阴影、1px 软边框；hover 可轻微抬升
 */
export const SoftCard = forwardRef<HTMLDivElement, SoftCardProps>(function SoftCard(
  { title, extra, children, hoverable, padding = 'md', surface = 'default', className, style, onClick },
  ref,
) {
  const cls = [
    styles.card,
    styles[`pad-${padding}`],
    styles[`surface-${surface}`],
    hoverable ? styles.hoverable : '',
    onClick ? styles.clickable : '',
    className ?? '',
  ]
    .filter(Boolean)
    .join(' ');

  return (
    <div ref={ref} className={cls} style={style} onClick={onClick}>
      {(title || extra) && (
        <div className={styles.header}>
          {title && <div className={styles.title}>{title}</div>}
          {extra && <div className={styles.extra}>{extra}</div>}
        </div>
      )}
      <div className={styles.body}>{children}</div>
    </div>
  );
});
