import { type ReactNode } from 'react';
import styles from './PageContainer.module.css';

export interface PageContainerProps {
  title?: ReactNode;
  description?: ReactNode;
  extra?: ReactNode;
  children: ReactNode;
  /** 内容最大宽度，默认全宽（由 grid 控制） */
  width?: 'full' | 'wide' | 'narrow';
}

export function PageContainer({ title, description, extra, children, width = 'full' }: PageContainerProps) {
  return (
    <div className={styles.root}>
      {(title || extra) && (
        <header className={styles.header}>
          <div className={styles.titleBlock}>
            {title && <h1 className={styles.title}>{title}</h1>}
            {description && <p className={styles.description}>{description}</p>}
          </div>
          {extra && <div className={styles.extra}>{extra}</div>}
        </header>
      )}
      <div className={[styles.content, styles[`width-${width}`]].join(' ')}>{children}</div>
    </div>
  );
}
