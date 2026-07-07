/**
 * AI 评估报告 · AI 辅助判断免责声明
 * 视觉上柔和不吓人（米白色背景 + 弱线 + 简笔图标），让 HR 看到提示但不恐慌。
 */

import { ExperimentOutlined } from '@ant-design/icons';
import styles from './DisclaimerBanner.module.css';

export interface DisclaimerBannerProps {
  text: string;
}

export function DisclaimerBanner({ text }: DisclaimerBannerProps) {
  return (
    <div className={styles.root} role="note">
      <span className={styles.icon}>
        <ExperimentOutlined />
      </span>
      <div className={styles.body}>
        <div className={styles.title}>AI 辅助判断声明</div>
        <div className={styles.text}>{text}</div>
      </div>
    </div>
  );
}