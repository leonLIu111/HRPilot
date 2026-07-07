/**
 * 面试筛选条（Phase 9）。
 */

import { Input, Select, Button, Space } from 'antd';
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import { InterviewStatusOptions, EntryStatusOptions } from '@/types/enums';
import type { InterviewQuery } from '@/types/interview';
import styles from './InterviewFilter.module.css';

export interface InterviewFilterProps {
  value: InterviewQuery;
  onChange: (next: InterviewQuery) => void;
  onSearch: () => void;
  onReset: () => void;
}

export function InterviewFilter({ value, onChange, onSearch, onReset }: InterviewFilterProps) {
  return (
    <div className={styles.bar}>
      <Input
        allowClear
        prefix={<SearchOutlined style={{ color: 'var(--color-text-tertiary)' }} />}
        placeholder="候选人姓名"
        className={styles.keyword}
        value={value.candidateName ?? ''}
        onChange={(e) => onChange({ ...value, candidateName: e.target.value || undefined })}
        onPressEnter={onSearch}
      />
      <Input
        allowClear
        placeholder="岗位名称"
        className={styles.keyword}
        value={value.jobName ?? ''}
        onChange={(e) => onChange({ ...value, jobName: e.target.value || undefined })}
        onPressEnter={onSearch}
      />
      <Select
        allowClear
        placeholder="面试状态"
        className={styles.select}
        options={InterviewStatusOptions}
        value={value.status}
        onChange={(v) => onChange({ ...value, status: v })}
      />
      <Select
        allowClear
        placeholder="入职状态"
        className={styles.select}
        options={EntryStatusOptions}
        value={value.entryStatus}
        onChange={(v) => onChange({ ...value, entryStatus: v })}
      />
      <Space size={8}>
        <Button type="primary" icon={<SearchOutlined />} onClick={onSearch}>
          查询
        </Button>
        <Button icon={<ReloadOutlined />} onClick={onReset}>
          重置
        </Button>
      </Space>
    </div>
  );
}