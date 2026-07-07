/**
 * CandidateManagementPage · 候选人管理 + 简历导入 + Mock AI 评估。Phase 7 + Phase 10
 *
 * - 列表 / 筛选 / 分页：调用 candidateApi.list()
 * - 导入：调用 resumeApi.import()（multipart），导入成功后自动刷新
 * - 评估：调用 candidateApi.startEvaluation()（返回 StartEvaluationResp），完成后自动打开报告 Drawer
 * - 报告详情：调用 AiReportDrawer
 * - 安排面试：调用 interviewApi.create()（Phase 10 接入）
 * - 移入人才池：调用 talentPoolApi.addFromCandidate()（Phase 10 接入）
 */

import { useState } from 'react';
import { Button, App as AntApp, Empty, Form, Modal, Select, DatePicker, Input, Skeleton, message } from 'antd';
import { UploadOutlined, DeleteOutlined } from '@ant-design/icons';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';

import { PageContainer } from '@/components/layout/PageContainer';
import { StatusTag } from '@/components/common/StatusTag';
import { ErrorState } from '@/components/common/ErrorState';
import { ThirdPartyNotice } from '@/components/candidates/ThirdPartyNotice';
import { CandidateFilter } from '@/components/candidates/CandidateFilter';
import { CandidateTable } from '@/components/candidates/CandidateTable';
import { ResumeImportDialog } from '@/components/candidates/ResumeImportDialog';

import { candidateApi } from '@/api/candidateApi';
import { jobApi } from '@/api/jobApi';
import { interviewApi } from '@/api/interviewApi';
import { talentPoolApi } from '@/api/talentPoolApi';
import { AiReportDrawer } from '@/components/reports/AiReportDrawer';
import { InterviewRoundOptions, InterviewStatusOptions } from '@/types/enums';
import type { CandidateQuery } from '@/types/candidate';
import type { Job } from '@/types/job';
import type {
  InterviewCreatePayload,
  InterviewRoundCode,
  InterviewStatusCode,
} from '@/types/interview';

import styles from './CandidateManagementPage.module.css';

const DEFAULT_QUERY: CandidateQuery = { pageNum: 1, pageSize: 20 };

