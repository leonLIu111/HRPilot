import ReactECharts from 'echarts-for-react';
import type { FunnelData } from '@/types/dashboard';
import styles from './RecruitmentFunnel.module.css';

export interface RecruitmentFunnelProps {
  data: FunnelData;
  /** 总转化率（applied → onboarded）辅助显示 */
  totalConversion?: boolean;
}

const STAGES: { key: keyof FunnelData; label: string }[] = [
  { key: 'applied',     label: '投递' },
  { key: 'screened',    label: '初筛' },
  { key: 'firstRound',  label: '一面' },
  { key: 'secondRound', label: '二面' },
  { key: 'offered',     label: 'Offer' },
  { key: 'onboarded',   label: '入职' },
];

/** 招聘漏斗图：ECharts funnel · 6 段渐变 · PLAN §11.7 */
export function RecruitmentFunnel({ data, totalConversion = true }: RecruitmentFunnelProps) {
  const values = STAGES.map((s) => data[s.key] ?? 0);
  const totalApplied = data.applied || 0;
  const totalOnboarded = data.onboarded || 0;
  const conversionPct = totalApplied > 0 ? Math.round((totalOnboarded / totalApplied) * 1000) / 10 : 0;

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: '#0F172A',
      borderWidth: 0,
      textStyle: { color: '#F8FAF9', fontSize: 12 },
      formatter: (params: { name: string; value: number; percent: number }) =>
        `<div style="font-weight:600;margin-bottom:4px">${params.name}</div>
         <div>人数：<b>${params.value}</b></div>
         <div>占首段：${params.percent}%</div>`,
    },
    series: [
      {
        name: '招聘漏斗',
        type: 'funnel',
        left: '8%',
        right: '8%',
        top: 24,
        bottom: 24,
        sort: 'descending',
        gap: 4,
        minSize: '20%',
        maxSize: '100%',
        width: '84%',
        label: {
          show: true,
          position: 'inside',
          color: '#fff',
          fontFamily: 'Inter, sans-serif',
          fontSize: 13,
          fontWeight: 600,
          formatter: (params: { name: string; value: number }) => `${params.name}  ${params.value}`,
        },
        labelLine: { show: false },
        itemStyle: {
          borderWidth: 0,
        },
        emphasis: {
          label: { fontSize: 14 },
          itemStyle: { shadowBlur: 12, shadowColor: 'rgba(15,23,42,.18)' },
        },
        data: STAGES.map((s, i) => ({
          name: s.label,
          value: values[i],
          itemStyle: {
            color: funnelColor(i),
          },
        })),
      },
    ],
  };

  return (
    <div className={styles.root}>
      <ReactECharts
        option={option}
        style={{ height: 320, width: '100%' }}
        opts={{ renderer: 'svg' }}
        notMerge
        lazyUpdate
      />
      {totalConversion && totalApplied > 0 && (
        <div className={styles.footer}>
          <span className={styles.footerLabel}>投递 → 入职 总转化率</span>
          <span className={styles.footerValue}>{conversionPct}%</span>
        </div>
      )}
    </div>
  );
}

function funnelColor(idx: number): string {
  // 鼠尾草绿 → 浅薄荷 渐变 (6 段)
  const palette = ['#2E7D5B', '#3A8E69', '#4FA078', '#6FBE9D', '#8FD0B6', '#B6E0CB'];
  return palette[idx] ?? '#2E7D5B';
}
