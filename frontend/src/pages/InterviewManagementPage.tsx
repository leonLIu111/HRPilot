/**
 * 面试管理 · 列表 + 状态编辑 + 移入人才池。Phase 9
 */

import { useState } from 'react';
import { Button, Empty, Skeleton, App as AntApp, message } from 'antd';
import { CalendarOutlined } from '@ant-design/icons';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';

import { PageContainer } from '@/components/layout/PageContainer';
import { StatusTag } from '@/components/common/StatusTag';
import { ErrorState } from '@/components/common/ErrorState';
import { InterviewFilter } from '@/components/interviews/InterviewFilter';
import { InterviewTable } from '@/components/interviews/InterviewTable';
import { InterviewStatusEditor } from '@/components/interviews/InterviewStatusEditor';
import { AiReportDrawer } from '@/components/reports/AiReportDrawer';

import { interviewApi } from '@/api/interviewApi';
import { talentPoolApi } from '@/api/talentPoolApi';
import type { InterviewQuery } from '@/types/interview';

const DEFAULT_QUERY: InterviewQuery = { pageNum: 1, pageSize: 20 };

export function InterviewManagementPage() {
  const qc = useQueryClient();
  const { modal } = AntApp.useApp();

  const [query, setQuery] = useState<InterviewQuery>(DEFAULT_QUERY);
  const [draftQuery, setDraftQuery] = useState<InterviewQuery>(DEFAULT_QUERY);

  const [editorOpen, setEditorOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);

  const [reportDrawer, setReportDrawer] = useState<{
    open: boolean;
    candidateId: number | null;
    candidateName: string | null;
  }>({ open: false, candidateId: null, candidateName: null });

  /* ---------- 数据 ---------- */
  const listQ = useQuery({
    queryKey: ['interviews', 'list', query],
    queryFn: () => interviewApi.list(query),
    staleTime: 30_000,
  });

  const editingQ = useQuery({
    queryKey: ['interview', editingId],
    queryFn: () => interviewApi.getDetail(editingId as number),
    enabled: !!editingId && editorOpen,
    staleTime: 30_000,
  });

  /* ---------- mutations ---------- */
  const invalidate = () => {
    qc.invalidateQueries({ queryKey: ['interviews', 'list'] });
    qc.invalidateQueries({ queryKey: ['candidates', 'list'] });
  };

  const deleteMut = useMutation({
    mutationFn: (id: number) => interviewApi.delete(id),
    onSuccess: () => { message.success('面试记录已删除'); invalidate(); },
  });

  const moveToPoolMut = useMutation({
    mutationFn: (candidateId: number) => talentPoolApi.addFromCandidate(candidateId, {
      remark: '从面试管理移入',
    }),
    onSuccess: () => { message.success('已移入人才池'); invalidate(); },
  });

  /* ---------- handlers ---------- */
  const onSearch = () => setQuery({ ...draftQuery, pageNum: 1 });
  const onReset = () => { setDraftQuery(DEFAULT_QUERY); setQuery(DEFAULT_QUERY); };
  const onPaginationChange = (pageNum: number, pageSize: number) =>
    setQuery((prev) => ({ ...prev, pageNum, pageSize }));

  const onEdit = (id: number) => {
    setEditingId(id);
    setEditorOpen(true);
  };
  const onDelete = (id: number) => {
    modal.confirm({
      title: '删除面试',
      content: `确定删除面试 #${id}？此操作不可恢复（软删）。`,
      okText: '删除', cancelText: '取消', okButtonProps: { danger: true },
      onOk: () => deleteMut.mutateAsync(id),
    });
  };
  const onMoveToPool = (_interviewId: number, candidateId: number) => {
    modal.confirm({
      title: '移入人才池',
      content: '确定将该候选人移入人才池？',
      okText: '移入', cancelText: '取消',
      onOk: () => moveToPoolMut.mutateAsync(candidateId),
    });
  };

  const isEmpty = !listQ.isLoading && (listQ.data?.list?.length ?? 0) === 0;
  const hasFilter = !!draftQuery.candidateName || !!draftQuery.jobName
    || !!draftQuery.status || !!draftQuery.entryStatus;

  return (
    <PageContainer
      title="面试管理"
      description="面试列表 · 状态流转 · Offer + 入职联动"
      extra={
        <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
          <StatusTag tone="brand" outlined>
            {listQ.data?.total ?? 0} 条面试
          </StatusTag>
          <Button icon={<CalendarOutlined />} disabled title="P1 接入">
            排期视图
          </Button>
        </div>
      }
    >
      <InterviewFilter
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
                {hasFilter ? '没有符合条件的面试记录' : '暂无面试记录，可在候选人管理中发起「安排面试」'}
              </span>
            }
          />
        </div>
      ) : (
        <InterviewTable
          data={listQ.data?.list ?? []}
          loading={listQ.isFetching}
          total={listQ.data?.total ?? 0}
          pageNum={listQ.data?.page ?? 1}
          pageSize={listQ.data?.pageSize ?? 20}
          onPaginationChange={onPaginationChange}
          onEdit={onEdit}
          onMoveToPool={onMoveToPool}
          onDelete={onDelete}
        />
      )}

      <InterviewStatusEditor
        open={editorOpen}
        interview={editingQ.data ?? null}
        onClose={() => setEditorOpen(false)}
        onSaved={invalidate}
      />

      <AiReportDrawer
        open={reportDrawer.open}
        candidateId={reportDrawer.candidateId ?? undefined}
        candidateName={reportDrawer.candidateName ?? undefined}
        onClose={() => setReportDrawer((s) => ({ ...s, open: false }))}
      />
    </PageContainer>
  );
}