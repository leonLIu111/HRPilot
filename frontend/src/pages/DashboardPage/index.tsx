/**
 * DashboardPage · 数据中心
 *
 * - 数据：5 个端点通过 React Query 获取，DateRange 触发 refetch
 * - 视觉：8 KPI + 4 chart；Loading/Empty/Error 三态由 React Query 状态统一处理
 * - 错误不白屏：每个区块有独立 loading / error fallback
 */

import { useState } from 'react';
import type { ReactNode } from 'react';
import { DatePicker, Button, Tooltip, Skeleton } from 'antd';
import { ReloadOutlined, FilterOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';

import { PageContainer } from '@/components/layout/PageContainer';
import { StatusTag } from '@/components/common/StatusTag';
import { ErrorState } from '@/components/common/ErrorState';
import { EmptyState } from '@/components/common/EmptyState';

import { KpiCard, type KpiTone } from '@/components/dashboard/KpiCard';
import { ChartCard } from '@/components/dashboard/ChartCard';
import { RecruitmentFunnel } from '@/components/dashboard/RecruitmentFunnel';
import { DepartmentProgressList } from '@/components/dashboard/DepartmentProgress';
import { TrendChart } from '@/components/dashboard/TrendChart';
import { JobCategoryChart } from '@/components/dashboard/JobCategoryChart';

import { dashboardApi } from '@/api/dashboardApi';
import type { DateRangeQuery, Overview } from '@/types/dashboard';

import styles from './DashboardPage.module.css';

const { RangePicker } = DatePicker;

const DEFAULT_RANGE: [Dayjs, Dayjs] = [
  dayjs('2026-01-01'),
  dayjs('2026-12-31'),
];

interface KpiSpec {
  key: keyof Overview;
  label: string;
  unit: string;
  tone: KpiTone;
  icon: string;
  precision?: number;
}

const KPI_SPECS: KpiSpec[] = [
  { key: 'talentPoolTotal',       label: '人才库总数',     unit: '人', tone: 'brand',   icon: '◉', precision: 0 },
  { key: 'interviewCount',        label: '参与面试人数',   unit: '人', tone: 'mint',    icon: '☷', precision: 0 },
  { key: 'offerJobCount',         label: 'Offer 岗位数',   unit: '个', tone: 'info',    icon: '✦', precision: 0 },
  { key: 'onboardedCount',        label: '入职数',         unit: '人', tone: 'success', icon: '✓', precision: 0 },
  { key: 'hireCompletionRate',    label: '招聘完成率',     unit: '%',  tone: 'brand',   icon: '◐', precision: 1 },
  { key: 'keyHireCompletionRate', label: '关键岗位完成率', unit: '%',  tone: 'warning', icon: '★', precision: 1 },
  { key: 'arrivalRate',           label: '到岗率',         unit: '%',  tone: 'success', icon: '→', precision: 1 },
  { key: 'hireConversionRate',    label: '入职转化率',     unit: '%',  tone: 'brand',   icon: '∝', precision: 1 },
];

export function DashboardPage() {
  const [range, setRange] = useState<[Dayjs, Dayjs]>(DEFAULT_RANGE);
  const [refreshTick, setRefreshTick] = useState(0);

  const query: DateRangeQuery = {
    startDate: range[0].format('YYYY-MM-DD'),
    endDate: range[1].format('YYYY-MM-DD'),
  };

  const overview = useQuery({
    queryKey: ['dashboard', 'overview', query, refreshTick],
    queryFn: () => dashboardApi.overview(query),
    staleTime: 30_000,
  });

  const trend = useQuery({
    queryKey: ['dashboard', 'trend', query, refreshTick],
    queryFn: () => dashboardApi.candidateTrend(query),
    staleTime: 30_000,
  });

  const funnel = useQuery({
    queryKey: ['dashboard', 'funnel', query, refreshTick],
    queryFn: () => dashboardApi.funnel(query),
    staleTime: 30_000,
  });

  const category = useQuery({
    queryKey: ['dashboard', 'category', query, refreshTick],
    queryFn: () => dashboardApi.jobCategoryDistribution(query),
    staleTime: 30_000,
  });

  const dept = useQuery({
    queryKey: ['dashboard', 'dept', refreshTick],
    queryFn: () => dashboardApi.departmentProgress(),
    staleTime: 30_000,
  });

  const isFirstLoading =
    overview.isLoading && trend.isLoading && funnel.isLoading && category.isLoading && dept.isLoading;

  return (
    <PageContainer
      title="数据中心"
      description="实时查看招聘流程、候选人转化和关键岗位进度"
      extra={
        <div className={styles.toolbar}>
          <Tooltip title="按日期区间筛选（后端 SQL 透传）">
            <FilterOutlined style={{ color: 'var(--color-text-tertiary)' }} />
          </Tooltip>
          <RangePicker
            value={range}
            onChange={(v) => {
              if (v && v[0] && v[1]) setRange([v[0], v[1]]);
            }}
            allowClear={false}
            size="middle"
          />
          <Button
            icon={<ReloadOutlined />}
            onClick={() => setRefreshTick((t) => t + 1)}
            loading={overview.isFetching || trend.isFetching || funnel.isFetching || category.isFetching}
          >
            刷新
          </Button>
        </div>
      }
    >
      <section className={styles.section}>
        <header className={styles.sectionHead}>
          <div>
            <h2 className={styles.sectionTitle}>招聘核心指标</h2>
            <p className={styles.sectionDesc}>
              按 <code className={styles.code}>PLAN §10.1</code> 锁定口径 · 区间内实时聚合
            </p>
          </div>
          <StatusTag tone="brand" outlined>
            {query.startDate} ~ {query.endDate}
          </StatusTag>
        </header>

        <div className={styles.kpiGrid}>
          {KPI_SPECS.map((spec) => (
            <KpiCard
              key={spec.key}
              label={spec.label}
              unit={spec.unit}
              tone={spec.tone}
              icon={<span className={styles.kpiIcon}>{spec.icon}</span>}
              loading={overview.isLoading}
              precision={spec.precision}
              value={overview.data ? overview.data[spec.key] : 0}
              delta={kpiDelta(spec.key)}
            />
          ))}
        </div>
      </section>

      <section className={styles.chartsRow}>
        <ChartCard
          title="候选人新增趋势"
          description="按日分桶统计 miaopin_candidate.created_at"
          extra={<StatusTag tone="neutral" outlined>日维度</StatusTag>}
          loading={trend.isLoading}
          fallbackHeight={360}
        >
          {trend.isError ? (
            <ErrorState description={String((trend.error as Error)?.message ?? '加载失败')} onRetry={() => trend.refetch()} />
          ) : !trend.data || trend.data.length === 0 ? (
            <EmptyState variant="data" title="所选区间无新增候选人" />
          ) : (
            <TrendChart data={trend.data} />
          )}
        </ChartCard>

        <ChartCard
          title="招聘漏斗"
          description="投递 → 初筛 → 一面 → 二面 → Offer → 入职"
          extra={<StatusTag tone="neutral" outlined>6 段</StatusTag>}
          loading={funnel.isLoading}
          fallbackHeight={360}
        >
          {funnel.isError ? (
            <ErrorState description={String((funnel.error as Error)?.message ?? '加载失败')} onRetry={() => funnel.refetch()} />
          ) : !funnel.data ? (
            <Skeleton.Node active style={{ width: '100%', height: 320, borderRadius: 12 }}><span /></Skeleton.Node>
          ) : (
            <RecruitmentFunnel data={funnel.data} />
          )}
        </ChartCard>
      </section>

      <section className={styles.chartsRow}>
        <ChartCard
          title="岗位类别分布"
          description="按 miaopin_job.category GROUP BY（仅未软删岗位）"
          extra={<StatusTag tone="neutral" outlined>饼图</StatusTag>}
          loading={category.isLoading}
          fallbackHeight={320}
        >
          {category.isError ? (
            <ErrorState description={String((category.error as Error)?.message ?? '加载失败')} onRetry={() => category.refetch()} />
          ) : !category.data || category.data.length === 0 ? (
            <EmptyState variant="data" title="暂无岗位" />
          ) : (
            <JobCategoryChart data={category.data} />
          )}
        </ChartCard>

        <ChartCard
          title="部门岗位招聘完成率"
          description="已入职 HC / 总 HC，按 department 分组"
          extra={<StatusTag tone="neutral" outlined>横向条</StatusTag>}
          loading={dept.isLoading}
          fallbackHeight={320}
        >
          {dept.isError ? (
            <ErrorState description={String((dept.error as Error)?.message ?? '加载失败')} onRetry={() => dept.refetch()} />
          ) : (
            <DepartmentProgressList data={dept.data ?? []} loading={dept.isFetching && !dept.data} />
          )}
        </ChartCard>
      </section>

      {isFirstLoading && (
        <div className={styles.firstLoadingHint}>
          数据中心初始化中 · 后端 H2 + Spring Boot
        </div>
      )}
    </PageContainer>
  );
}

function kpiDelta(key: keyof Overview): ReactNode {
  switch (key) {
    case 'talentPoolTotal':       return <>区间内人才池净增条目</>;
    case 'interviewCount':        return <>面试过的候选人数</>;
    case 'offerJobCount':         return <>已发出 Offer 的岗位数</>;
    case 'onboardedCount':        return <>已入职的候选人</>;
    case 'hireCompletionRate':    return <>已入职 HC / 总 HC</>;
    case 'keyHireCompletionRate': return <>仅含 is_key_position = true</>;
    case 'arrivalRate':           return <>ONBOARDED / OFFERED</>;
    case 'hireConversionRate':    return <>ONBOARDED / 面试候选人</>;
    default:                      return null;
  }
}