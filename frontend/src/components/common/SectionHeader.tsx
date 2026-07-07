import { type ReactNode } from 'react';
import styles from './SectionHeader.module.css';

export interface SectionHeaderProps {
  title: ReactNode;
  description?: ReactNode;
  extra?: ReactNode;
  /** eyebrow（小标签，位于 title 上方） */
  eyebrow?: ReactNode;
}

export function SectionHeader({ title, description, extra, eyebrow }: SectionHeaderProps) {
  return (
    <header className={styles.root}>
      <div className={styles.left}>
        {eyebrow && <div className={styles.eyebrow}>{eyebrow}</div>}
        <h2 className={styles.title}>{title}</h2>
        {description && <p className={styles.description}>{description}</p>}
      </div>
      {extra && <div className={styles.extra}>{extra}</div>}
    </header>
  );
}
