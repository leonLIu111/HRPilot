/**
 * 面试表格（Phase 9）。
 */

import { Table, Button, Tooltip, Popconfirm, Tag } from 'antd';
import type { TableColumnsType, TablePaginationConfig } from 'antd';
import {
  EditOutlined,
  DatabaseOutlined,
  DeleteOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { StatusTag } from '@/components/common/StatusTag';
import {
  InterviewStatusLabel,
  InterviewStatusTone,
  InterviewRoundLabel,
  EntryStatusLabel,
  EntryStatusTone,
} from '@/types/enums';
import type { Interview } from '@/types/interview';
import styles from './InterviewTable.module.css';

export interface InterviewTableProps {
  data: Interview[];
  loading?: boolean;
  total: number;
  pageNum: number;
  pageSize: number;
  onPaginationChange: (pageNum: number, pageSize: number) => void;
  onEdit: (id: number) => void;
  onMoveToPool: (id: number, candidateId: number) => void;
  onDelete: (id: number) => void;
}

export function InterviewTable({
  data,
  loading,
  total,
  pageNum,
  pageSize,
  onPaginationChange,
  onEdit,
  onMoveToPool,
  onDelete,
}: InterviewTableProps) {
  const columns: TableColumnsType<Interview> = [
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
      dataIndex: 'jobName',
      key: 'jobName',
      width: 160,
      ellipsis: true,
      render: (n: string | null) => <span>{n ?? '—'}</span>,
    },
    {
      title: '轮次',
      dataIndex: 'round',
      key: 'round',
      width: 80,
      render: (c: string) => (
        <Tag
          style={{
            background: 'var(--color-brand-50)',
            color: 'var(--color-brand-700)',
            border: '1px solid var(--color-brand-100)',
            borderRadius: 999,
            fontWeight: 500,
            padding: '0 10px',
          }}
        >
          {InterviewRoundLabel[c] ?? c}
        </Tag>
      ),
    },
    {
      title: '面试时间',
      dataIndex: 'interviewTime',
      key: 'interviewTime',
      width: 160,
      render: (t: string | null) =>
        t ? (
          <span className={styles.timeCell}>{dayjs(t).format('YYYY-MM-DD HH:mm')}</span>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)' }}>—</span>
        ),
    },
    {
      title: '面试状态',
      dataIndex: 'status',
      key: 'status',
      width: 100,
      render: (c: string) => (
        <StatusTag tone={InterviewStatusTone[c] ?? 'neutral'}>
          {InterviewStatusLabel[c] ?? c}
        </StatusTag>
      ),
    },
    {
      title: 'Offer 入职时间',
      dataIndex: 'offerJoinDate',
      key: 'offerJoinDate',
      width: 120,
      render: (d: string | null) =>
        d ? (
          <span className={styles.miaopinNumeric}>{dayjs(d).format('YYYY-MM-DD')}</span>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)' }}>—</span>
        ),
    },
    {
      title: '入职状态',
      dataIndex: 'entryStatus',
      key: 'entryStatus',
      width: 100,
      render: (c: string | null) =>
        c ? (
          <StatusTag tone={EntryStatusTone[c] ?? 'neutral'}>
            {EntryStatusLabel[c] ?? c}
          </StatusTag>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)' }}>—</span>
        ),
    },
    {
      title: '实际入职时间',
      dataIndex: 'actualJoinDate',
      key: 'actualJoinDate',
      width: 120,
      render: (d: string | null) =>
        d ? (
          <span className={styles.miaopinNumeric}>{dayjs(d).format('YYYY-MM-DD')}</span>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)' }}>—</span>
        ),
    },
    {
      title: '面试官',
      dataIndex: 'interviewer',
      key: 'interviewer',
      width: 110,
      ellipsis: true,
      render: (n: string | null) => (
        <span style={{ color: 'var(--color-text-secondary)' }}>{n ?? '—'}</span>
      ),
    },
    {
      title: '操作',
      key: 'actions',
      width: 200,
      fixed: 'right',
      render: (_, r) => (
        <div className={styles.actions}>
          <Tooltip title="编辑状态">
            <Button
              type="text"
              size="small"
              icon={<EditOutlined />}
              onClick={() => onEdit(r.id)}
            />
          </Tooltip>
          <Tooltip title="移入人才池">
            <Button
              type="text"
              size="small"
              icon={<DatabaseOutlined />}
              onClick={() => onMoveToPool(r.id, r.candidateId)}
            />
          </Tooltip>
          <Popconfirm
            title="删除面试"
            description="确定删除该面试记录？软删。"
            okText="删除"
            cancelText="取消"
            okButtonProps={{ danger: true }}
            onConfirm={() => onDelete(r.id)}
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
      <Table<Interview>
        rowKey="id"
        size="middle"
        columns={columns}
        dataSource={data}
        loading={loading}
        pagination={pagination}
        scroll={{ x: 1280 }}
        className={styles.table}
      />
    </div>
  );
}