import { Table, Button, Tooltip, Popconfirm, Tag as AntdTag } from 'antd';
import type { TableColumnsType, TablePaginationConfig } from 'antd';
import {
  EyeOutlined,
  ThunderboltOutlined,
  CalendarOutlined,
  DatabaseOutlined,
  DeleteOutlined,
  PaperClipOutlined,
  FileTextOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { StatusTag } from '@/components/common/StatusTag';
import {
  CandidateStatusLabel,
  CandidateStatusTone,
  AiGradeLabel,
  AiGradeTone,
  CandidateSourceLabel,
} from '@/types/enums';
import type { Candidate } from '@/types/candidate';
import styles from './CandidateTable.module.css';

export interface CandidateTableProps {
  data: Candidate[];
  loading?: boolean;
  total: number;
  pageNum: number;
  pageSize: number;
  onPaginationChange: (pageNum: number, pageSize: number) => void;
  onViewReport: (id: number) => void;
  onEvaluate: (id: number) => void;
  onInterview: (id: number) => void;
  onMoveToPool: (id: number) => void;
  onDelete: (id: number) => void;
}

export function CandidateTable({
  data,
  loading,
  total,
  pageNum,
  pageSize,
  onPaginationChange,
  onViewReport,
  onEvaluate,
  onInterview,
  onMoveToPool,
  onDelete,
}: CandidateTableProps) {
  const columns: TableColumnsType<Candidate> = [
    {
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
      width: 140,
      render: (n: string) => <span className={styles.name}>{n}</span>,
    },
    {
      title: '当前状态',
      dataIndex: 'status',
      key: 'status',
      width: 110,
      render: (code: string) => (
        <StatusTag tone={CandidateStatusTone[code] ?? 'neutral'}>
          {CandidateStatusLabel[code] ?? code}
        </StatusTag>
      ),
    },
    {
      title: '目标岗位',
      dataIndex: 'appliedJobName',
      key: 'appliedJobName',
      width: 160,
      ellipsis: true,
      render: (n: string | null) => <span>{n ?? '—'}</span>,
    },
    {
      title: '求职岗位',
      dataIndex: 'source',
      key: 'source',
      width: 110,
      render: (s: string) => (
        <span style={{ color: 'var(--color-text-secondary)', fontSize: 12 }}>
          {CandidateSourceLabel[s] ?? s}
        </span>
      ),
    },
    {
      title: '简历',
      key: 'resume',
      width: 140,
      render: (_: unknown, record) => (
        <Tooltip title={record.resumeVersion > 0 ? `v${record.resumeVersion}` : '未上传'}>
          <span className={styles.resume}>
            <PaperClipOutlined style={{ color: 'var(--color-text-tertiary)' }} />
            <span>{record.resumeVersion > 0 ? `v${record.resumeVersion}` : '—'}</span>
          </span>
        </Tooltip>
      ),
    },
    {
      title: '联系方式',
      dataIndex: 'contact',
      key: 'contact',
      width: 200,
      ellipsis: true,
      render: (c: string | null) => (
        <span style={{ color: 'var(--color-text-secondary)' }}>{c ?? '—'}</span>
      ),
    },
    {
      title: 'AI 等级',
      dataIndex: 'evaluationGrade',
      key: 'evaluationGrade',
      width: 100,
      render: (g: string | null) =>
        g ? (
          <AntdTag style={{
            borderRadius: 999, fontWeight: 600, padding: '1px 10px',
            background: AiGradeTone[g] === 'success' ? 'var(--color-success-soft)' :
                        AiGradeTone[g] === 'warning' ? 'var(--color-warning-soft)' :
                        AiGradeTone[g] === 'danger'  ? 'var(--color-danger-soft)' :
                                                     'var(--color-brand-50)',
            color:      AiGradeTone[g] === 'success' ? 'var(--color-success)' :
                        AiGradeTone[g] === 'warning' ? 'var(--color-warning)' :
                        AiGradeTone[g] === 'danger'  ? 'var(--color-danger)' :
                                                     'var(--color-brand-700)',
            border: 'none',
          }}>{AiGradeLabel[g] ?? g}</AntdTag>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)', fontSize: 12 }}>未评估</span>
        ),
    },
    {
      title: 'AI 结论',
      key: 'conclusion',
      width: 110,
      render: () => (
        <span style={{ color: 'var(--color-text-tertiary)', fontSize: 12 }}>— 触发评估</span>
      ),
    },
    {
      title: '操作',
      key: 'actions',
      width: 220,
      fixed: 'right' as const,
      render: (_: unknown, record) => (
        <div className={styles.actions}>
          <Tooltip title="查看 AI 报告">
            <Button type="text" size="small" icon={<FileTextOutlined />} onClick={() => onViewReport(record.id)} />
          </Tooltip>
          <Tooltip title="执行 AI 评估">
            <Button type="text" size="small" icon={<ThunderboltOutlined />} onClick={() => onEvaluate(record.id)} />
          </Tooltip>
          <Tooltip title="安排面试">
            <Button type="text" size="small" icon={<CalendarOutlined />} onClick={() => onInterview(record.id)} />
          </Tooltip>
          <Tooltip title="移入人才池">
            <Button type="text" size="small" icon={<DatabaseOutlined />} onClick={() => onMoveToPool(record.id)} />
          </Tooltip>
          <Popconfirm
            title="删除候选人"
            description={`确定删除「${record.name}」？软删。`}
            okText="删除"
            cancelText="取消"
            okButtonProps={{ danger: true }}
            onConfirm={() => onDelete(record.id)}
          >
            <Tooltip title="删除">
              <Button type="text" size="small" danger icon={<DeleteOutlined />} />
            </Tooltip>
          </Popconfirm>
        </div>
      ),
    },
  ];

  const pagination: TablePaginationConfig = {
    current: pageNum,
    pageSize,
    total,
    showSizeChanger: true,
    pageSizeOptions: [10, 20, 50],
    showTotal: (t) => `共 ${t} 条`,
    onChange: (p, ps) => onPaginationChange(p, ps),
  };

  return (
    <div className={styles.wrap}>
      <Table<Candidate>
        rowKey="id"
        size="middle"
        columns={columns}
        dataSource={data}
        loading={loading}
        pagination={pagination}
        scroll={{ x: 1200 }}
        className={styles.table}
      />
    </div>
  );
}
