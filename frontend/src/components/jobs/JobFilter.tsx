import { Input, Select, Button, Space } from 'antd';
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import {
  RecruitTypeOptions,
  JobCategoryOptions,
  JobStatusOptions,
} from '@/types/enums';
import type { JobQuery } from '@/types/job';
import styles from './JobFilter.module.css';

export interface JobFilterProps {
  value: JobQuery;
  onChange: (next: JobQuery) => void;
  onSearch: () => void;
  onReset: () => void;
}

export function JobFilter({ value, onChange, onSearch, onReset }: JobFilterProps) {
  return (
    <div className={styles.bar}>
      <Input
        allowClear
        prefix={<SearchOutlined style={{ color: 'var(--color-text-tertiary)' }} />}
        placeholder="搜索岗位名称"
        className={styles.keyword}
        value={value.keyword ?? ''}
        onChange={(e) => onChange({ ...value, keyword: e.target.value || undefined })}
        onPressEnter={onSearch}
      />

      <Select
        allowClear
        placeholder="招聘类型"
        className={styles.select}
        options={RecruitTypeOptions}
        value={value.recruitmentType}
        onChange={(v) => onChange({ ...value, recruitmentType: v })}
      />

      <Select
        allowClear
        placeholder="岗位类别"
        className={styles.select}
        options={JobCategoryOptions}
        value={value.jobCategory}
        onChange={(v) => onChange({ ...value, jobCategory: v })}
      />

      <Select
        allowClear
        placeholder="招聘状态"
        className={styles.select}
        options={JobStatusOptions}
        value={value.status}
        onChange={(v) => onChange({ ...value, status: v })}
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
