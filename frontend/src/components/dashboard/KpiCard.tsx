import { type ReactNode } from 'react';
import { Skeleton } from 'antd';
import styles from './KpiCard.module.css';

export type KpiTone = 'brand' | 'mint' | 'info' | 'warning' | 'success';

export interface KpiCardProps {
  label: string;
  value: number | string;
  unit?: string;
  /** 趋势或辅助说明文案 */
  delta?: ReactNode;
  /** 小图标（ReactNode 或 false 表示占位） */
  icon?: ReactNode;
  tone?: KpiTone;
  /** 加载中骨架 */
  loading?: boolean;
  /** 数字精度（百分比默认保留 1 位小数） */
  precision?: number;
}

/** KPI 卡：图标 + 标签 + 数值 + 趋势 + tone 强调 */
export function KpiCard({
  label,
  value,
  unit,
  delta,
  icon,
  tone = 'brand',
  loading,
  precision,
}: KpiCardProps) {
  const displayValue =
    typeof value === 'number' && precision !== undefined
      ? value.toFixed(precision)
      : value;

  return (
    <div className={`${styles.card} ${styles[`tone-${tone}`]}`}>
      <div className={styles.header}>
        <span className={styles.label}>{label}</span>
        {icon && <span className={styles.iconWrap}>{icon}</span>}
      </div>
      <div className={styles.valueRow}>
        {loading ? (
          <Skeleton.Input active size="large" style={{ width: 80, height: 36 }} />
        ) : (
          <>
            <span className={styles.value}>{displayValue}</span>
            {unit && <span className={styles.unit}>{unit}</span>}
          </>
        )}
      </div>
      <div className={styles.delta}>{delta ?? ' '}</div>
    </div>
  );
}
