/**
 * AI 评估报告 · 胜任力雷达图（ECharts）
 * 6 维固定顺序：经验匹配 / 岗位技能 / 数据分析能力 / 团队管理 / 业务理解 / 文化匹配
 * 缺失维度自动补 0。
 */

import ReactECharts from 'echarts-for-react';
import type { AiEvaluationReport } from '@/types/evaluation';

export interface CompetencyRadarProps {
  radar: AiEvaluationReport['radar'];
  height?: number;
}

const DEFAULT_DIMS = [
  '经验匹配',
  '岗位技能',
  '数据分析能力',
  '团队管理',
  '业务理解',
  '文化匹配',
];

export function CompetencyRadar({ radar, height = 320 }: CompetencyRadarProps) {
  const indicators = DEFAULT_DIMS.map((name) => ({ name, max: 100 }));
  const values = DEFAULT_DIMS.map((name) => radar?.[name] ?? 0);

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: '#0F172A',
      borderWidth: 0,
      textStyle: { color: '#F8FAF9', fontSize: 12 },
      formatter: () => {
        const rows = values
          .map((v, i) => `<div>${DEFAULT_DIMS[i]}：<b>${v}</b></div>`)
          .join('');
        return `<div style="font-weight:600;margin-bottom:4px">胜任力分布</div>${rows}`;
      },
    },
    radar: {
      indicator: indicators,
      center: ['50%', '52%'],
      radius: '68%',
      axisName: {
        color: '#4B5563',
        fontSize: 12,
        fontWeight: 500,
      },
      splitArea: {
        areaStyle: {
          color: ['rgba(46,125,91,.03)', 'rgba(46,125,91,.05)'],
          shadowBlur: 0,
        },
      },
      axisLine: { lineStyle: { color: '#E5EBE7' } },
      splitLine: { lineStyle: { color: '#F0F4F1' } },
    },
    series: [
      {
        type: 'radar',
        symbol: 'circle',
        symbolSize: 6,
        data: [
          {
            value: values,
            name: '胜任力',
            lineStyle: { color: '#2E7D5B', width: 2 },
            itemStyle: { color: '#2E7D5B' },
            areaStyle: {
              color: {
                type: 'linear',
                x: 0, y: 0, x2: 0, y2: 1,
                colorStops: [
                  { offset: 0, color: 'rgba(46,125,91,.32)' },
                  { offset: 1, color: 'rgba(46,125,91,.08)' },
                ],
              },
            },
          },
        ],
      },
    ],
  };

  return (
    <ReactECharts
      option={option}
      style={{ height, width: '100%' }}
      opts={{ renderer: 'svg' }}
      notMerge
      lazyUpdate
    />
  );
}