export function CandidateManagementPage() {
  const qc = useQueryClient();
  const { modal } = AntApp.useApp();

  const [query, setQuery] = useState<CandidateQuery>(DEFAULT_QUERY);
  const [draftQuery, setDraftQuery] = useState<CandidateQuery>(DEFAULT_QUERY);
  const [importOpen, setImportOpen] = useState(false);

  /** Phase 10：安排面试 Modal 状态 */
  const [interviewModal, setInterviewModal] = useState<{
    open: boolean;
    candidateId: number | null;
    candidateName: string | null;
    defaultJobId: number | null;
  }>({ open: false, candidateId: null, candidateName: null, defaultJobId: null });

  /** Phase 8：报告 drawer 状态 */
  const [reportDrawer, setReportDrawer] = useState<{
    open: boolean;
    candidateId: number | null;
    candidateName: string | null;
  }>({ open: false, candidateId: null, candidateName: null });

  /* ---------- 数据 ---------- */
  const listQ = useQuery({
    queryKey: ['candidates', 'list', query],
    queryFn: () => candidateApi.list(query),
    staleTime: 30_000,
  });

  // 导入 + 目标岗位下拉都依赖 jobs 列表（后端 @Max(100) 限制 pageSize）
  const jobsQ = useQuery({
    queryKey: ['jobs', 'list', { pageNum: 1, pageSize: 100 }],
    queryFn: () => jobApi.list({ pageNum: 1, pageSize: 100 }),
    staleTime: 60_000,
  });

  /* ---------- mutations ---------- */
  const invalidate = () => qc.invalidateQueries({ queryKey: ['candidates', 'list'] });
  const invalidateAll = () => {
    qc.invalidateQueries({ queryKey: ['candidates', 'list'] });
    qc.invalidateQueries({ queryKey: ['interviews', 'list'] });
    qc.invalidateQueries({ queryKey: ['talent-pool', 'list'] });
  };

  const deleteMut = useMutation({
    mutationFn: (id: number) => candidateApi.delete(id),
    onSuccess: () => { message.success('候选人已删除'); invalidate(); },
  });

  const evaluateMut = useMutation({
    mutationFn: (id: number) => candidateApi.startEvaluation(id),
    onSuccess: (resp, candidateId) => {
      message.success(
        `AI 评估完成 · 评分 ${resp.score} · 等级 ${resp.grade} · 报告 ${resp.reportNo}`,
      );
      invalidate();
      // Phase 8：评估完成后自动打开报告 drawer
      const target = listQ.data?.list.find((c) => c.id === candidateId);
      setReportDrawer({
        open: true,
        candidateId,
        candidateName: target?.name ?? null,
      });
      qc.invalidateQueries({ queryKey: ['ai-report'] });
    },
    onError: () => {
      /* error already toasted by axios interceptor */
    },
  });

  const createInterviewMut = useMutation({
    mutationFn: (payload: InterviewCreatePayload) => interviewApi.create(payload),
    onSuccess: () => {
      message.success('面试已安排');
      invalidateAll();
      setInterviewModal((s) => ({ ...s, open: false }));
    },
  });

  const moveToPoolMut = useMutation({
    mutationFn: (id: number) => talentPoolApi.addFromCandidate(id, { remark: '从候选人管理移入' }),
    onSuccess: () => { message.success('已移入人才池'); invalidateAll(); },
  });

  /* ---------- handlers ---------- */
  const onSearch = () => setQuery({ ...draftQuery, pageNum: 1 });
  const onReset = () => { setDraftQuery(DEFAULT_QUERY); setQuery(DEFAULT_QUERY); };
  const onPaginationChange = (pageNum: number, pageSize: number) =>
    setQuery((prev) => ({ ...prev, pageNum, pageSize }));

  const onViewReport = (id: number) => {
    const target = listQ.data?.list.find((c) => c.id === id);
    setReportDrawer({
      open: true,
      candidateId: id,
      candidateName: target?.name ?? null,
    });
  };
  const onEvaluate = (id: number) => evaluateMut.mutate(id);
  const onInterview = (id: number) => {
    const target = listQ.data?.list.find((c) => c.id === id);
    setInterviewModal({
      open: true,
      candidateId: id,
      candidateName: target?.name ?? null,
      defaultJobId: target?.targetJobId ?? null,
    });
  };
  const onMoveToPool = (id: number) => {
    const target = listQ.data?.list.find((c) => c.id === id);
    modal.confirm({
      title: '移入人才池',
      content: `确定将候选人「${target?.name ?? `#${id}`}」移入人才池？`,
      okText: '移入',
      cancelText: '取消',
      onOk: () => moveToPoolMut.mutateAsync(id),
    });
  };
  const onDelete = (id: number) => {
    modal.confirm({
      title: '删除候选人',
      content: `确定删除候选人 #${id}？此操作不可恢复（软删）。`,
      okText: '删除', cancelText: '取消', okButtonProps: { danger: true },
      onOk: () => deleteMut.mutateAsync(id),
    });
  };

  const isEmpty = !listQ.isLoading && (listQ.data?.list?.length ?? 0) === 0;
  const hasFilter = !!draftQuery.keyword || !!draftQuery.status || !!draftQuery.evaluationGrade || !!draftQuery.targetJobId;

  return (
    <PageContainer
      title="候选人管理"
      description="候选人列表 · 简历批量导入 · Mock AI 评估触发"
      extra={
        <div className={styles.toolbar}>
          <StatusTag tone="brand" outlined>
            {listQ.data?.total ?? 0} 个候选人
          </StatusTag>
          <Button
            danger
            icon={<DeleteOutlined />}
            disabled
            title="Phase 9 接入"
          >
            批量删除
          </Button>
          <Button
            type="primary"
            icon={<UploadOutlined />}
            onClick={() => setImportOpen(true)}
          >
            导入简历
          </Button>
        </div>
      }
    >
      <ThirdPartyNotice />

      <div className={styles.filterWrap}>
        <CandidateFilter
          value={draftQuery}
          onChange={setDraftQuery}
          onSearch={onSearch}
          onReset={onReset}
        />
      </div>

      <div className={styles.tableWrap}>
        {listQ.isError ? (
          <ErrorState description={String((listQ.error as Error)?.message ?? '加载失败')} onRetry={() => listQ.refetch()} />
        ) : listQ.isLoading && !listQ.data ? (
          <Skeleton active paragraph={{ rows: 6 }} />
        ) : isEmpty ? (
          <div className={styles.empty}>
            <Empty
              image={Empty.PRESENTED_IMAGE_SIMPLE}
              description={
                <span style={{ color: 'var(--color-text-secondary)', fontSize: 13 }}>
                  {hasFilter ? '没有符合条件的候选人' : '暂无候选人，可通过「导入简历」快速创建第一批'}
                </span>
              }
            >
              <Button type="primary" icon={<UploadOutlined />} onClick={() => setImportOpen(true)}>
                导入第一份简历
              </Button>
            </Empty>
          </div>
        ) : (
          <CandidateTable
            data={listQ.data?.list ?? []}
            loading={listQ.isFetching}
            total={listQ.data?.total ?? 0}
            pageNum={listQ.data?.page ?? 1}
            pageSize={listQ.data?.pageSize ?? 20}
            onPaginationChange={onPaginationChange}
            onViewReport={onViewReport}
            onEvaluate={onEvaluate}
            onInterview={onInterview}
            onMoveToPool={onMoveToPool}
            onDelete={onDelete}
          />
        )}
      </div>

      <ResumeImportDialog
        open={importOpen}
        jobs={jobsQ.data?.list ?? ([] as Job[])}
        onCancel={() => setImportOpen(false)}
        onSuccess={() => { invalidate(); /* auto refresh */ }}
      />

      {/* Phase 8：AI 评估报告 Drawer */}
      <AiReportDrawer
        open={reportDrawer.open}
        candidateId={reportDrawer.candidateId ?? undefined}
        candidateName={reportDrawer.candidateName ?? undefined}
        onClose={() => setReportDrawer((s) => ({ ...s, open: false }))}
      />

      {/* Phase 10：安排面试 Modal */}
      <InterviewScheduleModal
        open={interviewModal.open}
        candidateId={interviewModal.candidateId}
        candidateName={interviewModal.candidateName}
        defaultJobId={interviewModal.defaultJobId}
        jobs={jobsQ.data?.list ?? ([] as Job[])}
        submitting={createInterviewMut.isPending}
        onCancel={() => setInterviewModal((s) => ({ ...s, open: false }))}
        onSubmit={(payload) => createInterviewMut.mutate(payload)}
      />
    </PageContainer>
  );
}

