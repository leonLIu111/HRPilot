/**
 * AI 评估报告 · 面试建议
 * 有序列表 + 编号 + 简洁文案，便于面试官快速取用。
 */

import { Empty } from 'antd';
import type { AiEvaluationReport } from '@/types/evaluation';
import styles from './InterviewTips.module.css';

export interface InterviewTipsProps {
  tips: AiEvaluationReport['interviewTips'];
}

export function InterviewTips({ tips }: InterviewTipsProps) {
  if (!tips || tips.length === 0) {
    return (
      <Empty
        image={Empty.PRESENTED_IMAGE_SIMPLE}
        description="暂无面试建议"
      />
    );
  }
  return (
    <ol className={styles.list}>
      {tips.map((tip, idx) => (
        <li key={idx} className={styles.item}>
          <span className={styles.index}>{String(idx + 1).padStart(2, '0')}</span>
          <span className={styles.text}>{tip}</span>
        </li>
      ))}
    </ol>
  );
}