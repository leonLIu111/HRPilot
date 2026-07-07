import { Skeleton } from 'antd';
import type { DepartmentProgress } from '@/types/dashboard';
import styles from './DepartmentProgress.module.css';

export interface DepartmentProgressListProps {
  data: DepartmentProgress[];
  loading?: boolean;
}

/** 部门完成率：横向进度条 + 部门 + HC 数 · 品牌绿渐变 */
export function DepartmentProgressList({ data, loading }: DepartmentProgressListProps) {
  if (loading) {
    return (
      <div className={styles.root}>
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={i} className={styles.row}>
            <Skeleton.Input active size="small" style={{ width: 120 }} />
            <Skeleton.Input active size="small" style={{ width: '60%' }} />
            <Skeleton.Input active size="small" style={{ width: 60 }} />
          </div>
        ))}
      </div>
    );
  }

  if (!data.length) {
    return <div className={styles.empty}>暂无部门数据</div>;
  }

  const maxHc = Math.max(...data.map((d) => d.totalHc), 1);

  return (
    <div className={styles.root}>
      {data.map((d) => {
        const widthPct = Math.round((d.totalHc / maxHc) * 100);
        const ratePct = d.rate;
        const rateTone = ratePct >= 100 ? 'done' : ratePct > 0 ? 'progress' : 'idle';
        return (
          <div key={d.department} className={styles.row}>
            <div className={styles.head}>
              <span className={styles.dept}>{d.department}</span>
              <span className={styles.meta}>
                <span className={styles.hc}>{d.onboardedHc}/{d.totalHc}</span>
                <span className={`${styles.rate} ${styles[`rate-${rateTone}`]}`}>{ratePct}%</span>
              </span>
            </div>
            <div className={styles.barTrack}>
              <div
                className={`${styles.barFill} ${styles[`fill-${rateTone}`]}`}
                style={{ width: `${widthPct}%` }}
              />
              <div
                className={styles.barOnboarded}
                style={{ width: `${widthPct * (ratePct / 100) / 100 * 100}%` }}
                title={`已入职 ${d.onboardedHc} 人`}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
}
