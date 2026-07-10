/**
 * JobManagementPage · 岗位管理
 */

import { useState } from 'react';
import { Button, App as AntApp, Empty, Skeleton, message } from 'antd';
import { DeleteOutlined, SettingOutlined } from '@ant-design/icons';
import { useQuery, useQueryClient, useMutation } from '@tanstack/react-query';

import { PageContainer } from '@/components/layout/PageContainer';
import { StatusTag } from '@/components/common/StatusTag';
import { ErrorState } from '@/components/common/ErrorState';

import { JobFilter } from '@/components/jobs/JobFilter';
import { NewJobDropdown } from '@/components/jobs/NewJobDropdown';
import { JobTable } from '@/components/jobs/JobTable';
import { JobFormModal } from '@/components/jobs/JobFormModal';
import { JobDetailDrawer } from '@/components/jobs/JobDetailDrawer';

import { jobApi } from '@/api/jobApi';
import type { JobQuery, JobCreatePayload, JobDetail } from '@/types/job';

import styles from './JobManagementPage.module.css';

const DEFAULT_QUERY: JobQuery = {
  pageNum: 1,
  pageSize: 20,
};

export function JobManagementPage() {
  const qc = useQueryClient();
  const { modal } = AntApp.useApp();

  const [query, setQuery] = useState<JobQuery>(DEFAULT_QUERY);
  const [draftQuery, setDraftQuery] = useState<JobQuery>(DEFAULT_QUERY);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [formOpen, setFormOpen] = useState(false);
  const [editId, setEditId] = useState<number | null>(null);
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailId, setDetailId] = useState<number | null>(null);

  const listQ = useQuery({
    queryKey: ['jobs', 'list', query],
    queryFn: () => jobApi.list(query),
    staleTime: 30_000,
  });

  // Detail data is shared by the detail drawer (view) and the edit modal.
  // When editing, fetch by editId; otherwise by detailId (view drawer).
  const activeJobId = formOpen && editId != null ? editId : detailId;
  const detailQ = useQuery({
    queryKey: ['jobs', 'detail', activeJobId],
    queryFn: () => jobApi.getDetail(activeJobId!),
    enabled: activeJobId != null && (detailOpen || formOpen),
    staleTime: 30_000,
  });

  const invalidate = () => qc.invalidateQueries({ queryKey: ['jobs', 'list'] });

  const createMut = useMutation({
    mutationFn: (payload: JobCreatePayload) => jobApi.create(payload),
    onSuccess: () => {
      message.success('岗位已创建');
      setFormOpen(false);
      setEditId(null);
      invalidate();
    },
  });

  const updateMut = useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: Partial<JobCreatePayload> }) =>
      jobApi.update(id, payload),
    onSuccess: () => {
      message.success('岗位已更新');
      setFormOpen(false);
      setEditId(null);
      invalidate();
    },
  });

  const statusMut = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) =>
      jobApi.updateStatus(id, { status }),
    onSuccess: (_d, vars) => {
      message.success(`岗位状态已更新为 ${vars.status}`);
      invalidate();
    },
  });

  const deleteMut = useMutation({
    mutationFn: (id: number) => jobApi.delete(id),
    onSuccess: () => {
      message.success('岗位已删除');
      setSelectedRowKeys([]);
      invalidate();
    },
  });

  const batchDeleteMut = useMutation({
    mutationFn: (ids: number[]) => jobApi.batchDelete(ids),
    onSuccess: (n) => {
      message.success(`已删除 ${n ?? selectedRowKeys.length} 个岗位`);
      setSelectedRowKeys([]);
      invalidate();
    },
  });

  const onSearch = () => setQuery({ ...draftQuery, pageNum: 1 });
  const onReset = () => {
    setDraftQuery(DEFAULT_QUERY);
    setQuery(DEFAULT_QUERY);
  };
  const onPaginationChange = (pageNum: number, pageSize: number) =>
    setQuery((prev) => ({ ...prev, pageNum, pageSize }));

  const onView = (id: number) => {
    setDetailId(id);
    setDetailOpen(true);
  };
  const onEdit = (id: number) => {
    setEditId(id);
    setFormOpen(true);
  };
  const onManualCreate = () => {
    setEditId(null);
    setFormOpen(true);
  };
  const onDelete = (id: number) => deleteMut.mutate(id);

  const onBatchDelete = () => {
    modal.confirm({
      title: '批量删除岗位',
      content: `确定删除选中的 ${selectedRowKeys.length} 个岗位？此操作不可恢复（软删）。`,
      okText: '删除',
      cancelText: '取消',
      okButtonProps: { danger: true },
      onOk: () => batchDeleteMut.mutateAsync(selectedRowKeys.map(Number)),
    });
  };

  const onStatusChange = (id: number, payload: { status: string }) =>
    statusMut.mutate({ id, status: payload.status });

  const onFormSubmit = (payload: JobCreatePayload) => {
    if (editId != null) updateMut.mutate({ id: editId, payload });
    else createMut.mutate(payload);
  };

  const detail: JobDetail | null = detailQ.data ?? null;
  const isEmpty = !listQ.isLoading && (listQ.data?.list?.length ?? 0) === 0;
  const hasFilter =
    !!draftQuery.keyword ||
    !!draftQuery.recruitmentType ||
    !!draftQuery.jobCategory ||
    !!draftQuery.status;

  return (
    <PageContainer
      title="岗位管理"
      description="统一管理岗位 JD、招聘状态和 AI 标签"
      extra={
        <div className={styles.toolbar}>
          <StatusTag tone="brand" outlined>
            {listQ.data?.total ?? 0} 个岗位
          </StatusTag>
          <Button
            icon={<SettingOutlined />}
            onClick={() => message.info('表头配置：Phase 11 精修时实现 localStorage 持久化')}
          >
            配置表头
          </Button>
          <Button
            danger
            icon={<DeleteOutlined />}
            disabled={selectedRowKeys.length === 0}
            loading={batchDeleteMut.isPending}
            onClick={onBatchDelete}
          >
            批量删除{selectedRowKeys.length > 0 ? ` (${selectedRowKeys.length})` : ''}
          </Button>
          <NewJobDropdown onManualCreate={onManualCreate} />
        </div>
      }
    >
      <JobFilter
        value={draftQuery}
        onChange={setDraftQuery}
        onSearch={onSearch}
        onReset={onReset}
      />

      <div className={styles.tableWrap}>
        {listQ.isError ? (
          <ErrorState
            description={String((listQ.error as Error)?.message ?? '加载失败')}
            onRetry={() => listQ.refetch()}
          />
        ) : listQ.isLoading && !listQ.data ? (
          <Skeleton active paragraph={{ rows: 6 }} />
        ) : isEmpty ? (
          <div className={styles.empty}>
            <Empty
              image={Empty.PRESENTED_IMAGE_SIMPLE}
              description={
                <span style={{ color: 'var(--color-text-secondary)', fontSize: 13 }}>
                  {hasFilter ? '没有符合条件的岗位' : '暂无岗位，可通过 AI 创建第一个岗位'}
                </span>
              }
            >
              <NewJobDropdown onManualCreate={onManualCreate} />
            </Empty>
          </div>
        ) : (
          <JobTable
            data={listQ.data?.list ?? []}
            loading={listQ.isFetching}
            total={listQ.data?.total ?? 0}
            pageNum={listQ.data?.page ?? 1}
            pageSize={listQ.data?.pageSize ?? 20}
            selectedRowKeys={selectedRowKeys}
            onSelectionChange={setSelectedRowKeys}
            onPaginationChange={onPaginationChange}
            onView={onView}
            onEdit={onEdit}
            onStatus={onStatusChange}
            onDelete={onDelete}
          />
        )}
      </div>

      <JobFormModal
        open={formOpen}
        isEdit={editId != null}
        submitting={createMut.isPending || updateMut.isPending}
        onCancel={() => {
          setFormOpen(false);
          setEditId(null);
        }}
        onSubmit={onFormSubmit}
        initial={
          detailQ.data && editId === detailQ.data.id
            ? {
                title: detailQ.data.title,
                recruitmentType: detailQ.data.recruitmentType,
                jobCategory: detailQ.data.jobCategory,
                status: detailQ.data.status,
                department: detailQ.data.department,
                headcount: detailQ.data.headcount,
                salaryMin: detailQ.data.salaryMin,
                salaryMax: detailQ.data.salaryMax,
                jobDescription: detailQ.data.jobDescription,
                jobRequirement: detailQ.data.jobRequirement,
              }
            : undefined
        }
      />

      <JobDetailDrawer
        open={detailOpen}
        loading={detailQ.isLoading}
        detail={detail}
        onClose={() => {
          setDetailOpen(false);
          setDetailId(null);
        }}
      />
    </PageContainer>
  );
}