/* ---------- 子组件：安排面试 Modal ---------- */

interface InterviewScheduleModalProps {
  open: boolean;
  candidateId: number | null;
  candidateName: string | null;
  defaultJobId: number | null;
  jobs: Job[];
  submitting: boolean;
  onCancel: () => void;
  onSubmit: (payload: InterviewCreatePayload) => void;
}

function InterviewScheduleModal(props: InterviewScheduleModalProps) {
  const { open, candidateId, candidateName, defaultJobId, jobs, submitting, onCancel, onSubmit } = props;
  const [form] = Form.useForm<{
    jobId: number;
    round: InterviewRoundCode;
    interviewTime: dayjs.Dayjs;
    status: InterviewStatusCode;
    interviewer?: string;
  }>();

  const jobOptions = jobs
    .filter((j) => j.status !== 'CLOSED' && j.status !== 'FINISHED')
    .map((j) => ({ value: j.id, label: `${j.title} · ${j.department}` }));

  const handleOk = async () => {
    if (!candidateId) return;
    const values = await form.validateFields();
    onSubmit({
      candidateId,
      jobId: values.jobId,
      round: values.round,
      interviewTime: values.interviewTime.toISOString(),
      status: values.status,
      interviewer: values.interviewer?.trim() || undefined,
    });
  };

  return (
    <Modal
      title={candidateName ? `为「${candidateName}」安排面试` : '安排面试'}
      open={open}
      onCancel={onCancel}
      onOk={handleOk}
      okText="安排"
      cancelText="取消"
      confirmLoading={submitting}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        preserve={false}
        initialValues={{
          round: 'FIRST_ROUND',
          status: 'TO_SCHEDULE',
          interviewTime: dayjs().add(3, 'day').hour(10).minute(0).second(0),
          jobId: defaultJobId ?? undefined,
        }}
      >
        <Form.Item
          name="jobId"
          label="目标岗位"
          rules={[{ required: true, message: '请选择目标岗位' }]}
        >
          <Select
            showSearch
            optionFilterProp="label"
            placeholder="选择目标岗位"
            options={jobOptions}
          />
        </Form.Item>
        <Form.Item
          name="round"
          label="面试轮次"
          rules={[{ required: true, message: '请选择面试轮次' }]}
        >
          <Select options={InterviewRoundOptions} placeholder="选择面试轮次" />
        </Form.Item>
        <Form.Item
          name="status"
          label="面试状态"
          rules={[{ required: true, message: '请选择面试状态' }]}
        >
          <Select options={InterviewStatusOptions} placeholder="选择面试状态" />
        </Form.Item>
        <Form.Item
          name="interviewTime"
          label="面试时间"
          rules={[{ required: true, message: '请选择面试时间' }]}
        >
          <DatePicker
            showTime={{ minuteStep: 15, format: 'HH:mm' }}
            format="YYYY-MM-DD HH:mm"
            style={{ width: '100%' }}
          />
        </Form.Item>
        <Form.Item name="interviewer" label="面试官">
          <Input placeholder="如：张经理 / 王总监" maxLength={50} />
        </Form.Item>
      </Form>
    </Modal>
  );
}
