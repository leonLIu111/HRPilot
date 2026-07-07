import { Tag } from 'antd';
import type { ReactNode } from 'react';

export type StatusTone = 'neutral' | 'brand' | 'success' | 'warning' | 'danger' | 'info';

export interface StatusTagProps {
  tone?: StatusTone;
  children: ReactNode;
  /** 是否细描边样式 */
  outlined?: boolean;
}

const TONE_COLOR: Record<StatusTone, string> = {
  neutral: '#4B5563',
  brand:   '#2E7D5B',
  success: '#2E7D5B',
  warning: '#C58A26',
  danger:  '#B04343',
  info:    '#3B82F6',
};

const TONE_BG: Record<StatusTone, string> = {
  neutral: '#F1F5F2',
  brand:   '#E6F4EC',
  success: '#E6F4EC',
  warning: '#FBF1DC',
  danger:  '#F8E4E2',
  info:    '#E8F0FE',
};

export function StatusTag({ tone = 'neutral', children, outlined }: StatusTagProps) {
  const style = outlined
    ? { color: TONE_COLOR[tone], background: 'transparent', border: `1px solid ${TONE_BG[tone]}` }
    : { color: TONE_COLOR[tone], background: TONE_BG[tone], border: 'none' };

  return (
    <Tag style={{ ...style, borderRadius: 999, fontWeight: 500, padding: '1px 10px' }}>
      {children}
    </Tag>
  );
}
