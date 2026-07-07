import ReactECharts from 'echarts-for-react';
import type { CandidateTrendPoint } from '@/types/dashboard';

export interface TrendChartProps {
  data: CandidateTrendPoint[];
}

/** 候选人趋势：ECharts smooth 折线 · 品牌绿主色 + 浅薄荷面积 · PLAN §11.7 */
export function TrendChart({ data }: TrendChartProps) {
  const dates = data.map((d) => d.date);
  const counts = data.map((d) => d.count);
  const total = counts.reduce((s, v) => s + v, 0);
  const avg = data.length ? Math.round((total / data.length) * 10) / 10 : 0;
  const peak = counts.length ? Math.max(...counts) : 0;

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#0F172A',
      borderWidth: 0,
      textStyle: { color: '#F8FAF9', fontSize: 12 },
      formatter: (params: { axisValueLabel: string; value: number }[]) =>
        `<div style="font-weight:600;margin-bottom:4px">${params[0].axisValueLabel}</div>
         <div>新增：<b>${params[0].value}</b> 人</div>`,
    },
    grid: { left: 36, right: 24, top: 32, bottom: 32 },
    xAxis: {
      type: 'category',
      data: dates,
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#E5EBE7' } },
      axisTick: { show: false },
      axisLabel: {
        color: '#98A2B3',
        fontSize: 11,
        formatter: (v: string) => v.slice(5), // MM-dd
      },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#F0F4F1' } },
      axisLabel: { color: '#98A2B3', fontSize: 11 },
    },
    series: [
      {
        type: 'line',
        data: counts,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: counts.length <= 14,
        lineStyle: { width: 2.5, color: '#2E7D5B' },
        itemStyle: {
          color: '#2E7D5B',
          borderColor: '#fff',
          borderWidth: 2,
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(46,125,91,.20)' },
              { offset: 1, color: 'rgba(46,125,91,.02)' },
            ],
          },
        },
      },
    ],
  };

  return (
    <div style={{ width: '100%' }}>
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(3, 1fr)',
        gap: 12,
        marginBottom: 16,
        padding: '12px 0',
        borderTop: '1px solid var(--color-border-soft)',
        borderBottom: '1px solid var(--color-border-soft)',
      }}>
        <Stat label="区间累计" value={`${total} 人`} />
        <Stat label="日均" value={`${avg} 人`} />
        <Stat label="峰值" value={`${peak} 人`} />
      </div>
      <ReactECharts
        option={option}
        style={{ height: 240, width: '100%' }}
        opts={{ renderer: 'svg' }}
        notMerge
        lazyUpdate
      />
    </div>
  );
}

function Stat({ label, value }: { label: string; value: string }) {
  return (
    <div style={{ textAlign: 'center' }}>
      <div style={{ fontSize: 11, color: 'var(--color-text-tertiary)', letterSpacing: '.04em', textTransform: 'uppercase', marginBottom: 4 }}>{label}</div>
      <div style={{ fontFamily: 'var(--font-display)', fontSize: 18, fontWeight: 700, color: 'var(--color-text-primary)', fontVariantNumeric: 'tabular-nums' }}>{value}</div>
    </div>
  );
}
