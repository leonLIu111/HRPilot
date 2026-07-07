/**
 * AI 评估报告 · 匹配优势
 * 用柔和绿色 + check 图标展示 strengths；空状态友好。
 */

import { Empty } from 'antd';
import { CheckCircleFilled } from '@ant-design/icons';
import type { AiReportItem } from '@/types/evaluation';
import styles from './MatchAnalysis.module.css';

export interface MatchAnalysisProps {
  items: AiReportItem[];
}

export function MatchAnalysis({ items }: MatchAnalysisProps) {
  if (!items || items.length === 0) {
    return (
      <Empty
        image={Empty.PRESENTED_IMAGE_SIMPLE}
        description="暂无明显匹配优势，建议在面试阶段进一步确认"
      />
    );
  }
  return (
    <ul className={styles.list}>
      {items.map((it, idx) => (
        <li key={`${it.title}-${idx}`} className={styles.item}>
          <CheckCircleFilled className={styles.icon} />
          <div className={styles.body}>
            <div className={styles.title}>{it.title}</div>
            <div className={styles.detail}>{it.detail}</div>
          </div>
        </li>
      ))}
    </ul>
  );
}