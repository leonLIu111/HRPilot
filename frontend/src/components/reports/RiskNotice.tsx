/**
 * AI 评估报告 · 风险提示
 * 视觉上像专业分析提醒，不渲染成红色 Error；用 warning 软色 + 圆形图标。
 */

import { Empty } from 'antd';
import { InfoCircleFilled } from '@ant-design/icons';
import type { AiReportItem } from '@/types/evaluation';
import styles from './RiskNotice.module.css';

export interface RiskNoticeProps {
  items: AiReportItem[];
}

export function RiskNotice({ items }: RiskNoticeProps) {
  if (!items || items.length === 0) {
    return (
      <Empty
        image={Empty.PRESENTED_IMAGE_SIMPLE}
        description="未识别出明显风险信号"
      />
    );
  }
  return (
    <ul className={styles.list}>
      {items.map((it, idx) => (
        <li key={`${it.title}-${idx}`} className={styles.item}>
          <InfoCircleFilled className={styles.icon} />
          <div className={styles.body}>
            <div className={styles.title}>{it.title}</div>
            <div className={styles.detail}>{it.detail}</div>
          </div>
        </li>
      ))}
    </ul>
  );
}