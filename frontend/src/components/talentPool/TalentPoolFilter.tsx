/**
 * 人才池筛选条（Phase 9）。
 */

import { Input, Select, Button, Space } from 'antd';
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import { AiGradeOptions } from '@/types/enums';
import type { TalentPoolQuery } from '@/types/talentPool';
import styles from './TalentPoolFilter.module.css';

export interface TalentPoolFilterProps {
  value: TalentPoolQuery;
  onChange: (next: TalentPoolQuery) => void;
  onSearch: () => void;
  onReset: () => void;
}

export function TalentPoolFilter({ value, onChange, onSearch, onReset }: TalentPoolFilterProps) {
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
        placeholder="AI 等级"
        className={styles.select}
        options={AiGradeOptions}
        value={value.aiGrade}
        onChange={(v) => onChange({ ...value, aiGrade: v })}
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