/**
 * 人才池表格（Phase 9）。
 * 视觉定位：人才资产沉淀——简洁宽松、等级与来源标签醒目。
 */

import { Table, Button, Tooltip, Tag, Popconfirm } from 'antd';
import type { TableColumnsType, TablePaginationConfig } from 'antd';
import {
  FileTextOutlined,
  PaperClipOutlined,
  DatabaseOutlined,
  CloudDownloadOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { StatusTag } from '@/components/common/StatusTag';
import {
  AiGradeLabel,
  AiGradeTone,
  TalentPoolSourceLabel,
  TalentPoolSourceTone,
} from '@/types/enums';
import type { TalentPoolItem } from '@/types/talentPool';
import styles from './TalentPoolTable.module.css';

export interface TalentPoolTableProps {
  data: TalentPoolItem[];
  loading?: boolean;
  total: number;
  pageNum: number;
  pageSize: number;
  onPaginationChange: (pageNum: number, pageSize: number) => void;
  onViewReport: (candidateId: number, candidateName: string | null) => void;
  onViewResume: (latestResumeId: number | null) => void;
  onRemove: (id: number, candidateId: number) => void;
}

export function TalentPoolTable({
  data,
  loading,
  total,
  pageNum,
  pageSize,
  onPaginationChange,
  onViewReport,
  onViewResume,
  onRemove,
}: TalentPoolTableProps) {
  const columns: TableColumnsType<TalentPoolItem> = [
    {
      title: '候选人',
      key: 'candidate',
      width: 160,
      render: (_, r) => (
        <div className={styles.candidate}>
          <span className={styles.candidateName}>{r.candidateName ?? '—'}</span>
          <span className={styles.candidateMeta}>#{r.candidateId}</span>
        </div>
      ),
    },
    {
      title: '岗位名称',
      dataIndex: 'appliedJobName',
      key: 'appliedJobName',
      width: 160,
      ellipsis: true,
      render: (n: string | null) => <span>{n ?? '—'}</span>,
    },
    {
      title: '简历',
      key: 'resume',
      width: 180,
      render: (_, r) => (
        <div className={styles.resumeCell}>
          <Tooltip title={r.latestResumeId ? `简历 #${r.latestResumeId}` : '未上传简历'}>
            <Button
              type="text"
              size="small"
              icon={<PaperClipOutlined />}
              onClick={() => onViewResume(r.latestResumeId)}
              disabled={!r.latestResumeId}
            >
              {r.resumeVersion ? `v${r.resumeVersion}` : '无'}
            </Button>
          </Tooltip>
          <Tooltip title="下载简历（占位）">
            <Button
              type="text"
              size="small"
              icon={<CloudDownloadOutlined />}
              disabled={!r.latestResumeId}
            />
          </Tooltip>
        </div>
      ),
    },
    {
      title: 'AI 评估等级',
      dataIndex: 'aiGrade',
      key: 'aiGrade',
      width: 140,
      render: (g: string | null) =>
        g ? (
          <Tag
            style={{
              borderRadius: 999,
              fontWeight: 600,
              padding: '1px 12px',
              fontSize: 12,
              background:
                AiGradeTone[g] === 'success' ? 'var(--color-success-soft)' :
                AiGradeTone[g] === 'warning' ? 'var(--color-warning-soft)' :
                AiGradeTone[g] === 'danger'  ? 'var(--color-danger-soft)' :
                                             'var(--color-brand-50)',
              color:
                AiGradeTone[g] === 'success' ? 'var(--color-success)' :
                AiGradeTone[g] === 'warning' ? 'var(--color-warning)' :
                AiGradeTone[g] === 'danger'  ? 'var(--color-danger)' :
                                             'var(--color-brand-700)',
              border: 'none',
            }}
          >
            {AiGradeLabel[g] ?? g}
          </Tag>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)', fontSize: 12 }}>未评估</span>
        ),
    },
    {
      title: 'AI 评估报告',
      key: 'report',
      width: 130,
      render: (_, r) => (
        <Tooltip title="查看 AI 评估报告">
          <Button
            type="link"
            size="small"
            icon={<FileTextOutlined />}
            onClick={() => onViewReport(r.candidateId, r.candidateName)}
          >
            查看报告
          </Button>
        </Tooltip>
      ),
    },
    {
      title: '来源',
      dataIndex: 'source',
      key: 'source',
      width: 110,
      render: (s: string) => (
        <StatusTag tone={TalentPoolSourceTone[s] ?? 'neutral'} outlined>
          {TalentPoolSourceLabel[s] ?? s}
        </StatusTag>
      ),
    },
    {
      title: '入库时间',
      dataIndex: 'enteredAt',
      key: 'enteredAt',
      width: 160,
      render: (t: string | null) =>
        t ? (
          <span className={styles.timeCell}>{dayjs(t).format('YYYY-MM-DD HH:mm')}</span>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)' }}>—</span>
        ),
    },
    {
      title: '操作',
      key: 'actions',
      width: 130,
      fixed: 'right',
      render: (_, r) => (
        <div className={styles.actions}>
          <Popconfirm
            title="移出人才池"
            description={`确定将「${r.candidateName ?? r.candidateId}」移出人才池？软删。`}
            okText="移出"
            cancelText="取消"
            okButtonProps={{ danger: true }}
            onConfirm={() => onRemove(r.id, r.candidateId)}
          >
            <Tooltip title="移出人才池">
              <Button type="text" size="small" danger icon={<DatabaseOutlined />} />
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
      <Table<TalentPoolItem>
        rowKey="id"
        size="middle"
        columns={columns}
        dataSource={data}
        loading={loading}
        pagination={pagination}
        scroll={{ x: 1100 }}
        className={styles.table}
      />
    </div>
  );
}