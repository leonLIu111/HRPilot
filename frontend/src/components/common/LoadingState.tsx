import { Spin } from 'antd';
import styles from './LoadingState.module.css';

export interface LoadingStateProps {
  tip?: string;
  fullscreen?: boolean;
}

export function LoadingState({ tip = '加载中…', fullscreen }: LoadingStateProps) {
  return (
    <div className={fullscreen ? styles.fullscreen : styles.inline}>
      <Spin size="large" tip={tip}>
        <div className={styles.box} />
      </Spin>
    </div>
  );
}
