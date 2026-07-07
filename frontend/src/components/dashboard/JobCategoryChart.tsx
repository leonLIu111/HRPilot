import ReactECharts from 'echarts-for-react';
import type { JobCategoryDistribution } from '@/types/dashboard';

export interface JobCategoryChartProps {
  data: JobCategoryDistribution[];
}

const CATEGORY_LABEL: Record<string, string> = {
  TECH: '技术',
  PRODUCT: '产品',
  DESIGN: '设计',
  MARKETING: '市场',
  SALES: '销售',
  HR: '人力资源',
  OPERATION: '运营',
  OTHER: '其他',
};

const PALETTE = ['#2E7D5B', '#6FBE9D', '#A8D0B8', '#4FA078', '#C58A26', '#3B82F6', '#8B5CF6', '#94A3B8'];

/** 岗位类别分布：ECharts donut · 内圈显示总数 · PLAN §11.7 */
export function JobCategoryChart({ data }: JobCategoryChartProps) {
  const total = data.reduce((s, d) => s + d.count, 0);

  const enriched = data.map((d, i) => ({
    name: CATEGORY_LABEL[d.category] ?? d.category,
    value: d.count,
    itemStyle: { color: PALETTE[i % PALETTE.length] },
  }));

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: '#0F172A',
      borderWidth: 0,
      textStyle: { color: '#F8FAF9', fontSize: 12 },
      formatter: (p: { name: string; value: number; percent: number }) =>
        `<div style="font-weight:600;margin-bottom:4px">${p.name}</div>
         <div>岗位数：<b>${p.value}</b></div>
         <div>占比：${p.percent}%</div>`,
    },
    legend: {
      orient: 'vertical',
      right: 16,
      top: 'middle',
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { color: '#4B5563', fontSize: 12 },
      formatter: (name: string) => {
        const item = enriched.find((d) => d.name === name);
        return `${name}  ${item?.value ?? 0}`;
      },
    },
    series: [
      {
        type: 'pie',
        radius: ['58%', '78%'],
        center: ['38%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderWidth: 2, borderColor: '#fff' },
        label: { show: false },
        labelLine: { show: false },
        emphasis: {
          scale: true,
          scaleSize: 6,
          itemStyle: { shadowBlur: 12, shadowColor: 'rgba(15,23,42,.18)' },
        },
        data: enriched,
      },
    ],
    graphic: [
      {
        type: 'text',
        left: '38%',
        top: '46%',
        style: {
          text: `${total}`,
          fill: '#0F172A',
          fontFamily: 'Manrope, sans-serif',
          fontWeight: 700,
          fontSize: 28,
          textAlign: 'center',
        },
      },
      {
        type: 'text',
        left: '38%',
        top: '60%',
        style: {
          text: '岗位总数',
          fill: '#98A2B3',
          fontFamily: 'Inter, sans-serif',
          fontSize: 11,
          letterSpacing: 1,
          textAlign: 'center',
        },
      },
    ],
  };

  return (
    <ReactECharts
      option={option}
      style={{ height: 280, width: '100%' }}
      opts={{ renderer: 'svg' }}
      notMerge
      lazyUpdate
    />
  );
}
