import { motion } from 'framer-motion';
import styles from './AiThinkingIndicator.module.css';

export interface AiThinkingIndicatorProps {
  /** 主文案 */
  message?: string;
  /** 进度文案循环列表 */
  steps?: string[];
  /** 是否显示 */
  active?: boolean;
}

const DEFAULT_STEPS = [
  '正在解析自然语言…',
  '正在推理标签维度…',
  '正在生成结构化字段…',
];

/**
 * AI 思考蒙层 · Framer Motion 仅 3 处使用之一（PLAN §11.13）
 * 居中卡片 + 同心圆呼吸 + 文本轮播
 */
export function AiThinkingIndicator({
  message = 'AI 正在思考',
  steps = DEFAULT_STEPS,
  active = true,
}: AiThinkingIndicatorProps) {
  if (!active) return null;

  return (
    <motion.div
      className={styles.backdrop}
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      transition={{ duration: 0.24 }}
    >
      <motion.div
        className={styles.card}
        initial={{ opacity: 0, y: 16, scale: 0.96 }}
        animate={{ opacity: 1, y: 0, scale: 1 }}
        transition={{ duration: 0.32, ease: [0.16, 1, 0.3, 1] }}
      >
        <div className={styles.glow} />
        <div className={styles.rings}>
          <span className={styles.ring1} />
          <span className={styles.ring2} />
          <span className={styles.ring3} />
          <span className={styles.core} />
        </div>
        <div className={styles.message}>{message}</div>
        <div className={styles.steps}>
          {steps.map((s, i) => (
            <motion.div
              key={s}
              className={styles.step}
              initial={{ opacity: 0, x: -8 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ delay: i * 0.4, duration: 0.3 }}
            >
              <span className={styles.dot} />
              {s}
            </motion.div>
          ))}
        </div>
      </motion.div>
    </motion.div>
  );
}
