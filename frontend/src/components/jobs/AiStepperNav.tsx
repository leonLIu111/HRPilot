import type { AiStep } from '@/types/ai';
import { AI_STEP_META } from '@/types/ai';
import styles from './AiStepperNav.module.css';

const STEPS: AiStep[] = [0, 1, 2];

export interface AiStepperNavProps {
  current: AiStep;
  visited: AiStep[];
  onJump?: (step: AiStep) => void;
}

export function AiStepperNav({ current, visited, onJump }: AiStepperNavProps) {
  return (
    <nav className={styles.nav}>
      <div className={styles.track} />
      <ol className={styles.list}>
        {STEPS.map((s, i) => {
          const meta = AI_STEP_META[s];
          const isCurrent = s === current;
          const isDone = visited.includes(s) && !isCurrent;
          const canJump = visited.includes(s) && !isCurrent && onJump;
          return (
            <li
              key={s}
              className={[
                styles.item,
                isCurrent ? styles.current : '',
                isDone ? styles.done : '',
              ].filter(Boolean).join(' ')}
              onClick={canJump ? () => onJump!(s) : undefined}
            >
              <span className={styles.dot}>
                {isDone ? '✓' : i + 1}
              </span>
              <div className={styles.text}>
                <div className={styles.title}>{meta.title}</div>
                <div className={styles.desc}>{meta.description}</div>
              </div>
            </li>
          );
        })}
      </ol>
    </nav>
  );
}
