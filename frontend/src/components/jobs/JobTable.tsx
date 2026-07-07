import { Table, Button, Popconfirm, Tooltip, Tag as AntdTag } from 'antd';
import type { TableColumnsType, TablePaginationConfig } from 'antd';
import {
  EyeOutlined,
  EditOutlined,
  PauseCircleOutlined,
  CheckCircleOutlined,
  DeleteOutlined,
  TagsOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { StatusTag } from '@/components/common/StatusTag';
import {
  JobStatusLabel,
  JobStatusTone,
  RecruitTypeLabel,
  JobCategoryLabel,
} from '@/types/enums';
import type { Job, JobStatusUpdatePayload } from '@/types/job';
import styles from './JobTable.module.css';

export interface JobTableProps {
  data: Job[];
  loading?: boolean;
  total: number;
  pageNum: number;
  pageSize: number;
  selectedRowKeys: React.Key[];
  onSelectionChange: (keys: React.Key[]) => void;
  onPaginationChange: (pageNum: number, pageSize: number) => void;
  onView: (id: number) => void;
  onEdit: (id: number) => void;
  onStatus: (id: number, payload: JobStatusUpdatePayload) => void;
  onDelete: (id: number) => void;
}

export function JobTable({
  data,
  loading,
  total,
  pageNum,
  pageSize,
  selectedRowKeys,
  onSelectionChange,
  onPaginationChange,
  onView,
  onEdit,
  onStatus,
  onDelete,
}: JobTableProps) {
  const columns: TableColumnsType<Job> = [
    {
      title: '岗位名称',
      dataIndex: 'title',
      key: 'title',
      width: 220,
      ellipsis: true,
      render: (text: string, record) => (
        <a className={styles.titleLink} onClick={() => onView(record.id)}>
          {text}
        </a>
      ),
    },
    {
      title: '招聘类型',
      dataIndex: 'recruitmentType',
      key: 'recruitmentType',
      width: 110,
      render: (code: string) => <span>{RecruitTypeLabel[code] ?? code}</span>,
    },
    {
      title: '岗位类别',
      dataIndex: 'jobCategory',
      key: 'jobCategory',
      width: 110,
      render: (code: string) => <span>{JobCategoryLabel[code] ?? code}</span>,
    },
    {
      title: '招聘状态',
      dataIndex: 'status',
      key: 'status',
      width: 120,
      render: (code: string) => (
        <StatusTag tone={JobStatusTone[code] ?? 'neutral'}>
          {JobStatusLabel[code] ?? code}
        </StatusTag>
      ),
    },
    {
      title: '招聘人数',
      dataIndex: 'headcount',
      key: 'headcount',
      width: 90,
      align: 'right' as const,
      render: (n: number) => <span className="miaopin-numeric">{n}</span>,
    },
    {
      title: '薪酬范围',
      key: 'salary',
      width: 130,
      render: (_: unknown, record) => (
        <span className="miaopin-numeric" style={{ color: 'var(--color-text-secondary)' }}>
          {record.salaryMin}-{record.salaryMax}K
        </span>
      ),
    },
    {
      title: 'AI 标签',
      dataIndex: 'tagCount',
      key: 'tagCount',
      width: 100,
      align: 'center' as const,
      render: (n: number) =>
        n > 0 ? (
          <AntdTag
            icon={<TagsOutlined />}
            style={{ borderRadius: 999, fontWeight: 500, background: 'var(--color-brand-50)', color: 'var(--color-brand-700)', border: 'none' }}
          >
            {n}
          </AntdTag>
        ) : (
          <span style={{ color: 'var(--color-text-tertiary)', fontSize: 12 }}>—</span>
        ),
    },
    {
      title: '更新时间',
      dataIndex: 'updatedAt',
      key: 'updatedAt',
      width: 150,
      render: (s: string) => (
        <span style={{ color: 'var(--color-text-secondary)', fontSize: 12 }}>
          {dayjs(s).format('YYYY-MM-DD HH:mm')}
        </span>
      ),
    },
    {
      title: '操作',
      key: 'actions',
      width: 200,
      fixed: 'right' as const,
      render: (_: unknown, record) => (
        <div className={styles.actions}>
          <Tooltip title="查看">
            <Button type="text" size="small" icon={<EyeOutlined />} onClick={() => onView(record.id)} />
          </Tooltip>
          <Tooltip title="编辑">
            <Button type="text" size="small" icon={<EditOutlined />} onClick={() => onEdit(record.id)} />
          </Tooltip>
          <Tooltip title="推进至下一状态">
            <Button
              type="text"
              size="small"
              icon={record.status === 'PAUSED' ? <CheckCircleOutlined /> : <PauseCircleOutlined />}
              onClick={() => onStatus(record.id, { status: record.status === 'PAUSED' ? 'IN_PROGRESS' : 'PAUSED' })}
            />
          </Tooltip>
          <Popconfirm
            title="删除岗位"
            description={`确定删除「${record.title}」？此操作不可恢复（软删）。`}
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
      <Table<Job>
        rowKey="id"
        size="middle"
        columns={columns}
        dataSource={data}
        loading={loading}
        pagination={pagination}
        rowSelection={{
          selectedRowKeys,
          onChange: onSelectionChange,
          preserveSelectedRowKeys: true,
        }}
        scroll={{ x: 1100 }}
        className={styles.table}
      />
    </div>
  );
}
