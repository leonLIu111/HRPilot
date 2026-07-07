import { type ReactNode } from 'react';
import { Skeleton } from 'antd';
import styles from './ChartCard.module.css';

export interface ChartCardProps {
  title: string;
  description?: string;
  extra?: ReactNode;
  /** 默认 false 满高；true 自适应内容 */
  autoHeight?: boolean;
  /** 是否 loading */
  loading?: boolean;
  /** 高度（loading/empty 时生效） */
  fallbackHeight?: number;
  /** 内容 */
  children: ReactNode;
}

/** 图表卡片：标题 + 副标题 + 右上 extra + 内容 */
export function ChartCard({
  title,
  description,
  extra,
  autoHeight = false,
  loading,
  fallbackHeight = 320,
  children,
}: ChartCardProps) {
  return (
    <section className={styles.card}>
      <header className={styles.header}>
        <div className={styles.titleBlock}>
          <h3 className={styles.title}>{title}</h3>
          {description && <p className={styles.description}>{description}</p>}
        </div>
        {extra && <div className={styles.extra}>{extra}</div>}
      </header>

      <div className={`${styles.body} ${autoHeight ? styles.bodyAuto : ''}`} style={autoHeight ? undefined : { minHeight: fallbackHeight }}>
        {loading ? (
          <Skeleton.Node active style={{ width: '100%', height: fallbackHeight - 16, borderRadius: 12 }}>
            <span />
          </Skeleton.Node>
        ) : (
          children
        )}
      </div>
    </section>
  );
}
