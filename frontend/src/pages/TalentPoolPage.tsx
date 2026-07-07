/**
 * 人才池 · 列表 + 移出 + 查看 AI 报告。Phase 9
 */

import { useState } from 'react';
import { Empty, Skeleton, App as AntApp, message } from 'antd';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { PageContainer } from '@/components/layout/PageContainer';
import { StatusTag } from '@/components/common/StatusTag';
import { ErrorState } from '@/components/common/ErrorState';
import { TalentPoolFilter } from '@/components/talentPool/TalentPoolFilter';
import { TalentPoolTable } from '@/components/talentPool/TalentPoolTable';
import { AiReportDrawer } from '@/components/reports/AiReportDrawer';

import { talentPoolApi } from '@/api/talentPoolApi';
import type { TalentPoolQuery } from '@/types/talentPool';

const DEFAULT_QUERY: TalentPoolQuery = { pageNum: 1, pageSize: 20 };

export function TalentPoolPage() {
  const qc = useQueryClient();
  const { modal } = AntApp.useApp();

  const [query, setQuery] = useState<TalentPoolQuery>(DEFAULT_QUERY);
  const [draftQuery, setDraftQuery] = useState<TalentPoolQuery>(DEFAULT_QUERY);

  const [reportDrawer, setReportDrawer] = useState<{
    open: boolean;
    candidateId: number | null;
    candidateName: string | null;
  }>({ open: false, candidateId: null, candidateName: null });

  const listQ = useQuery({
    queryKey: ['talent-pool', 'list', query],
    queryFn: () => talentPoolApi.list(query),
    staleTime: 30_000,
  });

  const invalidate = () => {
    qc.invalidateQueries({ queryKey: ['talent-pool', 'list'] });
    qc.invalidateQueries({ queryKey: ['candidates', 'list'] });
  };

  const removeMut = useMutation({
    mutationFn: (id: number) => talentPoolApi.remove(id),
    onSuccess: () => { message.success('已移出人才池'); invalidate(); },
  });

  const onSearch = () => setQuery({ ...draftQuery, pageNum: 1 });
  const onReset = () => { setDraftQuery(DEFAULT_QUERY); setQuery(DEFAULT_QUERY); };
  const onPaginationChange = (pageNum: number, pageSize: number) =>
    setQuery((prev) => ({ ...prev, pageNum, pageSize }));

  const onViewReport = (candidateId: number, candidateName: string | null) => {
    setReportDrawer({ open: true, candidateId, candidateName });
  };
  const onViewResume = (latestResumeId: number | null) => {
    if (!latestResumeId) return;
    message.info(`简历 #${latestResumeId} 详情将在 P1 接入`);
  };
  const onRemove = (id: number, _candidateId: number) => {
    modal.confirm({
      title: '移出人才池',
      content: '确定将该候选人移出人才池？此操作不可恢复（软删）。',
      okText: '移出', cancelText: '取消', okButtonProps: { danger: true },
      onOk: () => removeMut.mutateAsync(id),
    });
  };

  const isEmpty = !listQ.isLoading && (listQ.data?.list?.length ?? 0) === 0;
  const hasFilter = !!draftQuery.candidateName || !!draftQuery.jobName || !!draftQuery.aiGrade;

  return (
    <PageContainer
      title="人才池"
      description="人才资产沉淀 · AI 评估等级 · 一键回捞"
      extra={
        <StatusTag tone="brand" outlined>
          {listQ.data?.total ?? 0} 位入库
        </StatusTag>
      }
    >
      <TalentPoolFilter
        value={draftQuery}
        onChange={setDraftQuery}
        onSearch={onSearch}
        onReset={onReset}
      />

      {listQ.isError ? (
        <ErrorState
          description={String((listQ.error as Error)?.message ?? '加载失败')}
          onRetry={() => listQ.refetch()}
        />
      ) : listQ.isLoading && !listQ.data ? (
        <Skeleton active paragraph={{ rows: 8 }} />
      ) : isEmpty ? (
        <div style={{
          minHeight: 360,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          background: 'var(--color-bg-card)',
          border: '1px solid var(--color-border-soft)',
          borderRadius: 'var(--radius-md)',
        }}>
          <Empty
            image={Empty.PRESENTED_IMAGE_SIMPLE}
            description={
              <span style={{ color: 'var(--color-text-secondary)', fontSize: 13 }}>
                {hasFilter ? '没有符合条件的人才' : '人才池为空，可从候选人 / 面试管理移入'}
              </span>
            }
          />
        </div>
      ) : (
        <TalentPoolTable
          data={listQ.data?.list ?? []}
          loading={listQ.isFetching}
          total={listQ.data?.total ?? 0}
          pageNum={listQ.data?.page ?? 1}
          pageSize={listQ.data?.pageSize ?? 20}
          onPaginationChange={onPaginationChange}
          onViewReport={onViewReport}
          onViewResume={onViewResume}
          onRemove={onRemove}
        />
      )}

      <AiReportDrawer
        open={reportDrawer.open}
        candidateId={reportDrawer.candidateId ?? undefined}
        candidateName={reportDrawer.candidateName ?? undefined}
        onClose={() => setReportDrawer((s) => ({ ...s, open: false }))}
      />
    </PageContainer>
  );
}